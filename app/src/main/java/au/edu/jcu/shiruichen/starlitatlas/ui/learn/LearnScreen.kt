package au.edu.jcu.shiruichen.starlitatlas.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.AtlasGold

@Composable
fun LearnScreen(
    onStart: (LearningTopic, Difficulty) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LearnViewModel = hiltViewModel(),
    onIss: () -> Unit = {},
    onRecognition: () -> Unit = {},
    onInference: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showGuide by rememberSaveable { mutableStateOf(false) }
    var guideTopic by rememberSaveable { mutableStateOf(LearningTopic.CONSTELLATIONS.name) }
    var practiceTopic by rememberSaveable { mutableStateOf(LearningTopic.CONSTELLATIONS.name) }
    var openEntry by rememberSaveable { mutableStateOf<String?>(null) }
    val audio = LocalAtlasAudio.current
    StudyPage(modifier) {
        AtlasHeader("Discover", "II", "Look closer. Make a guess. Find out why.", "chart")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = !showGuide,
                onClick = { showGuide = false },
                label = { Text("Practice") },
            )
            FilterChip(
                selected = showGuide,
                onClick = { showGuide = true },
                label = { Text("Field guide") },
            )
        }
        when {
            state.loading -> {
                CircularProgressIndicator()
                Text("Preparing your offline field guide…")
            }
            state.error -> {
                Text("The field guide could not be loaded.")
                AtlasButton(onClick = viewModel::retry) { Text("Retry") }
            }
            showGuide -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LearningTopic.entries.forEach { topic ->
                        FilterChip(
                            selected = guideTopic == topic.name,
                            onClick = { guideTopic = topic.name },
                            label = { Text(topic.label) },
                        )
                    }
                }
                Text(
                    "Tap an illustrated entry to explore it.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                state.objects
                    .filter { it.topic.name == guideTopic }
                    .forEach { entry ->
                        val expanded = openEntry == entry.id
                        Surface(
                            onClick = {
                                audio.play(AudioCue.TAP)
                                openEntry = if (expanded) null else entry.id
                            },
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                SkyArtwork(entry.id, Modifier.width(88.dp).height(72.dp))
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        entry.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = AtlasGold,
                                    )
                                    Text(
                                        if (expanded) "Close entry −" else "Explore entry +",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                            }
                        }
                        if (expanded) {
                            SkyArtwork(entry.id, Modifier.fillMaxWidth().height(180.dp))
                            ArtworkNote()
                            ParchmentCard(title = entry.name) {
                                Text(entry.summary)
                                Text(
                                    "Source: ${entry.sourceUrl}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
            }
            else -> {
                Text(
                    "4 QUESTIONS / ${state.difficulty.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LearningTopic.entries.forEach { topic ->
                        FilterChip(
                            selected = practiceTopic == topic.name,
                            onClick = { practiceTopic = topic.name },
                            label = { Text(topic.label) },
                        )
                    }
                }
                if (practiceTopic == LearningTopic.CONSTELLATIONS.name)
                    MissionCard(
                        "PATTERNS & PERSPECTIVE",
                        "Constellations",
                        "Discover how a sky pattern differs from a group of nearby stars.",
                        "patterns",
                        "Start constellations",
                        { onStart(LearningTopic.CONSTELLATIONS, state.difficulty) },
                    )
                else
                    MissionCard(
                        "WORLDS TO COMPARE",
                        "Planets",
                        "Which is hottest? What makes a ring? Look beyond first impressions.",
                        "planets",
                        "Start planets",
                        { onStart(LearningTopic.PLANETS, state.difficulty) },
                    )
                OutlinedButton(onClick = onIss, modifier = Modifier.fillMaxWidth()) {
                    Text("Explore the online ISS Lab")
                }
                Text(
                    "Completed rounds enter Progress. Change difficulty in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (!state.loading && !state.error)
            AtlasPanel {
                Text(
                    "Your next field mission",
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasGold,
                )
                AtlasButton(onRecognition, Modifier.fillMaxWidth()) {
                    Text("Try visual star recognition")
                }
                OutlinedButton(onClick = onInference, modifier = Modifier.fillMaxWidth()) {
                    Text("Explore the trajectory privacy experiment")
                }
            }
    }
}
