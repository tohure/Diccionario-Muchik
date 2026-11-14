package dev.tohure.muchik_dictionary.core.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import dev.tohure.muchik_dictionary.core.di.DATABASE_FILE_NAME

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val appContext = context.applicationContext
    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = appContext.getDatabasePath(DATABASE_FILE_NAME).absolutePath,
    )
}
