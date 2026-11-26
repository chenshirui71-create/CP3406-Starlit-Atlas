package au.edu.jcu.shiruichen.starlitatlas.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * True when the user turned on calm mode. Animated components read this and stay still,
 * so one setting reduces motion everywhere.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

private val AtlasColorScheme = darkColorScheme(
    primary = Lavender,
    onPrimary = VoidBlack,
    primaryContainer = Indigo,
    onPrimaryContainer = StarWhite,
    secondary = AuroraTeal,
    onSecondary = VoidBlack,
    secondaryContainer = Color(0xFF12383A),
    onSecondaryContainer = AuroraTeal,
    tertiary = Amber,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = StarWhite,
    surface = DeepNavy,
    onSurface = StarWhite,
    surfaceVariant = Indigo,
    onSurfaceVariant = Lavender,
    outline = Color(0xFF6C77B8),
    outlineVariant = Color(0xFF2B3166),
    error = Color(0xFFFF8A80),
    onError = VoidBlack
)

// Different radii for different jobs, rather than one radius everywhere.
private val AtlasShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

@Composable
fun StarlitAtlasTheme(
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = AtlasColorScheme,
            typography = AtlasTypography,
            shapes = AtlasShapes,
            content = content
        )
    }
}
