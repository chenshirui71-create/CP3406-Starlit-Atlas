package au.edu.jcu.shiruichen.starlitatlas.ui.iss

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssCoordinates
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.domain.model.LatitudeRegion
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ArtworkNote
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasButton
import au.edu.jcu.shiruichen.starlitatlas.ui.components.AtlasHeader
import au.edu.jcu.shiruichen.starlitatlas.ui.components.DetailPanel
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ParchmentCard
import au.edu.jcu.shiruichen.starlitatlas.ui.components.SkyArtwork
import au.edu.jcu.shiruichen.starlitatlas.ui.components.StudyPage
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasIvory
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasLine
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun IssScreen(
    onBack: () -> Unit,
    viewModel: IssViewModel = hiltViewModel(),
    onPrediction: () -> Unit = {},
    onOrbit: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    IssContent(state, viewModel::refresh, viewModel::choose, onBack, onPrediction, onOrbit)
}

@Composable
fun IssContent(
    state: IssUiState,
    onRefresh: () -> Unit,
    onChoose: (LatitudeRegion) -> Unit,
    onBack: () -> Unit,
    onPrediction: () -> Unit = {},
    onOrbit: () -> Unit = {},
) {
    var notes by rememberSaveable { mutableStateOf(false) }
    StudyPage {
        TextButton(onClick = onBack) { Text("Back") }
        AtlasHeader(
            "ISS Lab",
            "II-C",
            "Find the station. Read the coordinates. Learn something new.",
            "station",
        )
        OutlinedButton(onClick = onOrbit) { Text("Explore the live map & 90-minute track") }
        if (state.position == null) {
            SkyArtwork("iss", Modifier.fillMaxWidth().height(112.dp))
            ArtworkNote()
        }
        OutlinedButton(onClick = onPrediction, enabled = !state.loading) {
            Text("Try the prediction challenge")
        }
        if (state.position == null) {
            ParchmentCard(title = "Choose to connect") {
                Text(
                    "Connect to wheretheiss.at for a station snapshot. It receives your IP and request metadata. We send no user location or learning records."
                )
                Text("The offline field guide and quizzes work without this connection.")
            }
        }
        AtlasButton(
            onClick = onRefresh,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.loading) "Connecting…"
                else if (state.position == null) "Get ISS position" else "Refresh snapshot"
            )
        }
        if (state.loading) CircularProgressIndicator()
        state.error?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
            if (state.position != null) Text("Refresh failed. The previous snapshot remains below.")
        }
        val position = state.position
        if (position != null) {
            val time =
                DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss 'UTC'", Locale.ENGLISH)
                    .withZone(ZoneOffset.UTC)
                    .format(Instant.ofEpochSecond(position.timestampSeconds))
            Text("Snapshot • $time", style = MaterialTheme.typography.titleMedium)
            Text(
                "Provider-computed position at that time, not continuous tracking or a sighting forecast."
            )
            CoordinateGrid(position)
            Text(
                "Latitude: ${coordinate(position.latitude)}° • Longitude: ${coordinate(position.longitude)}°"
            )
            Text(String.format(Locale.ENGLISH, "Altitude: %.1f km", position.altitudeKm))
            ParchmentCard(title = "Read this snapshot") {
                Text("Is the ISS north of the equator, south of it, or on it?")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LatitudeRegion.entries.forEach { region ->
                        OutlinedButton(
                            onClick = { onChoose(region) },
                            enabled = state.choice == null && !state.loading,
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = AtlasIvory,
                                    disabledContentColor = AtlasIvory.copy(alpha = 0.7f),
                                ),
                            border = BorderStroke(1.dp, AtlasIvory.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                if (state.choice == region) "Your choice: ${region.label}"
                                else region.label
                            )
                        }
                    }
                }
                state.choice?.let { choice ->
                    val correct = IssCoordinates.latitudeRegion(position.latitude)
                    Text(
                        if (choice == correct) "Correct! ${correct.label}."
                        else "Answer: ${correct.label}."
                    )
                    Text(
                        "Positive latitude is north, negative is south, and exactly zero is the equator. " +
                            "Longitude measures east (+) or west (−) of the prime meridian; it does not determine north or south."
                    )
                    Text("The answer uses the unrounded latitude, not just the displayed digits.")
                }
                Text("Exploration only: this activity is not added to quiz statistics.")
            }
        }
        DetailPanel("Snapshot notes & source", notes, { notes = !notes }) {
            Text(
                "Snapshots are reused for 30 seconds. Refresh later for a newer position; there is no background polling.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Source: wheretheiss.at • https://wheretheiss.at/w/developer",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "This grid is not a terrain map. A position above an area does not mean the ISS is visible there. " +
                    "Visibility also depends on lighting, the horizon and local conditions.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun coordinate(value: Double): String =
    if (value != 0.0 && kotlin.math.abs(value) < 0.001) {
        if (value > 0) ">0 (less than 0.001)" else "<0 (less than 0.001 in magnitude)"
    } else String.format(Locale.ENGLISH, "%.3f", value)

@Composable
private fun CoordinateGrid(position: IssPosition) {
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val accent = MaterialTheme.colorScheme.primary
    val (x, y) = IssCoordinates.gridPoint(position)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("North (+90°)", style = MaterialTheme.typography.labelMedium)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(.8.dp, AtlasLine),
        ) {
            Canvas(
                Modifier.fillMaxWidth().aspectRatio(2f).semantics {
                    contentDescription =
                        "ISS coordinate grid. North at top, east at right. " +
                            "Latitude ${position.latitude} degrees, longitude ${position.longitude} degrees."
                }
            ) {
                for (i in 1..5) {
                    val px = size.width * i / 6
                    drawLine(gridColor, Offset(px, 0f), Offset(px, size.height))
                }
                for (i in 1..3) {
                    val py = size.height * i / 4
                    drawLine(gridColor, Offset(0f, py), Offset(size.width, py))
                }
                drawLine(
                    accent.copy(alpha = 0.5f),
                    Offset(0f, size.height / 2),
                    Offset(size.width, size.height / 2),
                    2.dp.toPx(),
                )
                val point = Offset(x * size.width, y * size.height)
                drawCircle(accent.copy(alpha = 0.25f), 15.dp.toPx(), point)
                drawCircle(accent, 5.dp.toPx(), point)
                drawCircle(accent, 10.dp.toPx(), point, style = Stroke(1.dp.toPx()))
            }
        }
        Text(
            "West (−180°) • Equator (0° latitude) • East (+180°)",
            style = MaterialTheme.typography.labelSmall,
        )
        Text("South (−90°)", style = MaterialTheme.typography.labelMedium)
    }
}
