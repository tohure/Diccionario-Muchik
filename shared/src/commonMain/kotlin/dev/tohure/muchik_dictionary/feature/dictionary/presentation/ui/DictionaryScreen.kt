package dev.tohure.muchik_dictionary.feature.dictionary.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tohure.muchik_dictionary.core.design.Clay
import dev.tohure.muchik_dictionary.core.design.ClayLight
import dev.tohure.muchik_dictionary.core.design.DarkClay
import dev.tohure.muchik_dictionary.core.design.LocalEmojiFontFamily
import dev.tohure.muchik_dictionary.core.design.MuchikElevatedCard
import dev.tohure.muchik_dictionary.core.design.edgeToEdgeContentPadding
import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordCategory
import dev.tohure.muchik_dictionary.feature.dictionary.presentation.state.DictionaryUiState
import dev.tohure.muchik_dictionary.feature.dictionary.presentation.state.DictionaryViewMode
import dev.tohure.muchik_dictionary.feature.dictionary.presentation.viewmodel.DictionaryViewModel
import dictionarymuchik.shared.generated.resources.Res
import dictionarymuchik.shared.generated.resources.a11y_loading_dictionary
import dictionarymuchik.shared.generated.resources.a11y_syncing
import dictionarymuchik.shared.generated.resources.dict_search_placeholder
import dictionarymuchik.shared.generated.resources.dict_semantic_distribution
import dictionarymuchik.shared.generated.resources.dict_terms_verified
import dictionarymuchik.shared.generated.resources.dict_total_entries_label
import dictionarymuchik.shared.generated.resources.dict_view_cards
import dictionarymuchik.shared.generated.resources.dict_view_label
import dictionarymuchik.shared.generated.resources.dict_view_list
import dictionarymuchik.shared.generated.resources.ic_sync
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// Tipos de contenido para que las listas lazy reutilicen slots de composición al hacer scroll.
private const val CONTENT_TYPE_HEADER = "header"
private const val CONTENT_TYPE_CARD = "card"
private const val CONTENT_TYPE_ROW = "row"

@Composable
fun DictionaryScreen(viewModel: DictionaryViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    // Un solo estado de scroll para Tarjetas y Lista: sobrevive al cambio de modo.
    val gridState = rememberLazyGridState()

    LaunchedEffect(state.syncMessage) {
        val msg = state.syncMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.onSyncMessageShown()
    }

    val actions =
        remember(viewModel) {
            DictionaryActions(
                onQueryChange = viewModel::onQueryChange,
                onCategorySelected = viewModel::onCategorySelected,
                onViewModeToggle = viewModel::onViewModeToggle,
                onSyncTrigger = viewModel::triggerDeltaSync,
                onEntryClick = viewModel::onEntryClick,
            )
        }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.isLoading) {
            DictionaryLoading()
        } else {
            DictionaryContent(state = state, actions = actions, gridState = gridState)
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
            snackbar = { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        )
    }
}

/** Callbacks de la pantalla agrupados en un objeto estable para no recrear lambdas en cada recomposición. */
private class DictionaryActions(
    val onQueryChange: (String) -> Unit,
    val onCategorySelected: (WordCategory) -> Unit,
    val onViewModeToggle: () -> Unit,
    val onSyncTrigger: () -> Unit,
    val onEntryClick: (String) -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DictionaryLoading() {
    val loadingDesc = stringResource(Res.string.a11y_loading_dictionary)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LoadingIndicator(
            modifier = Modifier.semantics { contentDescription = loadingDesc },
            color = Clay,
        )
    }
}

/**
 * Tarjetas y Lista comparten un solo `LazyVerticalGrid`: al cambiar de modo solo cambian las columnas
 * y el `LazyGridState` mantiene anclado el primer elemento visible por su key, así el scroll no
 * vuelve al inicio.
 */
