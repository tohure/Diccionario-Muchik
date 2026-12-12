package dev.tohure.muchik_dictionary.feature.dictionary.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordCategory
import dev.tohure.muchik_dictionary.feature.dictionary.domain.usecase.GetCategoryCountsUseCase
import dev.tohure.muchik_dictionary.feature.dictionary.domain.usecase.SearchWordsUseCase
import dev.tohure.muchik_dictionary.feature.dictionary.presentation.state.DictionaryUiState
import dev.tohure.muchik_dictionary.feature.dictionary.presentation.state.DictionaryViewMode
import dev.tohure.muchik_dictionary.feature.sync.domain.repository.SyncRepository
import dev.tohure.muchik_dictionary.feature.sync.domain.repository.SyncResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 150L
private const val SYNC_ERROR_MESSAGE = "Error de red"

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DictionaryViewModel(
    private val searchWords: SearchWordsUseCase,
    private val getCategoryCounts: GetCategoryCountsUseCase,
    private val syncRepository: SyncRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DictionaryUiState())
    val uiState: StateFlow<DictionaryUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow(WordCategory.ALL)
    private var syncJob: Job? = null

    init {
        loadCategoryCounts()
        observeEntries()
    }

    private fun loadCategoryCounts() {
        viewModelScope.launch {
            val counts = getCategoryCounts()
            _uiState.update { it.copy(totalCount = counts.values.sum(), categoryCounts = counts) }
        }
    }

    private fun observeEntries() {
        // El debounce solo aplica al escribir: la carga inicial y el borrado de la búsqueda son
        // inmediatos. flatMapLatest cancela la consulta anterior cuando llega una nueva.
        combine(
            queryFlow.debounce { query -> if (query.isBlank()) 0L else SEARCH_DEBOUNCE_MS },
            categoryFlow,
        ) { query, category -> query to category }
            .flatMapLatest { (query, category) ->
                searchWords(query)
                    .map { entries ->
                        if (category == WordCategory.ALL) {
                            entries
                        } else {
                            entries.filter { it.category == category.displayName }
                        }
                    }
                    // Una consulta fallida no debe cortar el flujo de búsquedas siguientes.
                    .catch { emit(emptyList()) }
            }.onEach { filtered ->
                _uiState.update { it.copy(isLoading = false, entries = filtered, errorMessage = null) }
            }.launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        queryFlow.value = query
        _uiState.update { it.copy(query = query) }
    }

    fun onCategorySelected(category: WordCategory) {
        categoryFlow.value = category
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onViewModeToggle() {
        _uiState.update {
            val isCards = it.viewMode == DictionaryViewMode.CARDS
            it.copy(viewMode = if (isCards) DictionaryViewMode.LIST else DictionaryViewMode.CARDS)
        }
    }

    /** Despliega o pliega el detalle de una palabra; funciona igual en modo Tarjetas y Lista. */
    fun onEntryClick(entryId: String) {
        _uiState.update {
            val expanded = it.expandedEntryIds
            it.copy(expandedEntryIds = if (entryId in expanded) expanded - entryId else expanded + entryId)
        }
    }

    fun triggerDeltaSync() {
        // El Job evita sincronizaciones duplicadas por doble toque antes de que isSyncing se actualice.
        if (syncJob?.isActive == true) return
        syncJob =
            viewModelScope.launch {
                syncRepository
                    .deltaSyncFlow()
                    .catch { finishSync(SYNC_ERROR_MESSAGE) }
                    .collect { result ->
                        when (result) {
                            SyncResult.Syncing -> _uiState.update { it.copy(isSyncing = true) }
                            is SyncResult.Done -> {
                                finishSync(
                                    if (result.newEntries > 0) {
                                        "${result.newEntries} términos actualizados"
                                    } else {
                                        "Ya estás al día"
                                    }
                                )
                                loadCategoryCounts()
                            }
                            is SyncResult.Error -> finishSync(SYNC_ERROR_MESSAGE)
                            SyncResult.HasLocalData -> Unit
                        }
                    }
            }
    }

    private fun finishSync(message: String) {
        _uiState.update { it.copy(isSyncing = false, syncMessage = message) }
    }

    fun onSyncMessageShown() {
        _uiState.update { it.copy(syncMessage = null) }
    }
}
