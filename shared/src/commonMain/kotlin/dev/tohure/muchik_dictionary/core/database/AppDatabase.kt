package dev.tohure.muchik_dictionary.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.SQLiteDriver
import kotlin.coroutines.CoroutineContext

@Database(entities = [WordEntryEntity::class, WordEntryFtsEntity::class], version = 2)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/**
 * Configuración común de Room para Android, iOS y Desktop. Cada plataforma solo decide
 * la ruta del archivo (`getDatabaseBuilder`), el driver SQLite y el dispatcher de queries.
 */
fun RoomDatabase.Builder<AppDatabase>.buildAppDatabase(
    driver: SQLiteDriver,
    queryContext: CoroutineContext,
): AppDatabase =
    fallbackToDestructiveMigration(true)
        .setDriver(driver)
        .setQueryCoroutineContext(queryContext)
        .build()
