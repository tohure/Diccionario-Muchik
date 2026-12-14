package dev.tohure.muchik_dictionary.feature.dictionary.presentation.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tohure.muchik_dictionary.core.design.MuchikElevatedCard
import dev.tohure.muchik_dictionary.feature.dictionary.domain.model.WordEntry
import dictionarymuchik.shared.generated.resources.Res
import dictionarymuchik.shared.generated.resources.a11y_word_detail_collapsed
import dictionarymuchik.shared.generated.resources.a11y_word_detail_expanded
import dictionarymuchik.shared.generated.resources.dict_source_label
import org.jetbrains.compose.resources.stringResource

/** Líneas visibles de la nota etimológica cuando la palabra está plegada. */
internal const val COLLAPSED_NOTE_MAX_LINES = 2

@Composable
fun WordCard(
    entry: WordEntry,
    emojiFont: FontFamily,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detailState = wordDetailStateDescription(expanded)
    MuchikElevatedCard(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { stateDescription = detailState },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .padding(20.dp),
            ) {
                CategoryChip(category = entry.category)

                Text(
                    text = entry.muchikTerm,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    text = entry.spanishTranslation,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (entry.etymologyNote.isNotBlank()) {
                    Text(
                        text = entry.etymologyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_NOTE_MAX_LINES,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (expanded && entry.hasVerifiedSource) {
                    WordSourceLine(
                        sourceReference = entry.sourceReference,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            if (entry.emoji.isNotBlank()) {
                Text(
                    text = entry.emoji,
                    fontSize = 52.sp,
                    fontFamily = emojiFont,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                )
            }
        }
    }
}

/** Línea "Fuente: …" del detalle desplegado; compartida por la tarjeta y la fila de la lista. */
@Composable
internal fun WordSourceLine(
    sourceReference: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Text(
            text = stringResource(Res.string.dict_source_label) + " ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = sourceReference,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontStyle = FontStyle.Italic,
        )
    }
}

/** Estado que anuncia el lector de pantalla al desplegar o plegar una palabra. */
@Composable
internal fun wordDetailStateDescription(expanded: Boolean): String =
    stringResource(
        if (expanded) Res.string.a11y_word_detail_expanded else Res.string.a11y_word_detail_collapsed,
    )
