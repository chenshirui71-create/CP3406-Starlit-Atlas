package au.edu.jcu.shiruichen.starlitatlas.ui.stats

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(modifier: Modifier = Modifier, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StudyPage(modifier) {
        Text("Progress", style = MaterialTheme.typography.headlineLarge)
        when {
            state.loading -> CircularProgressIndicator()
            state.error -> { Text("Progress could not be loaded."); Button(onClick = viewModel::retry) { Text("Retry") } }
            state.summary.attempts == 0 -> ParchmentCard(title = "Your journey begins here") {
                Text("Complete a practice round in Learn. Your scores will stay on this device.")
            }
            else -> {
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
