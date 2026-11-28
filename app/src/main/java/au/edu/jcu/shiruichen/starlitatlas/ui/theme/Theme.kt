package au.edu.jcu.shiruichen.starlitatlas.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * True when the user turned on calm mode. Animated components read this and stay still, so one
 * setting reduces motion everywhere.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

private val AtlasColorScheme =
    darkColorScheme(
        primary = AtlasGold,
        onPrimary = VoidBlack,
        primaryContainer = Color(0xFF30291F),
        onPrimaryContainer = AtlasIvory,
        secondary = AtlasMint,
        onSecondary = VoidBlack,
        secondaryContainer = Color(0xFF1A302E),
        onSecondaryContainer = AtlasMint,
        tertiary = AtlasGoldMuted,
        onTertiary = VoidBlack,
        background = VoidBlack,
        onBackground = AtlasIvory,
        surface = AtlasPanelInk,
        onSurface = AtlasIvory,
        surfaceVariant = Color(0xFF1A2234),
        onSurfaceVariant = Color(0xFFD1C7B5),
        outline = AtlasGoldMuted,
        outlineVariant = AtlasLine,
        surfaceContainer = Color(0xFF0B1222),
        error = Color(0xFFFFB1A8),
        onError = VoidBlack,
    )

// Different radii for different jobs, rather than one radius everywhere.
private val AtlasShapes =
    Shapes(
        extraSmall = CutCornerShape(4.dp),
        small = CutCornerShape(8.dp),
        medium = CutCornerShape(9.dp),
        large = CutCornerShape(12.dp),
        extraLarge = CutCornerShape(14.dp),
    )

@Composable
fun StarlitAtlasTheme(reduceMotion: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = AtlasColorScheme,
            typography = AtlasTypography,
            shapes = AtlasShapes,
            content = {
                // The starfield is drawn in a Box, so no Surface supplies a content colour.
                CompositionLocalProvider(LocalContentColor provides AtlasColorScheme.onBackground) {
                    content()
                }
            },
        )
    }
}
