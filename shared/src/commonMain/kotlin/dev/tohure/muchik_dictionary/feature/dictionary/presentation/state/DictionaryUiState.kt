package dev.tohure.muchik_dictionary.feature.dictionary.presentation.state

import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordCategory
import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordEntry

enum class DictionaryViewMode { CARDS, LIST }

data class DictionaryUiState(
    val isLoading: Boolean = true,
    val entries: List<WordEntry> = emptyList(),
    val query: String = "",
    val selectedCategory: WordCategory = WordCategory.ALL,
    val viewMode: DictionaryViewMode = DictionaryViewMode.CARDS,
    val totalCount: Int = 0,
    val categoryCounts: Map<String, Int> = emptyMap(),
    val errorMessage: String? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    /** IDs de las palabras desplegadas (nota etimológica completa y fuente). */
    val expandedEntryIds: Set<String> = emptySet(),
) {
    /** El panel de estadísticas solo se muestra sin búsqueda ni filtro activos. */
    val showDashboard: Boolean
        get() = query.isBlank() && selectedCategory == WordCategory.ALL && categoryCounts.isNotEmpty()
}
