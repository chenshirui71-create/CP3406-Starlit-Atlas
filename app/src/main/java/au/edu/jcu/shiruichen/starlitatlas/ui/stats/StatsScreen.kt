package au.edu.jcu.shiruichen.starlitatlas.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StatsScreen(modifier: Modifier = Modifier, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showPredictions by rememberSaveable { mutableStateOf(false) }
    StudyPage(modifier) {
        Text("Progress", style = MaterialTheme.typography.headlineLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(selected = !showPredictions, onClick = { showPredictions = false }, label = { Text("Quizzes") })
            FilterChip(selected = showPredictions, onClick = { showPredictions = true }, label = { Text("ISS challenges") })
        }
        when {
            state.loading -> CircularProgressIndicator()
            state.error -> { Text("Progress could not be loaded."); AtlasButton(onClick = viewModel::retry) { Text("Retry") } }
            showPredictions -> {
                if (state.predictionSummary.attempts == 0) {
                    ParchmentCard(title = "Your next challenge") {
                        Text("Open ISS Lab and try the prediction challenge. Completed results will appear here.")
                    }
                } else {
                    ParchmentCard(title = "ISS prediction practice") {
                        Text("${state.predictionSummary.attempts} completed challenges")
                        Text("Best practice score: ${state.predictionSummary.bestScore} / 100")
                        Text(String.format(Locale.ENGLISH, "Average forecast error: %.0f km", state.predictionSummary.averageErrorKm))
                        Text("Compared with the provider's forecast, not later observations or overall mastery.", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Recent challenges", style = MaterialTheme.typography.titleLarge)
                    val formatter = remember { DateTimeFormatter.ofPattern("dd MMM, HH:mm").withZone(ZoneId.systemDefault()) }
                    state.predictions.forEach { attempt ->
                        Text(String.format(Locale.ENGLISH, "%s · %d points · %.0f km", formatter.format(Instant.ofEpochMilli(attempt.completedAt)), attempt.score, attempt.errorKm))
                    }
                }
            }
            state.summary.attempts == 0 -> ParchmentCard(title = "Quiz practice starts here") {
                Text("Complete a practice round in Learn. Your scores will stay on this device.")
            }
            else -> {
                Box(Modifier.fillMaxWidth().height(150.dp),contentAlignment=Alignment.Center) {
                    val accent=MaterialTheme.colorScheme.secondary
                    val ring=MaterialTheme.colorScheme.outlineVariant
                    val accuracy=state.summary.accuracy ?: 0
                    Canvas(Modifier.size(136.dp)) {
                        drawCircle(ring,style=Stroke(8.dp.toPx()))
                        drawArc(accent,-90f,accuracy*3.6f,false,style=Stroke(8.dp.toPx()))
                    }
                    Column(horizontalAlignment=Alignment.CenterHorizontally) {
                        Text("$accuracy%",style=MaterialTheme.typography.headlineLarge)
                        Text("Practice accuracy",style=MaterialTheme.typography.labelSmall)
                    }
                }
                ParchmentCard(title = "Completed practice") {
                    Text("${state.summary.attempts} rounds · ${state.summary.questions} questions")
                    Text("Accuracy: ${state.summary.accuracy ?: 0}%")
                    Text("Session time: ${state.summary.seconds / 60} min ${state.summary.seconds % 60} sec")
                    Text("Session time includes pauses, not measured active study time.", style = MaterialTheme.typography.bodySmall)
                }
                Text("By topic", style = MaterialTheme.typography.titleLarge)
                state.topics.forEach { topic -> ParchmentCard(title = topic.topic.label) {
                    Text("${topic.correct} / ${topic.questions} correct (${topic.accuracy}%)")
                    Text("Practice accuracy describes these attempts, not overall mastery.", style = MaterialTheme.typography.bodySmall)
                } }
                Text("Recent rounds", style = MaterialTheme.typography.titleLarge)
                val formatter = remember { DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm").withZone(ZoneId.systemDefault()) }
                state.recent.forEach { attempt -> ParchmentCard(title = attempt.topic.label) {
                    Text("${attempt.correctCount} / ${attempt.questionCount} · ${attempt.difficulty.name.lowercase()}")
                    Text(formatter.format(Instant.ofEpochMilli(attempt.completedAt)))
                } }
            }
        }
    }
}
