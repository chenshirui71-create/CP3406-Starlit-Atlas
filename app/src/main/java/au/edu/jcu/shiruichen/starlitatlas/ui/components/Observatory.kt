package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import kotlin.math.*

/** A single visual language for all learning, settings and instrument panels. */
@Composable
fun AtlasPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier.fillMaxWidth(),
        shape = CutCornerShape(9.dp),
        color = AtlasPanelInk.copy(alpha = .96f),
        contentColor = AtlasIvory,
        border = BorderStroke(.8.dp, AtlasLine),
    ) {
        Column(
            Modifier.drawWithCache {
                    val inset = 5.dp.toPx()
                    val arm = 11.dp.toPx()
                    onDrawWithContent {
                        drawContent()
                        val c = AtlasGold.copy(alpha = .52f)
                        val width = .65.dp.toPx()
                        listOf(
                                Offset(inset, inset),
                                Offset(size.width - inset, inset),
                                Offset(inset, size.height - inset),
                                Offset(size.width - inset, size.height - inset),
                            )
                            .forEachIndexed { i, p ->
                                val dx = if (i % 2 == 0) arm else -arm
                                val dy = if (i < 2) arm else -arm
                                drawLine(c, p, p + Offset(dx, 0f), width)
                                drawLine(c, p, p + Offset(0f, dy), width)
                            }
                    }
                }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun AtlasHeader(title: String, index: String, subtitle: String, glyph: String = "compass") {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AtlasGlyph(glyph, Modifier.size(24.dp))
            Text(
                "$index / OBSERVATORY JOURNAL",
                style = MaterialTheme.typography.labelSmall,
                color = AtlasGoldMuted,
            )
        }
        Text(title, style = MaterialTheme.typography.headlineLarge, color = AtlasGold)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AtlasRule()
    }
}

@Composable
fun AtlasRule() {
    Canvas(Modifier.fillMaxWidth().height(9.dp)) {
        val x = size.width / 2
        val y = size.height / 2
        val d = 3.dp.toPx()
        drawLine(AtlasLine, Offset(0f, y), Offset(x - 13.dp.toPx(), y), .65.dp.toPx())
        drawLine(AtlasLine, Offset(x + 13.dp.toPx(), y), Offset(size.width, y), .65.dp.toPx())
        val p =
            Path().apply {
                moveTo(x, y - d)
                lineTo(x + d, y)
                lineTo(x, y + d)
                lineTo(x - d, y)
                close()
            }
        drawPath(p, AtlasGold)
    }
}

