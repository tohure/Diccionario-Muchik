package dev.tohure.muchik_dictionary.feature.dictionary.domain.usecase

import dev.tohure.muchik_dictionary.feature.dictionary.domain.repository.DictionaryRepository

class GetCategoryCountsUseCase(
    private val repository: DictionaryRepository,
) {
    /** Conteo por categoría ordenado de mayor a menor (el orden del mapa se conserva para el gráfico). */
    suspend operator fun invoke(): Map<String, Int> =
        repository
            .getCategoryCounts()
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }
}
