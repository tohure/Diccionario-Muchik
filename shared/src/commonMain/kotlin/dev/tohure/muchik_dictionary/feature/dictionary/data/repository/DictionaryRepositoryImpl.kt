package dev.tohure.muchik_dictionary.feature.dictionary.data.repository

import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordEntry
import dev.tohure.muchik_dictionary.feature.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Implementación en memoria sobre STATIC_ENTRIES. Usada por web (wasmJs) y tests.
// Android, iOS y Desktop usan RoomDictionaryRepositoryImpl vía roomDataModule.
class DictionaryRepositoryImpl : DictionaryRepository {
    // Se ordena una sola vez: el corpus estático no cambia en tiempo de ejecución.
    private val sortedEntries: List<WordEntry> by lazy { STATIC_ENTRIES.sortedBy { it.muchikTerm } }

    override fun observeAll(): Flow<List<WordEntry>> = flowOf(sortedEntries)

    override fun search(query: String): Flow<List<WordEntry>> {
        val q = query.trim()
        if (q.isEmpty()) return observeAll()
        return flowOf(
            sortedEntries.filter { entry ->
                entry.muchikTerm.contains(q, ignoreCase = true) ||
                    entry.spanishTranslation.contains(q, ignoreCase = true) ||
                    entry.etymologyNote.contains(q, ignoreCase = true)
            }
        )
    }

    override suspend fun getCategoryCounts(): Map<String, Int> =
        STATIC_ENTRIES.groupingBy { it.category }.eachCount()
}
