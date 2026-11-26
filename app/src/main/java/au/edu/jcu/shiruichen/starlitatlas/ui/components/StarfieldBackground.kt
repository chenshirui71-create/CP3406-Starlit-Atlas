package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.Amber
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AuroraTeal
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.DeepNavy
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.Lavender
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.LocalReduceMotion
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarWhite
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** One star. Positions are fractions of the canvas so the field scales to any screen. */
private data class Star(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val layer: Int,
    val twinkleCycles: Int,
    val phase: Float,
    val color: Color,
    val sparkle: Boolean
)

// One full animation loop. Layers drift a whole number of screens per loop, so it wraps seamlessly.
private const val LOOP_MILLIS = 180_000

private fun generateStars(seed: Long, count: Int = 150): List<Star> {
    val random = Random(seed)
    val palette = listOf(StarWhite, StarWhite, StarWhite, Lavender, AuroraTeal, Amber)
    return List(count) { index ->
        // Roughly half the stars sit in the far layer, which drifts slowest and is dimmest.
        val layer = when {
            index % 10 < 5 -> 0
            index % 10 < 8 -> 1
            else -> 2
        }
        Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radiusDp = 0.5f + layer * 0.45f + random.nextFloat() * 0.4f,
            layer = layer,
            twinkleCycles = 20 + random.nextInt(40),
            phase = random.nextFloat(),
            color = palette[random.nextInt(palette.size)],
            sparkle = layer == 2 && random.nextFloat() < 0.5f
        )
    }
}

/**
 * Full-screen night sky: a deep gradient, soft nebula glows and three parallax star layers.
 * Motion stops when calm mode is on ([LocalReduceMotion]).
 */
@Composable
fun StarfieldBackground(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val stars = remember { generateStars(seed = 15030262L) }

    val time: State<Float> = if (reduceMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "starfield").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = LOOP_MILLIS, easing = LinearEasing)),
            label = "starfieldTime"
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                0f to VoidBlack,
                0.6f to DeepNavy,
                1f to Color(0xFF14183F)
            )
        )

        // Static nebula glows. Each is a faint radial gradient, drawn once per frame at no real cost.
        fun glow(color: Color, alpha: Float, center: Offset, radius: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
        glow(Lavender, 0.16f, Offset(w * 0.85f, h * 0.12f), w * 0.9f)
        glow(AuroraTeal, 0.08f, Offset(w * 0.05f, h * 0.78f), w * 0.8f)
        glow(Amber, 0.04f, Offset(w * 0.6f, h * 0.55f), w * 0.6f)

        // Read the animated value here, in the draw phase, so frames do not trigger recomposition.
        val t = time.value
        val twoPi = (2.0 * PI).toFloat()
        stars.forEach { star ->
            val wholeScreensPerLoop = (star.layer + 1).toFloat()
            val y = (star.y * h + t * h * wholeScreensPerLoop) % h
            val x = star.x * w
            val twinkle = 0.55f + 0.45f * sin(twoPi * (t * star.twinkleCycles + star.phase))
            val alpha = (twinkle * (0.5f + 0.2f * star.layer)).coerceIn(0f, 1f)
            val color = star.color.copy(alpha = alpha)
            val radius = star.radiusDp.dp.toPx()

            drawCircle(color = color, radius = radius, center = Offset(x, y))
            if (star.sparkle) {
                val arm = radius * 5f
                drawLine(color, Offset(x - arm, y), Offset(x + arm, y), strokeWidth = 1f)
                drawLine(color, Offset(x, y - arm), Offset(x, y + arm), strokeWidth = 1f)
            }
        }
    }
}
