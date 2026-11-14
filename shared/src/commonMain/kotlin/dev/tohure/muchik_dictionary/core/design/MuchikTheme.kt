package dev.tohure.muchik_dictionary.core.design

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MuchikColorScheme =
    lightColorScheme(
        primary = Clay,
        onPrimary = OffWhite,
        primaryContainer = ClayContainer,
        onPrimaryContainer = DarkClay,
        secondary = Ocean,
        onSecondary = OffWhite,
        secondaryContainer = OceanContainer,
        onSecondaryContainer = Charcoal,
        tertiary = Gold,
        onTertiary = Charcoal,
        background = OffWhite,
        onBackground = Charcoal,
        surface = OffWhite,
        onSurface = Charcoal,
        surfaceVariant = SurfaceT1,
        onSurfaceVariant = DarkClay,
        outline = ClayLight,
        surfaceTint = Clay,
        error = Color(0xFFB00020),
    )

// MotionScheme expresivo (Material 3 Expressive): animaciones basadas en resortes para
// drawer, botones, indicadores y transiciones de componentes. La paleta y tipografía no cambian.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuchikTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = MuchikColorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = MuchikTypography,
        shapes = MuchikShapes,
        content = content,
    )
}
