package dev.tohure.muchik_dictionary.feature.dictionary.data.repository

import dev.tohure.muchik_dictionary.core.database.DictionaryDao
import dev.tohure.muchik_dictionary.core.database.WordEntryEntity
import dev.tohure.muchik_dictionary.core.database.toDomain
import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordEntry
import dev.tohure.muchik_dictionary.feature.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// La carga inicial de datos (Supabase o corpus estático) es responsabilidad de SyncRepositoryImpl,
// que siempre corre antes que cualquier pantalla de lectura (SyncScreen es el startDestination).
class RoomDictionaryRepositoryImpl(
    private val dao: DictionaryDao,
) : DictionaryRepository {
    override fun observeAll(): Flow<List<WordEntry>> = dao.observeAll().toDomain()

    override fun search(query: String): Flow<List<WordEntry>> {
        val ftsQuery = query.toFtsPrefixQuery() ?: return observeAll()
        return dao.searchFts(ftsQuery).toDomain()
    }

    override suspend fun getCategoryCounts(): Map<String, Int> =
        dao.getCategoryCounts().associate { it.category to it.cnt }

    private fun Flow<List<WordEntryEntity>>.toDomain(): Flow<List<WordEntry>> =
        map { list -> list.map { it.toDomain() } }
}

/**
 * Convierte el texto del usuario en una consulta FTS5 de prefijos: `agua fr` → `"agua"* "fr"*`.
 * Cada token va entre comillas para que caracteres especiales de FTS (`-`, `:`, `(`, `"`, `*`)
 * o palabras reservadas (`AND`, `OR`, `NOT`) no provoquen errores de sintaxis en SQLite.
 * Devuelve `null` si no queda ningún token útil.
 */
internal fun String.toFtsPrefixQuery(): String? =
    split(WHITESPACE)
        .filter { it.isNotEmpty() }
        .joinToString(" ") { token -> "\"${token.replace("\"", "\"\"")}\"*" }
        .ifEmpty { null }

private val WHITESPACE = Regex("\\s+")
