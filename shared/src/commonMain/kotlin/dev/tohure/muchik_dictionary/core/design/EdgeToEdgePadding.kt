package dev.tohure.muchik_dictionary.core.design

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * `contentPadding` para listas edge-to-edge: el contenido se desplaza por detrás de la barra de
 * navegación del sistema, pero el último elemento termina por encima de ella.
 *
 * @param includeIme `true` en pantallas con campos de texto, para que el teclado no tape el final
 * de la lista. Solo se activa donde hace falta porque obliga a recomponer durante la animación del IME.
 */
@Composable
fun edgeToEdgeContentPadding(
    horizontal: Dp = 16.dp,
    vertical: Dp = 16.dp,
    includeIme: Boolean = false,
): PaddingValues {
    val insets = if (includeIme) WindowInsets.navigationBars.union(WindowInsets.ime) else WindowInsets.navigationBars
    val bottomInset = insets.asPaddingValues().calculateBottomPadding()
    return PaddingValues(
        start = horizontal,
        top = vertical,
        end = horizontal,
        bottom = vertical + bottomInset,
    )
}
