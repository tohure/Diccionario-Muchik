package dev.tohure.muchik_dictionary.core.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import dev.tohure.muchik_dictionary.core.di.DATABASE_FILE_NAME
import java.io.File

/** Directorio de datos de la app en Desktop: ~/.muchik */
internal val desktopDataDir: File
    get() = File(System.getProperty("user.home"), ".muchik").also { it.mkdirs() }

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> =
    Room.databaseBuilder<AppDatabase>(name = File(desktopDataDir, DATABASE_FILE_NAME).absolutePath)
