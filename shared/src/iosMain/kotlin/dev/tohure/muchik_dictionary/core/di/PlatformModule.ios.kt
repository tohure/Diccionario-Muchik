package dev.tohure.muchik_dictionary.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.tohure.muchik_dictionary.core.database.buildAppDatabase
import dev.tohure.muchik_dictionary.core.database.documentDirectoryPath
import dev.tohure.muchik_dictionary.core.database.getDatabaseBuilder
import io.ktor.client.engine.darwin.Darwin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module

val platformModule: Module =
    module {
        includes(roomDataModule)
        single { getDatabaseBuilder().buildAppDatabase(BundledSQLiteDriver(), Dispatchers.IO) }
        single {
            val path = "${documentDirectoryPath()}/$SYNC_PREFERENCES_FILE_NAME"
            PreferenceDataStoreFactory.createWithPath(produceFile = { path.toPath() })
        }
        single { createHttpClient(Darwin) }
    }
