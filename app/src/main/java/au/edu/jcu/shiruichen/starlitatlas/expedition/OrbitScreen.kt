package au.edu.jcu.shiruichen.starlitatlas.expedition

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.*
import androidx.lifecycle.repeatOnLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

// Original low-resolution geographic silhouettes; navigation is never based on this outline.
private val continents =
    listOf(
        listOf(
            -168.0 to 70.0,
            -130.0 to 70.0,
            -112.0 to 52.0,
            -80.0 to 52.0,
            -53.0 to 46.0,
            -81.0 to 25.0,
            -98.0 to 17.0,
            -117.0 to 32.0,
            -138.0 to 57.0,
        ),
        listOf(
            -81.0 to 12.0,
            -60.0 to 9.0,
            -35.0 to -8.0,
            -49.0 to -30.0,
            -68.0 to -55.0,
            -75.0 to -25.0,
        ),
        listOf(
            -17.0 to 35.0,
            11.0 to 37.0,
            34.0 to 28.0,
            51.0 to 10.0,
            34.0 to -30.0,
            18.0 to -35.0,
            5.0 to -2.0,
            -15.0 to 10.0,
        ),
        listOf(
            -10.0 to 36.0,
            -10.0 to 58.0,
            20.0 to 71.0,
            60.0 to 65.0,
            90.0 to 77.0,
            170.0 to 65.0,
            145.0 to 45.0,
            120.0 to 22.0,
            104.0 to 1.0,
            77.0 to 9.0,
            52.0 to 30.0,
            30.0 to 40.0,
        ),
        listOf(113.0 to -22.0, 131.0 to -12.0, 153.0 to -25.0, 144.0 to -39.0, 115.0 to -34.0),
        listOf(-53.0 to 60.0, -22.0 to 74.0, -38.0 to 83.0, -61.0 to 78.0),
    )

@Composable
fun OrbitMap(rows: List<IssPosition>, selected: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier.fillMaxWidth().aspectRatio(2f).semantics {
            contentDescription =
                "World overview with coarse coastlines and ${rows.size} ISS ground-position samples. Coordinates and UTC times are available below."
        }
    ) {
        fun point(lon: Double, lat: Double) =
            Offset(
                ((lon + 180) / 360 * size.width).toFloat(),
                ((90 - lat) / 180 * size.height).toFloat(),
            )
        drawRect(AtlasPanelInk)
        for (lon in -180..180 step 60) drawLine(
            AtlasGoldMuted.copy(alpha = .25f),
            point(lon.toDouble(), -90.0),
            point(lon.toDouble(), 90.0),
        )
        for (lat in -60..60 step 30) drawLine(
            AtlasGoldMuted.copy(alpha = .25f),
            point(-180.0, lat.toDouble()),
            point(180.0, lat.toDouble()),
        )
        continents.forEach { outline ->
            val p = Path()
            outline.forEachIndexed { i, (lon, lat) ->
                val o = point(lon, lat)
                if (i == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y)
            }
            p.close()
            drawPath(p, AtlasMint.copy(alpha = .12f))
            drawPath(p, AtlasGoldMuted.copy(alpha = .5f), style = Stroke(.7.dp.toPx()))
        }
        rows.zipWithNext().forEach { (a, b) ->
            if (kotlin.math.abs(a.longitude - b.longitude) < 180)
                drawLine(
                    AtlasMint,
                    point(a.longitude, a.latitude),
                    point(b.longitude, b.latitude),
                    2.dp.toPx(),
                )
        }
        rows.forEachIndexed { i, p ->
            drawCircle(
                if (i == selected) AtlasGold else AtlasIvory,
                if (i == selected) 6.dp.toPx() else 2.5.dp.toPx(),
                point(p.longitude, p.latitude),
            )
        }
    }
}

@Composable
fun OrbitScreen(onBack: () -> Unit, vm: ExpeditionViewModel = hiltViewModel()) {
    val rows by vm.orbit.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var follow by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var details by rememberSaveable { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, follow) {
        if (follow)
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    while (true) {
                        vm.loadOrbit()
                        delay(60000)
                    }
                } finally {
                    vm.cancelOperation()
                }
            }
    }
    DisposableEffect(Unit) { onDispose { vm.cancelOperation() } }
    val format = remember {
        DateTimeFormatter.ofPattern("dd MMM HH:mm:ss 'UTC'", Locale.ENGLISH)
            .withZone(ZoneOffset.UTC)
    }
    StudyPage {
        TextButton(onClick = onBack) { Text("Back to ISS Lab") }
        AtlasHeader("Orbit window", "II-F", "Follow a station across a moving Earth.", "station")
        Text(
            "Press Load to send ten sample times (now to +90 minutes) to wheretheiss.at. No user location is used. Positions are provider-computed; this is not a sighting forecast."
        )
        AtlasButton(vm::loadOrbit, enabled = !busy) {
            Text(if (busy) "Connecting…" else "Load 90-minute track")
        }
        OutlinedButton(onClick = { follow = !follow }) {
            Text(if (follow) "Stop live updates" else "Start live updates")
        }
        Text(
            if (follow)
                "Live updates enabled: a new track every 60 seconds while this screen is visible. Updates pause outside the app."
            else "Live updates off. Nothing is polled in the background.",
            style = MaterialTheme.typography.bodySmall,
        )
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            if (rows.isNotEmpty())
                Text("The previous track remains below. Check its time before using it.")
        }
        AtlasPanel {
            OrbitMap(rows, selected)
            Text(
                "West −180° / East +180° · North at top. Coarse geographic teaching map, not for navigation.",
                style = MaterialTheme.typography.bodySmall,
            )
            if (rows.isNotEmpty()) {
                val row = rows[selected.coerceIn(0, rows.lastIndex)]
                Text(
                    "Sample +${selected*10} min",
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasGold,
                )
                Slider(
                    value = selected.toFloat(),
                    onValueChange = { selected = it.toInt() },
                    valueRange = 0f..9f,
                    steps = 8,
                    modifier =
                        Modifier.semantics {
                            contentDescription = "Select a track sample from now to ninety minutes"
                        },
                )
                Text(format.format(Instant.ofEpochSecond(row.timestampSeconds)))
                Text(
                    String.format(
                        Locale.ENGLISH,
                        "Latitude %.2f° · Longitude %.2f° · Altitude %.1f km",
                        row.latitude,
                        row.longitude,
                        row.altitudeKm,
                    )
                )
                Text(
                    "The highlighted point follows the selected sample. Connecting segments are a coarse ground-track approximation; they break at the date line."
                )
            } else Text("Load a track to place the ISS on this map.")
        }
        if (rows.isNotEmpty()) {
            OutlinedButton(onClick = { details = !details }) {
                Text(if (details) "Hide coordinate table" else "Show coordinate table")
            }
            if (details)
                rows.forEach {
                    Text(
                        "${format.format(Instant.ofEpochSecond(it.timestampSeconds))}: ${"%.2f".format(Locale.ENGLISH,it.latitude)}°, ${"%.2f".format(Locale.ENGLISH,it.longitude)}°"
                    )
                }
        }
        Text(
            "A ground track shows where the station is above Earth, not its full 3D orbit. Ninety minutes is a viewing window, not a claim of one exact orbital period. Source: https://wheretheiss.at/w/developer",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
