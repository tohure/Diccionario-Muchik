package dev.tohure.muchik_dictionary.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.tohure.muchik_dictionary.core.database.buildAppDatabase
import dev.tohure.muchik_dictionary.core.database.desktopDataDir
import dev.tohure.muchik_dictionary.core.database.getDatabaseBuilder
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

val platformModule: Module =
    module {
        includes(roomDataModule)
        single { getDatabaseBuilder().buildAppDatabase(BundledSQLiteDriver(), Dispatchers.IO) }
        single {
            val file = File(desktopDataDir, SYNC_PREFERENCES_FILE_NAME)
            PreferenceDataStoreFactory.createWithPath(produceFile = { file.toOkioPath() })
        }
        single { createHttpClient(CIO) }
    }
