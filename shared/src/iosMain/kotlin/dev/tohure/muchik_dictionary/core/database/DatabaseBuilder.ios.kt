@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
@file:Suppress("ktlint:standard:indent")

package dev.tohure.muchik_dictionary.core.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import dev.tohure.muchik_dictionary.core.di.DATABASE_FILE_NAME
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** Ruta del directorio Documents de la app; ahí viven la base de datos y el DataStore. */
internal fun documentDirectoryPath(): String {
    val documentDirectory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
    return requireNotNull(documentDirectory?.path)
}

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> =
    Room.databaseBuilder<AppDatabase>(name = "${documentDirectoryPath()}/$DATABASE_FILE_NAME")