@Composable
private fun DictionaryContent(
    state: DictionaryUiState,
    actions: DictionaryActions,
    gridState: LazyGridState,
) {
    val emojiFont = LocalEmojiFontFamily.current
    val isList = state.viewMode == DictionaryViewMode.LIST
    val columns =
        remember(isList) {
            if (isList) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 280.dp)
        }
    LazyVerticalGrid(
        state = gridState,
        columns = columns,
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        contentPadding = edgeToEdgeContentPadding(includeIme = true),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val fullSpan: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
        if (state.showDashboard) {
            item(key = "dashboard", span = fullSpan, contentType = CONTENT_TYPE_HEADER) {
                DashboardSection(state.totalCount, state.categoryCounts)
            }
        }
        item(key = "search", span = fullSpan, contentType = CONTENT_TYPE_HEADER) {
            SearchAndFilterRow(state = state, actions = actions)
        }
        item(key = "viewmode", span = fullSpan, contentType = CONTENT_TYPE_HEADER) {
            ViewModeRow(state = state, actions = actions)
        }
        if (state.entries.isEmpty()) {
            item(key = "empty", span = fullSpan, contentType = CONTENT_TYPE_HEADER) {
                EmptyStateView(query = state.query)
            }
        } else {
            if (isList) {
                stickyHeader(key = "header", contentType = CONTENT_TYPE_HEADER) { WordListHeader() }
            }
            items(
                items = state.entries,
                key = { it.id },
                contentType = { if (isList) CONTENT_TYPE_ROW else CONTENT_TYPE_CARD },
            ) { entry ->
                val expanded = entry.id in state.expandedEntryIds
                val onClick = { actions.onEntryClick(entry.id) }
                if (isList) {
                    WordListItem(
                        entry = entry,
                        emojiFont = emojiFont,
                        expanded = expanded,
                        onClick = onClick,
                        modifier = Modifier.animateItem(),
                    )
                } else {
                    WordCard(
                        entry = entry,
                        emojiFont = emojiFont,
                        expanded = expanded,
                        onClick = onClick,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardSection(totalCount: Int, categoryCounts: Map<String, Int>) {
    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
    ) {
        if (maxWidth > 650.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatsCard(totalCount = totalCount, modifier = Modifier.width(260.dp))
                DonutChartCard(categoryCounts = categoryCounts, modifier = Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StatsCard(totalCount = totalCount, modifier = Modifier.fillMaxWidth())
                DonutChartCard(categoryCounts = categoryCounts, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SearchAndFilterRow(state: DictionaryUiState, actions: DictionaryActions) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            value = state.query,
            onValueChange = actions.onQueryChange,
            modifier =
                Modifier
                    .weight(1f)
                    .border(1.5.dp, ClayLight, CircleShape),
            placeholder = {
                Text(
                    text = stringResource(Res.string.dict_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                )
            },
            singleLine = true,
            shape = CircleShape,
            colors =
                TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        CategoryDropdown(
            selectedCategory = state.selectedCategory,
            onCategorySelected = actions.onCategorySelected,
            modifier = Modifier.width(IntrinsicSize.Min),
        )
    }
}

@Composable
private fun ViewModeRow(state: DictionaryUiState, actions: DictionaryActions) {
    val syncingDesc = stringResource(Res.string.a11y_syncing)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.dict_view_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = actions.onSyncTrigger, enabled = !state.isSyncing) {
                Icon(
                    painter = painterResource(Res.drawable.ic_sync),
                    contentDescription = null,
                    tint =
                        if (state.isSyncing) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        } else {
                            Clay
                        },
                )
            }
            ViewModeToggle(viewMode = state.viewMode, onToggle = actions.onViewModeToggle)
        }
        if (state.isSyncing) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = syncingDesc },
                color = Clay,
                trackColor = ClayLight.copy(alpha = 0.3f),
            )
        }
    }
}

@Composable
private fun StatsCard(totalCount: Int, modifier: Modifier = Modifier) {
    MuchikElevatedCard(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.dict_total_entries_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.padding(top = 12.dp))
            Text(
                text = totalCount.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = DarkClay,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(Res.string.dict_terms_verified),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DonutChartCard(categoryCounts: Map<String, Int>, modifier: Modifier = Modifier) {
    MuchikElevatedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(Res.string.dict_semantic_distribution),
                style = MaterialTheme.typography.titleSmall,
                color = DarkClay,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            DonutChart(categoryCounts = categoryCounts)
        }
    }
}

@Composable
private fun ViewModeToggle(viewMode: DictionaryViewMode, onToggle: () -> Unit) {
    val isCards = viewMode == DictionaryViewMode.CARDS
    Row(
        modifier =
            Modifier
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = CircleShape
                ).padding(4.dp),
    ) {
        ViewModeSegment(
            label = stringResource(Res.string.dict_view_cards),
            selected = isCards,
            onClick = onToggle,
        )
        ViewModeSegment(
            label = stringResource(Res.string.dict_view_list),
            selected = !isCards,
            onClick = onToggle,
        )
    }
}

@Composable
private fun ViewModeSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .clip(CircleShape)
                .background(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = CircleShape,
                ).clickable(enabled = !selected, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color =
                if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
