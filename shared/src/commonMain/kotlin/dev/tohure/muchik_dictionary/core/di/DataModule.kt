package dev.tohure.muchik_dictionary.core.di

import dev.tohure.muchik_dictionary.core.database.AppDatabase
import dev.tohure.muchik_dictionary.feature.dictionary.data.repository.RoomDictionaryRepositoryImpl
import dev.tohure.muchik_dictionary.feature.dictionary.domain.repository.DictionaryRepository
import dev.tohure.muchik_dictionary.feature.sync.data.remote.SyncApiService
import dev.tohure.muchik_dictionary.feature.sync.data.repository.SyncRepositoryImpl
import dev.tohure.muchik_dictionary.feature.sync.domain.repository.SyncRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.dsl.module

const val DATABASE_FILE_NAME = "muchik.db"
const val SYNC_PREFERENCES_FILE_NAME = "muchik_sync.preferences_pb"

/**
 * Bindings compartidos por los targets con Room (Android, iOS y Desktop).
 * Cada `platformModule` solo aporta lo específico de su plataforma:
 * `AppDatabase`, `DataStore<Preferences>` y el `HttpClient` con su engine.
 */
val roomDataModule: Module =
    module {
        single { get<AppDatabase>().dictionaryDao() }
        single<DictionaryRepository> { RoomDictionaryRepositoryImpl(get()) }
        single { SyncApiService(get()) }
        single<SyncRepository> { SyncRepositoryImpl(get(), get(), get()) }
    }

fun createHttpClient(engine: HttpClientEngineFactory<*>): HttpClient =
    HttpClient(engine) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
