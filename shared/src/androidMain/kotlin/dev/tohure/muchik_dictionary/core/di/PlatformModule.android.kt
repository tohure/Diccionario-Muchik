package dev.tohure.muchik_dictionary.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.tohure.muchik_dictionary.core.database.buildAppDatabase
import dev.tohure.muchik_dictionary.core.database.getDatabaseBuilder
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val platformModule: Module =
    module {
        includes(roomDataModule)
        single { getDatabaseBuilder(androidContext()).buildAppDatabase(BundledSQLiteDriver(), Dispatchers.IO) }
        single {
            val file = androidContext().filesDir.resolve(SYNC_PREFERENCES_FILE_NAME)
            PreferenceDataStoreFactory.createWithPath(produceFile = { file.toOkioPath() })
        }
        single { createHttpClient(OkHttp) }
    }
