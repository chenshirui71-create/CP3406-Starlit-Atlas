package au.edu.jcu.shiruichen.starlitatlas.ui.learn

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*

@Composable
fun LearnScreen(onStart: (LearningTopic, Difficulty) -> Unit, modifier: Modifier = Modifier, viewModel: LearnViewModel = hiltViewModel(), onIss: () -> Unit = {}) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showGuide by rememberSaveable { mutableStateOf(false) }
    var guideTopic by rememberSaveable { mutableStateOf(LearningTopic.CONSTELLATIONS.name) }
    StudyPage(modifier) {
        Text("Learn", style = MaterialTheme.typography.headlineLarge)
        Text("Short practice, clear explanations. No account or location needed.")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(selected = !showGuide, onClick = { showGuide = false }, label = { Text("Practice") })
            FilterChip(selected = showGuide, onClick = { showGuide = true }, label = { Text("Field guide") })
        }
        when {
            state.loading -> { CircularProgressIndicator(); Text("Preparing your offline field guide…") }
            state.error -> { Text("The field guide could not be loaded."); Button(onClick = viewModel::retry) { Text("Retry") } }
            showGuide -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LearningTopic.entries.forEach { topic -> FilterChip(selected = guideTopic == topic.name,
                        onClick = { guideTopic = topic.name }, label = { Text(topic.label) }) }
                }
                state.objects.filter { it.topic.name == guideTopic }.forEach { entry ->
                    ParchmentCard(title = entry.name) { Text(entry.summary); Text("Source: ${entry.sourceUrl}", style = MaterialTheme.typography.bodySmall) }
                }
            }
            else -> {
                Text("Difficulty: ${state.difficulty.name.lowercase()}. Change it in Settings.")
                LearningTopic.entries.forEach { topic ->
                    ParchmentCard(title = topic.label) {
                        Text(if (topic == LearningTopic.CONSTELLATIONS) "Explore star patterns, sky regions and how our viewpoint shapes what we see." else "Compare the planets and reason about their place in our solar system.")
                        Text("4 questions with explanations. Only completed rounds enter Progress.")
                        Button(onClick = { onStart(topic, state.difficulty) }) { Text("Start ${topic.label.lowercase()}") }
                    }
                }
                ParchmentCard(title = "ISS Lab") {
                    Text("Use a real space-station snapshot to explore latitude and longitude. Optional online activity.")
                    Button(onClick = onIss) { Text("Open ISS Lab") }
                }
            }
        }
    }
}
