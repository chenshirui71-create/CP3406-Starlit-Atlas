package au.edu.jcu.shiruichen.starlitatlas.ui.components

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import kotlin.math.*
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private data class Star(val x: Float, val y: Float, val r: Float, val layer: Int, val phase: Float)

/** Static gradients are cached separately; 64 dust points update at ten frames per second. */
@Composable
fun StarfieldBackground(modifier: Modifier = Modifier) {
    val calm = LocalReduceMotion.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stars = remember {
        val rng = Random(15030262)
        List(64) {
            Star(rng.nextFloat(), rng.nextFloat(), .5f + rng.nextFloat(), it % 3, rng.nextFloat())
        }
    }
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(calm, lifecycle) {
        if (calm) phase.floatValue = 0f
        else
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    phase.floatValue = (SystemClock.uptimeMillis() % 180000) / 180000f
                    delay(100)
                }
            }
    }
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val background =
                    Brush.verticalGradient(listOf(VoidBlack, DeepNavy, Color(0xFF101A2C)))
                val glow =
                    Brush.radialGradient(
                        listOf(AtlasGold.copy(alpha = .055f), Color.Transparent),
                        Offset(size.width * .85f, size.height * .12f),
                        size.width * .95f,
                    )
                onDrawBehind {
                    drawRect(background)
                    drawRect(glow)
                    drawArc(
                        AtlasGold.copy(alpha = .15f),
                        200f,
                        290f,
                        false,
                        Offset(size.width * .15f, -size.width * .1f),
                        Size(size.width * 1.2f, size.width * 1.2f),
                        style = Stroke(.7.dp.toPx()),
                    )
                    drawArc(
                        AtlasGold.copy(alpha = .1f),
                        190f,
                        300f,
                        false,
                        Offset(-size.width * .7f, size.height * .6f),
                        Size(size.width * 1.4f, size.width * 1.4f),
                        style = Stroke(.6.dp.toPx()),
                    )
                    for (i in 0..80) drawCircle(
                        Color.White.copy(alpha = .025f),
                        .5.dp.toPx(),
                        Offset(
                            ((i * 137) % 997) / 997f * size.width,
                            ((i * 61) % 431) / 431f * size.height,
                        ),
                    )
                }
            }
        )
        Canvas(Modifier.fillMaxSize()) {
            val t = phase.floatValue
            if (size.height > 0f)
                stars.forEachIndexed { i, s ->
                    val p =
                        Offset(
                            s.x * size.width,
                            (s.y * size.height + t * size.height * (s.layer + 1)) % size.height,
                        )
                    val a =
                        if (calm) .55f
                        else (.45f + .3f * sin(2 * PI.toFloat() * (t * 24 + s.phase)))
                    val color =
                        (if (i % 9 == 0) AtlasMint else if (i % 13 == 0) AtlasGold else AtlasIvory)
                            .copy(alpha = a)
                    drawCircle(color, s.r.dp.toPx(), p)
                    if (i % 17 == 0) {
                        drawLine(
                            color,
                            p - Offset(4.dp.toPx(), 0f),
                            p + Offset(4.dp.toPx(), 0f),
                            .6.dp.toPx(),
                        )
                        drawLine(
                            color,
                            p - Offset(0f, 4.dp.toPx()),
                            p + Offset(0f, 4.dp.toPx()),
                            .6.dp.toPx(),
                        )
                    }
                }
        }
    }
}