/** Decorative original line art; labels carry the action or data, not the drawing. */
@Composable
fun AtlasGlyph(kind: String, modifier: Modifier = Modifier, color: Color = AtlasGold) {
    Canvas(modifier) {
        val s = min(size.width, size.height)
        val c = center
        val radius = s * .34f
        val stroke = Stroke((s * .025f).coerceAtLeast(1f))
        fun line(a: Offset, b: Offset) = drawLine(color, a, b, stroke.width)
        when (kind) {
            "chart" -> {
                drawCircle(color, radius, c, style = stroke)
                drawOval(
                    color,
                    Offset(c.x - radius * .45f, c.y - radius),
                    Size(radius * .9f, radius * 2),
                    style = stroke,
                )
                drawOval(
                    color,
                    Offset(c.x - radius, c.y - radius * .4f),
                    Size(radius * 2, radius * .8f),
                    style = stroke,
                )
                line(c - Offset(radius, 0f), c + Offset(radius, 0f))
                line(c - Offset(0f, radius), c + Offset(0f, radius))
            }
            "orbit",
            "planet" -> {
                rotate(-25f, c) {
                    drawOval(
                        color,
                        Offset(c.x - radius * 1.35f, c.y - radius * .5f),
                        Size(radius * 2.7f, radius),
                        style = stroke,
                    )
                }
                drawCircle(color, radius * .47f, c, style = stroke)
                drawCircle(color, s * .045f, c + Offset(radius * .85f, -radius * .35f))
            }
            "instrument" -> {
                val top = c - Offset(0f, radius)
                val a = c + Offset(-radius * .75f, radius)
                val b = c + Offset(radius * .75f, radius)
                line(top, a)
                line(top, b)
                line(a, b)
                drawArc(
                    color,
                    20f,
                    140f,
                    false,
                    Offset(c.x - radius, c.y - radius * .45f),
                    Size(radius * 2, radius * 1.5f),
                    style = stroke,
                )
                drawCircle(color, radius * .18f, c, style = stroke)
                line(c, c + Offset(radius * .8f, -radius * .25f))
            }
            "audio" -> {
                for (i in -2..2) {
                    val x = c.x + i * s * .12f
                    val h = s * (.12f + .1f * (2 - abs(i)))
                    line(Offset(x, c.y - h), Offset(x, c.y + h))
                }
            }
            "clock" -> {
                drawCircle(color, radius, c, style = stroke)
                line(c, c - Offset(0f, radius * .65f))
                line(c, c + Offset(radius * .5f, radius * .15f))
            }
            "moon" -> {
                drawArc(
                    color,
                    50f,
                    280f,
                    false,
                    Offset(c.x - radius, c.y - radius),
                    Size(radius * 2, radius * 2),
                    style = stroke,
                )
                line(
                    c + Offset(radius * .25f, -radius * .75f),
                    c + Offset(radius * .25f, -radius * .2f),
                )
                line(c + Offset(0f, -radius * .47f), c + Offset(radius * .5f, -radius * .47f))
            }
            "station" -> {
                rotate(-12f, c) {
                    line(c - Offset(radius * 1.25f, 0f), c + Offset(radius * 1.25f, 0f))
                    drawRoundRect(
                        color,
                        Offset(c.x - s * .035f, c.y - radius * .75f),
                        Size(s * .07f, radius * 1.5f),
                        androidx.compose.ui.geometry.CornerRadius(2f),
                    )
                    for (side in listOf(-1, 1)) for (band in listOf(-1, 1)) {
                        val x = c.x + side * radius * .8f - radius * .28f
                        val y = c.y + band * radius * .46f - radius * .34f
                        drawRect(
                            color,
                            Offset(x, y),
                            Size(radius * .56f, radius * .68f),
                            style = stroke,
                        )
                        line(
                            Offset(x + radius * .28f, y),
                            Offset(x + radius * .28f, y + radius * .68f),
                        )
                    }
                }
            }
            else -> {
                drawCircle(color, radius, c, style = stroke)
                for (i in 0..7) {
                    val a = (i * PI / 4).toFloat()
                    val u = Offset(cos(a), sin(a))
                    line(c + u * (radius * .8f), c + u * radius)
                }
                val p =
                    Path().apply {
                        moveTo(c.x, c.y - radius * .83f)
                        lineTo(c.x + radius * .2f, c.y)
                        lineTo(c.x, c.y + radius * .83f)
                        lineTo(c.x - radius * .2f, c.y)
                        close()
                    }
                drawPath(p, color)
                line(c - Offset(radius * .5f, 0f), c + Offset(radius * .5f, 0f))
            }
        }
    }
}

@Composable
fun AtlasPair(
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
    minimumPairWidth: androidx.compose.ui.unit.Dp = 340.dp,
) {
    val scale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < minimumPairWidth || scale > 1.3f)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                first(Modifier.fillMaxWidth())
                second(Modifier.fillMaxWidth())
            }
        else
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                first(Modifier.weight(1f))
                second(Modifier.weight(1f))
            }
    }
}

/** A data gauge: null draws only the engraved scale, with no invented zero percent. */
@Composable
fun AtlasGauge(value: Int?, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = min(size.width, size.height) * .39f
        val c = center
        drawCircle(AtlasLine, radius, c, style = Stroke(1.dp.toPx()))
        for (i in 0..39) {
            val a = (i * PI / 20 - PI / 2).toFloat()
            val u = Offset(cos(a), sin(a))
            drawLine(
                AtlasGold.copy(alpha = if (i % 5 == 0) .85f else .4f),
                c + u * (radius + 3.dp.toPx()),
                c + u * (radius + if (i % 5 == 0) 9.dp.toPx() else 6.dp.toPx()),
                .7.dp.toPx(),
            )
        }
        drawCircle(AtlasLine.copy(alpha = .5f), radius * .8f, c, style = Stroke(5.dp.toPx()))
        if (value != null && value > 0)
            drawArc(
                AtlasMint,
                -90f,
                value.coerceIn(0, 100) * 3.6f,
                false,
                Offset(c.x - radius * .8f, c.y - radius * .8f),
                Size(radius * 1.6f, radius * 1.6f),
                style = Stroke(5.dp.toPx(), cap = StrokeCap.Round),
            )
        drawLine(AtlasGold, c - Offset(5.dp.toPx(), 0f), c + Offset(5.dp.toPx(), 0f), 1.dp.toPx())
        drawLine(AtlasGold, c - Offset(0f, 5.dp.toPx()), c + Offset(0f, 5.dp.toPx()), 1.dp.toPx())
    }
}
