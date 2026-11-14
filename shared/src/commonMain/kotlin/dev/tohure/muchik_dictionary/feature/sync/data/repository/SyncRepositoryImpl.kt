package dev.tohure.muchik_dictionary.feature.sync.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.tohure.muchik_dictionary.core.database.DictionaryDao
import dev.tohure.muchik_dictionary.core.database.toEntity
import dev.tohure.muchik_dictionary.feature.dictionary.data.repository.STATIC_ENTRIES
import dev.tohure.muchik_dictionary.feature.sync.data.remote.SyncApiService
import dev.tohure.muchik_dictionary.feature.sync.data.remote.toEntity
import dev.tohure.muchik_dictionary.feature.sync.domain.repository.SyncRepository
import dev.tohure.muchik_dictionary.feature.sync.domain.repository.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlin.coroutines.cancellation.CancellationException

private val LAST_SYNC_KEY = stringPreferencesKey("last_sync_at")

class SyncRepositoryImpl(
    private val api: SyncApiService,
    private val dao: DictionaryDao,
    private val dataStore: DataStore<Preferences>,
) : SyncRepository {
    override fun syncFlow(): Flow<SyncResult> =
        flow {
            if (dao.count() > 0L) {
                // Hay datos locales: la app arranca de inmediato y el delta se intenta en segundo plano.
                // Un fallo de red se ignora (offline-first).
                emit(SyncResult.HasLocalData)
                fetchAndStoreOrNull(fullDownload = false)
                return@flow
            }

            // Primer arranque: el usuario espera la descarga completa del corpus.
            emit(SyncResult.Syncing)
            val downloaded = fetchAndStoreOrNull(fullDownload = true) ?: 0
            if (downloaded > 0) {
                emit(SyncResult.Done(downloaded))
            } else {
                // Sin red o Supabase sin datos: se carga el corpus estático embebido.
                seedStaticCorpus()
                emit(SyncResult.Done(STATIC_ENTRIES.size))
            }
        }

    override fun deltaSyncFlow(): Flow<SyncResult> =
        flow {
            emit(SyncResult.Syncing)
            // El resultado se calcula fuera del emit para respetar la transparencia de excepciones de Flow.
            val result =
                try {
                    SyncResult.Done(fetchAndStore(fullDownload = false))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    SyncResult.Error(e.message ?: "Error de red")
                }
            emit(result)
        }

    /** Descarga desde Supabase (completo o delta según el último sync) y persiste en Room. */
    private suspend fun fetchAndStore(fullDownload: Boolean): Int {
        val lastSyncAt = if (fullDownload) null else dataStore.data.first()[LAST_SYNC_KEY]
        val entries = if (lastSyncAt == null) api.fetchAll() else api.fetchSince(lastSyncAt)
        if (entries.isNotEmpty()) {
            dao.insertAll(entries.map { it.toEntity() })
            saveLastSync(entries.maxOf { it.updatedAt })
        }
        return entries.size
    }

    /** Igual que [fetchAndStore], pero devuelve `null` ante errores de red sin tragarse la cancelación. */
    private suspend fun fetchAndStoreOrNull(fullDownload: Boolean): Int? =
        try {
            fetchAndStore(fullDownload)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private suspend fun seedStaticCorpus() {
        dao.insertAll(STATIC_ENTRIES.map { it.toEntity() })
        saveLastSync(STATIC_ENTRIES.maxOf { it.updatedAt })
    }

    private suspend fun saveLastSync(updatedAt: String) {
        dataStore.edit { it[LAST_SYNC_KEY] = updatedAt }
    }
}
