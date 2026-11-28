package au.edu.jcu.shiruichen.starlitatlas.ui.prediction

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ArtworkNote
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasButton
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasHeader
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasPanel
import au.edu.jcu.shiruichen.starlitatlas.ui.components.SkyArtwork
import au.edu.jcu.shiruichen.starlitatlas.ui.components.StudyPage
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasLine
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@Composable
fun PredictionScreen(onBack: () -> Unit, viewModel: PredictionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.saving) {}
    PredictionContent(state, viewModel::start, viewModel::choose, viewModel::submit, onBack)
}

@Composable
fun PredictionContent(
    state: PredictionUiState,
    onStart: () -> Unit,
    onChoose: (Double, Double) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    var manual by rememberSaveable { mutableStateOf(false) }
    var latitude by rememberSaveable(state.round?.id) { mutableStateOf("") }
    var longitude by rememberSaveable(state.round?.id) { mutableStateOf("") }
    val busy = state.loading || state.saving
    val editable = !busy && state.record == null && state.round != null
    StudyPage {
        TextButton(onClick = onBack, enabled = !state.saving) { Text("Back") }
        AtlasHeader(
            "Where next?",
            "II-D",
            "Predict the ISS ground position 10 minutes after the blue sample.",
            "station",
        )
        if (state.round == null) {
            SkyArtwork("iss", Modifier.fillMaxWidth().height(120.dp))
            ArtworkNote()
        }
        AtlasButton(onClick = onStart, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (state.loading) "Preparing…"
                else if (state.round == null) "Start online challenge" else "New round"
            )
        }
        if (state.round == null)
            Text(
                "This connects to wheretheiss.at, which sees your IP and normal request details. " +
                    "No user location or learning records are sent. Offline quizzes remain available."
            )
        if (state.loading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val round = state.round
        if (round != null) {
            val time =
                DateTimeFormatter.ofPattern("dd MMM HH:mm 'UTC'", Locale.ENGLISH)
                    .withZone(ZoneOffset.UTC)
            Text(
                "Blue sample: ${time.format(Instant.ofEpochSecond(round.current.timestampSeconds))}"
            )
            Text(
                "Target time: ${time.format(Instant.ofEpochSecond(round.target.timestampSeconds))}"
            )
            Text(
                "Tap the grid to place your guess. The grey marker is 10 minutes before the blue one."
            )
            PredictionGrid(
                round,
                state.guess,
                reveal = state.record != null,
                enabled = editable,
                onChoose = onChoose,
            )
            Text(
                "Grey dot: earlier • Blue ring: start • Amber cross: guess • Green diamond: forecast",
                style = MaterialTheme.typography.labelMedium,
            )
            state.guess?.let {
                Text(
                    String.format(
                        Locale.ENGLISH,
                        "Your guess: %.2f° latitude, %.2f° longitude",
                        it.latitude,
                        it.longitude,
                    )
                )
            }
            OutlinedButton(onClick = { manual = !manual }) {
                Text(if (manual) "Hide coordinate entry" else "Enter coordinates instead")
            }
            if (manual) {
                OutlinedTextField(
                    value = latitude,
                    onValueChange = { latitude = it },
                    enabled = editable,
                    label = { Text("Latitude (−90 to 90)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = longitude,
                    onValueChange = { longitude = it },
                    enabled = editable,
                    label = { Text("Longitude (−180 to 180)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedButton(
                    onClick = {
                        onChoose(
                            latitude.toDoubleOrNull() ?: Double.NaN,
                            longitude.toDoubleOrNull() ?: Double.NaN,
                        )
                    },
                    enabled = editable,
                ) {
                    Text("Use coordinates")
                }
            }
            AtlasButton(
                onClick = onSubmit,
                enabled = editable && state.guess != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.saving) "Saving…" else "Check and save")
            }
            state.record?.let { record ->
                AtlasPanel {
                    Text(
                        "${record.score} / 100 practice points",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        String.format(
                            Locale.ENGLISH,
                            "%.0f km from the provider's forecast ground position",
                            record.errorKm,
                        )
                    )
                    Text(
                        String.format(
                            Locale.ENGLISH,
                            "Forecast: %.2f° latitude, %.2f° longitude",
                            record.targetLatitude,
                            record.targetLongitude,
                        )
                    )
                    Text("Saved to Progress. New round lets you try a different snapshot.")
                    Text(
                        "How points work: start with 100, subtract one point per 100 km (rounded), minimum zero. " +
                            "This is a practice rule, not a measure of mastery."
                    )
                }
            }
        }
        Text(
            "The green answer is an orbital forecast computed in advance, not a later observation. " +
                "You do not need to wait 10 minutes. Two samples do not uniquely determine an orbit.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "The rectangular grid distorts distance near the poles. Error uses a spherical-Earth great-circle approximation, " +
                "not a straight line on the screen. This is not a terrain map or a sighting forecast.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "Source: wheretheiss.at • https://wheretheiss.at/w/developer",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun PredictionGrid(
    round: PredictionRound,
    guess: GeoGuess?,
    reveal: Boolean,
    enabled: Boolean,
    onChoose: (Double, Double) -> Unit,
) {
    val grid = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
    val earlier = Color(0xFFB4B8C6)
    val start = Color(0xFFAEBBFF)
    val chosen = Color(0xFFFFB86B)
    val answer = Color(0xFF7CF5D0)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("North +90°", style = MaterialTheme.typography.labelMedium)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(.8.dp, AtlasLine),
        ) {
            Canvas(
                Modifier.fillMaxWidth()
                    .aspectRatio(2f)
                    .semantics {
                        contentDescription =
                            "Prediction grid. North at top and east at right. Earlier latitude ${round.earlier.latitude}, longitude ${round.earlier.longitude}. Start latitude ${round.current.latitude}, longitude ${round.current.longitude}. Use coordinate entry as an alternative to tapping."
                    }
                    .pointerInput(enabled) {
                        if (enabled)
                            detectTapGestures { point ->
                                onChoose(
                                    (90.0 - point.y.toDouble() / size.height * 180).coerceIn(
                                        -90.0,
                                        90.0,
                                    ),
                                    (point.x.toDouble() / size.width * 360 - 180).coerceIn(
                                        -180.0,
                                        180.0,
                                    ),
                                )
                            }
                    }
            ) {
                for (i in 1..5) drawLine(
                    grid,
                    Offset(size.width * i / 6, 0f),
                    Offset(size.width * i / 6, size.height),
                )
                for (i in 1..3) drawLine(
                    grid,
                    Offset(0f, size.height * i / 4),
                    Offset(size.width, size.height * i / 4),
                )
                fun point(lat: Double, lon: Double) =
                    Offset(
                        ((lon + 180) / 360 * size.width).toFloat(),
                        ((90 - lat) / 180 * size.height).toFloat(),
                    )
                val old = point(round.earlier.latitude, round.earlier.longitude)
                val current = point(round.current.latitude, round.current.longitude)
                if (abs(round.earlier.longitude - round.current.longitude) <= 180)
                    drawLine(earlier, old, current, 2.dp.toPx())
                drawCircle(earlier, 4.dp.toPx(), old)
                drawCircle(start, 7.dp.toPx(), current, style = Stroke(2.dp.toPx()))
                guess?.let {
                    val p = point(it.latitude, it.longitude)
                    drawCircle(chosen, 10.dp.toPx(), p, style = Stroke(2.dp.toPx()))
                    drawLine(
                        chosen,
                        p - Offset(5.dp.toPx(), 0f),
                        p + Offset(5.dp.toPx(), 0f),
                        2.dp.toPx(),
                    )
                }
                if (reveal) {
                    val p = point(round.target.latitude, round.target.longitude)
                    drawCircle(answer.copy(alpha = 0.25f), 16.dp.toPx(), p)
                    val d = 7.dp.toPx()
                    val diamond =
                        androidx.compose.ui.graphics.Path().apply {
                            moveTo(p.x, p.y - d)
                            lineTo(p.x + d, p.y)
                            lineTo(p.x, p.y + d)
                            lineTo(p.x - d, p.y)
                            close()
                        }
                    drawPath(diamond, answer)
                }
            }
        }
        Text(
            "West −180° • Equator at centre • East +180° • South −90°",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
