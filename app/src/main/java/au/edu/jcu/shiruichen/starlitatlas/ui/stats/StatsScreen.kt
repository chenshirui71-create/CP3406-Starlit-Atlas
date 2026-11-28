package au.edu.jcu.shiruichen.starlitatlas.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StatsScreen(modifier: Modifier = Modifier, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatsContent(
        state,
        viewModel::retry,
        modifier,
        extra = { au.edu.jcu.shiruichen.starlitatlas.expedition.ExtendedProgressPanel() },
    )
}

/** Every instrument reads the existing Room summaries; decorative motifs never imply extra data. */
@Composable
fun StatsContent(
    state: StatsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    extra: @Composable () -> Unit = {},
) {
    var iss by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val format = remember {
        DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH)
            .withZone(ZoneId.systemDefault())
    }
    StudyPage(modifier) {
        AtlasHeader("Progress", "III", "Your practice, recorded on this device.", "orbit")
        extra()
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = !iss,
                onClick = {
                    iss = false
                    expanded = false
                },
                label = { Text("Quizzes") },
            )
            FilterChip(
                selected = iss,
                onClick = {
                    iss = true
                    expanded = false
                },
                label = { Text("ISS challenges") },
            )
        }
        when {
            state.loading -> {
                CircularProgressIndicator()
                Text("Reading your journal…")
            }
            state.error -> {
                Text("Progress could not be loaded.")
                AtlasButton(onRetry) { Text("Retry") }
            }
            iss -> {
                val summary = state.predictionSummary
                InstrumentMetric(
                    "ISS best score",
                    if (summary.attempts > 0) summary.bestScore?.toString() ?: "—" else "—",
                    if (summary.attempts > 0) "out of 100 practice points"
                    else "Complete an ISS challenge to begin.",
                    summary.bestScore.takeIf { summary.attempts > 0 },
                    "station",
                )
                AtlasPair(
                    first = { m -> SmallMetric("Challenges", "${summary.attempts}", "station", m) },
                    second = { m ->
                        SmallMetric(
                            "Mean error",
                            if (summary.attempts > 0)
                                summary.averageErrorKm?.let {
                                    String.format(Locale.ENGLISH, "%.0f km", it)
                                } ?: "—"
                            else "—",
                            "orbit",
                            m,
                        )
                    },
                )
                Text(
                    "Compared with the provider's forecast ground position, not later observations or overall mastery.",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (state.predictions.isNotEmpty())
                    AtlasPanel {
                        Text(
                            "Flight records",
                            style = MaterialTheme.typography.titleLarge,
                            color = AtlasGold,
                        )
                        state.predictions
                            .take(if (expanded) state.predictions.size else 3)
                            .forEach { row ->
                                RecordRow(
                                    format.format(Instant.ofEpochMilli(row.completedAt)),
                                    "${row.score} / 100 points",
                                    String.format(
                                        Locale.ENGLISH,
                                        "%.0f km forecast error",
                                        row.errorKm,
                                    ),
                                )
                            }
                        if (state.predictions.size > 3)
                            TextButton(onClick = { expanded = !expanded }) {
                                Text(if (expanded) "Show fewer" else "Show recent records")
                            }
                    }
            }
            else -> {
                val summary = state.summary
                InstrumentMetric(
                    "Practice accuracy",
                    summary.accuracy?.let { "$it%" } ?: "—",
                    if (summary.questions > 0)
                        "${summary.correct} / ${summary.questions} answers correct"
                    else "Complete a quiz round to begin.",
                    summary.accuracy,
                    "planet",
                )
                AtlasPair(
                    first = { m -> SmallMetric("Rounds", "${summary.attempts}", "orbit", m) },
                    second = { m ->
                        SmallMetric("Session time", duration(summary.seconds), "clock", m)
                    },
                )
                Text(
                    "Session time includes pauses; it is not measured active study time.",
                    style = MaterialTheme.typography.bodySmall,
                )
                AtlasPanel {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AtlasGlyph("station", Modifier.size(64.dp))
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                "ISS best score",
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasGoldMuted,
                            )
                            Text(
                                state.predictionSummary.bestScore?.let { "$it / 100" } ?: "—",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AtlasGold,
                            )
                            Text(
                                if (state.predictionSummary.attempts > 0)
                                    "${state.predictionSummary.attempts} completed challenges"
                                else "Your first flight record is waiting.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            iss = true
                            expanded = false
                        }
                    ) {
                        Text("View ISS records")
                    }
                }
                if (state.topics.isNotEmpty())
                    AtlasPanel {
                        Text(
                            "By topic",
                            style = MaterialTheme.typography.titleLarge,
                            color = AtlasGold,
                        )
                        state.topics.forEach { topic ->
                            Text(topic.topic.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${topic.correct} / ${topic.questions} correct",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Canvas(Modifier.fillMaxWidth().height(6.dp)) {
                                drawRect(AtlasLine.copy(alpha = .4f))
                                if (topic.questions > 0)
                                    drawRect(
                                        AtlasMint,
                                        size =
                                            Size(
                                                size.width *
                                                    (topic.correct.toFloat() / topic.questions)
                                                        .coerceIn(0f, 1f),
                                                size.height,
                                            ),
                                    )
                            }
                        }
                        Text(
                            "Practice accuracy describes these attempts, not overall mastery.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                if (state.recent.isNotEmpty())
                    AtlasPanel {
                        Text(
                            "Journal entries",
                            style = MaterialTheme.typography.titleLarge,
                            color = AtlasGold,
                        )
                        state.recent.take(if (expanded) state.recent.size else 3).forEach { row ->
                            RecordRow(
                                format.format(Instant.ofEpochMilli(row.completedAt)),
                                row.topic.label,
                                "${row.correctCount} / ${row.questionCount} · ${row.difficulty.name.lowercase()}",
                            )
                        }
                        if (state.recent.size > 3)
                            TextButton(onClick = { expanded = !expanded }) {
                                Text(if (expanded) "Show fewer" else "Show recent records")
                            }
                    }
            }
        }
    }
}

@Composable
private fun InstrumentMetric(
    label: String,
    value: String,
    note: String,
    gauge: Int?,
    motif: String,
) {
    AtlasPanel(Modifier.testTag("stats-loaded")) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = AtlasGoldMuted)
        val large = LocalDensity.current.fontScale > 1.3f
        if (large) {
            Text(value, style = MaterialTheme.typography.displayMedium, color = AtlasGold)
            AtlasGauge(gauge, Modifier.size(112.dp).align(Alignment.CenterHorizontally))
        } else
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    value,
                    style = MaterialTheme.typography.displayMedium,
                    color = AtlasGold,
                    modifier = Modifier.weight(1f),
                )
                Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
                    AtlasGauge(gauge, Modifier.fillMaxSize())
                    AtlasGlyph(motif, Modifier.size(35.dp), AtlasGoldMuted)
                }
            }
        Text(note, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SmallMetric(label: String, value: String, motif: String, modifier: Modifier) {
    AtlasPanel(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AtlasGoldMuted)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                color = AtlasGold,
                modifier = Modifier.weight(1f),
            )
            AtlasGlyph(motif, Modifier.size(34.dp), AtlasGoldMuted)
        }
    }
}

@Composable
private fun RecordRow(date: String, title: String, detail: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        AtlasGlyph("compass", Modifier.size(24.dp), AtlasGoldMuted)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(date, style = MaterialTheme.typography.labelSmall, color = AtlasGoldMuted)
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun duration(seconds: Long): String =
    if (seconds < 60) "${seconds}s" else "${seconds/60}m ${seconds%60}s"
