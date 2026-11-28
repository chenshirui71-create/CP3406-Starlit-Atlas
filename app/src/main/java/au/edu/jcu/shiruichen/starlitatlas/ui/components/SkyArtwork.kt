package au.edu.jcu.shiruichen.starlitatlas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import kotlin.math.*

/** Original teaching schematics. No invented precise sky coordinates or visibility forecasts. */
@Composable
fun SkyArtwork(kind: String, modifier: Modifier = Modifier) {
    val description =
        when (kind) {
            "mercury" -> "Schematic grey cratered Mercury; not a surface photograph."
            "venus" -> "Schematic Venus with warm cloud bands; not a surface photograph."
            "jupiter" -> "Schematic Jupiter with alternating atmospheric bands."
            "saturn" -> "Schematic Saturn with rings drawn as separate arcs."
            "depth" -> "Viewpoint rays toward stars at different schematic distances."
            "seasons" -> "Earth at four points on a schematic orbit around the Sun; not to scale."
            "iss" ->
                "Schematic space station with paired solar panels above Earth's curved horizon."
            "sky" -> "Decorative horizon and crescent Moon; not a prediction of tonight's phase."
            "patterns" ->
                "An illustrative star pattern. Connections help show a shape; this is not a named constellation."
            "regions" ->
                "Illustrative sky-region boundaries with stars; not an official constellation map."
            else -> "Illustrative star pattern; not an actual sky map."
        }
    Canvas(modifier.semantics { contentDescription = description }) {
        val w = size.width
        val h = size.height
        val s = min(w, h)
        val lavender = AtlasGold
        val mint = AtlasMint
        val amber = AtlasGold
        drawRect(Brush.linearGradient(listOf(Color(0xFF10192B), Color(0xFF0B1222))))
        for (i in 0..22) {
            val x = ((i * 137 + 31) % 997) / 997f * w
            val y = ((i * 83 + 43) % 431) / 431f * h
            drawCircle(
                lavender.copy(alpha = .25f + (i % 3) * .1f),
                (if (i % 7 == 0) 1.6f else .8f).dp.toPx(),
                Offset(x, y),
            )
        }
        if (kind in listOf("mercury", "venus", "jupiter", "saturn", "planets")) {
            val p = Offset(w * .5f, h * .5f)
            val rad = s * .29f
            val base =
                when (kind) {
                    "mercury" -> Color(0xFFAAA6AE)
                    "venus" -> Color(0xFFF0C18D)
                    "jupiter" -> Color(0xFFE7BD96)
                    else -> Color(0xFFEBD5A8)
                }
            if (kind == "saturn" || kind == "planets")
                rotate(-18f, p) {
                    repeat(4) { i ->
                        drawOval(
                            amber.copy(alpha = .3f + i * .12f),
                            Offset(
                                p.x - rad * 1.9f - i * 2.dp.toPx(),
                                p.y - rad * .5f - i * 1.dp.toPx(),
                            ),
                            Size(rad * 3.8f + i * 4.dp.toPx(), rad + i * 2.dp.toPx()),
                            style = Stroke(2.dp.toPx()),
                        )
                    }
                }
            val circle =
                Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            p - Offset(rad, rad),
                            p + Offset(rad, rad),
                        )
                    )
                }
            clipPath(circle) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(
                            base,
                            base.copy(
                                red = base.red * .45f,
                                green = base.green * .45f,
                                blue = base.blue * .55f,
                            ),
                        ),
                        p - Offset(rad * .4f, rad * .45f),
                        rad * 2,
                    ),
                    rad,
                    p,
                )
                if (kind == "jupiter" || kind == "venus")
                    repeat(7) { i ->
                        drawOval(
                            (if (i % 2 == 0) Color(0xFF805A51) else Color(0xFFFFE1B4)).copy(
                                alpha = .45f
                            ),
                            Offset(p.x - rad * 1.4f, p.y - rad + i * rad * .29f),
                            Size(rad * 2.8f, rad * .22f),
                        )
                    }
                if (kind == "mercury")
                    repeat(12) { i ->
                        val a = i * 2.4f
                        val d = rad * (.18f + (i % 4) * .18f)
                        val c = p + Offset(cos(a) * d, sin(a) * d)
                        drawCircle(
                            Color(0xFF4D4E60).copy(alpha = .5f),
                            rad * (.04f + (i % 3) * .025f),
                            c,
                            style = Stroke(1.dp.toPx()),
                        )
                    }
            }
            drawCircle(lavender.copy(alpha = .25f), rad, p, style = Stroke(1.dp.toPx()))
            if (kind == "saturn" || kind == "planets")
                rotate(-18f, p) {
                    repeat(4) { i ->
                        drawArc(
                            amber.copy(alpha = .5f + i * .1f),
                            0f,
                            180f,
                            false,
                            Offset(
                                p.x - rad * 1.9f - i * 2.dp.toPx(),
                                p.y - rad * .5f - i * 1.dp.toPx(),
                            ),
                            Size(rad * 3.8f + i * 4.dp.toPx(), rad + i * 2.dp.toPx()),
                            style = Stroke(2.dp.toPx()),
                        )
                    }
                }
        } else if (kind == "iss") {
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF204F6D), Color(0xFF122136))),
                w * .9f,
                Offset(w * .5f, h + w * .77f),
            )
            val c = Offset(w * .5f, h * .42f)
            rotate(-15f, c) {
                drawLine(
                    Color(0xFFE8ECFF),
                    c - Offset(w * .28f, 0f),
                    c + Offset(w * .28f, 0f),
                    4.dp.toPx(),
                )
                for (side in listOf(-1, 1)) for (band in listOf(-1, 1)) {
                    val x = c.x + side * w * .2f - w * .065f
                    val y = c.y + band * h * .15f - h * .09f
                    drawRect(Color(0xFF6579B0), Offset(x, y), Size(w * .13f, h * .18f))
                    repeat(4) { i ->
                        drawLine(
                            lavender,
                            Offset(x + i * w * .0325f, y),
                            Offset(x + i * w * .0325f, y + h * .18f),
                            .5.dp.toPx(),
                        )
                    }
                }
                drawRoundRect(
                    Color(0xFFDCE3F2),
                    c - Offset(w * .025f, h * .16f),
                    Size(w * .05f, h * .32f),
                    androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                )
            }
        } else if (kind == "seasons") {
            val c = Offset(w * .5f, h * .5f)
            drawOval(
                lavender.copy(alpha = .5f),
                Offset(w * .14f, h * .19f),
                Size(w * .72f, h * .62f),
                style = Stroke(1.dp.toPx()),
            )
            drawCircle(amber, s * .09f, c)
            repeat(4) { i ->
                val a = (i * PI / 2).toFloat()
                drawCircle(mint, s * .035f, c + Offset(cos(a) * w * .36f, sin(a) * h * .31f))
            }
        } else if (kind == "sky") {
            drawCircle(Color(0xFFEFE6D0), s * .18f, Offset(w * .7f, h * .32f))
            drawCircle(Color(0xFF10162E), s * .16f, Offset(w * .75f, h * .27f))
            val ridge =
                Path().apply {
                    moveTo(0f, h * .9f)
                    lineTo(w * .16f, h * .68f)
                    lineTo(w * .35f, h * .85f)
                    lineTo(w * .65f, h * .58f)
                    lineTo(w, h * .8f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
            drawPath(ridge, Color(0xFF05060F))
        } else if (kind == "depth") {
            val eye = Offset(w * .12f, h * .78f)
            for ((i, p) in
                listOf(
                        Offset(w * .4f, h * .48f),
                        Offset(w * .63f, h * .34f),
                        Offset(w * .85f, h * .15f),
                    )
                    .withIndex()) {
                drawLine(lavender.copy(alpha = .4f), eye, p, 1.dp.toPx())
                drawCircle(listOf(mint, amber, Color.White)[i], (4 + i).dp.toPx(), p)
            }
            drawCircle(lavender, 4.dp.toPx(), eye)
        } else {
            val points =
                listOf(
                    Offset(w * .2f, h * .3f),
                    Offset(w * .38f, h * .62f),
                    Offset(w * .5f, h * .42f),
                    Offset(w * .68f, h * .7f),
                    Offset(w * .82f, h * .25f),
                )
            if (kind == "regions") {
                drawLine(
                    lavender.copy(alpha = .6f),
                    Offset(w * .08f, h * .75f),
                    Offset(w * .55f, h * .75f),
                    1.dp.toPx(),
                )
                drawLine(
                    lavender.copy(alpha = .6f),
                    Offset(w * .55f, h * .75f),
                    Offset(w * .55f, h * .15f),
                    1.dp.toPx(),
                )
                drawLine(
                    lavender.copy(alpha = .6f),
                    Offset(w * .55f, h * .15f),
                    Offset(w * .93f, h * .15f),
                    1.dp.toPx(),
                )
            } else
                points.zipWithNext().forEach { (a, b) ->
                    drawLine(mint.copy(alpha = .55f), a, b, 1.dp.toPx())
                }
            points.forEachIndexed { i, p ->
                drawCircle(Color.White, (if (i == 2) 4f else 2.5f).dp.toPx(), p)
            }
        }
    }
}

@Composable
fun ArtworkNote(text: String = "Teaching schematic • not to scale") {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
