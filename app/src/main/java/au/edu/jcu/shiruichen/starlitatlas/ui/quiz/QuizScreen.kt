package au.edu.jcu.shiruichen.starlitatlas.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*

@Composable
fun QuizScreen(
    onBack: () -> Unit,
    onCompleted: (String) -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.completedId) { state.completedId?.let(onCompleted) }
    BackHandler(enabled = state.saving) { /* Keep the result transaction attached to this screen. */
    }
    QuizContent(state, viewModel::choose, viewModel::next, viewModel::load, onBack)
}

/** Stateless content also exercised by Compose interaction tests. */
@Composable
fun QuizContent(
    state: QuizUiState,
    onChoose: (Int) -> Unit,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val audio = au.edu.jcu.shiruichen.starlitatlas.audio.LocalAtlasAudio.current
    StudyPage {
        TextButton(onClick = onBack, enabled = !state.saving) { Text("Back to learning") }
        AtlasHeader(
            "Sky practice",
            "II-A",
            "Observe, choose, then explore the explanation.",
            "chart",
        )
        when {
            state.loading -> {
                CircularProgressIndicator()
                Text("Preparing your round…")
            }
            state.questions.isEmpty() -> {
                Text(state.error ?: "This round is unavailable.")
                AtlasButton(onClick = onRetry) { Text("Retry") }
            }
            else -> {
                val q = state.questions[state.index]
                val selected = state.answers[state.index]
                Text(
                    "Question ${state.index + 1} of ${state.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                )
                SkyArtwork(q.objectId, Modifier.fillMaxWidth().height(128.dp))
                ArtworkNote()
                Text(q.prompt, style = MaterialTheme.typography.headlineSmall)
                Column(
                    Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    q.options.forEachIndexed { index, label ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color =
                                if (selected == index) MaterialTheme.colorScheme.primaryContainer
                                else AtlasPanelInk,
                            border =
                                BorderStroke(1.dp, if (selected == index) AtlasGold else AtlasLine),
                        ) {
                            Row(
                                Modifier.fillMaxWidth()
                                    .selectable(
                                        selected = selected == index,
                                        enabled = selected == -1 && !state.saving,
                                        onClick = {
                                            audio.play(
                                                if (index == q.correctIndex)
                                                    au.edu.jcu.shiruichen.starlitatlas.audio
                                                        .AudioCue
                                                        .CORRECT
                                                else
                                                    au.edu.jcu.shiruichen.starlitatlas.audio
                                                        .AudioCue
                                                        .REFLECT
                                            )
                                            onChoose(index)
                                        },
                                        role = Role.RadioButton,
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(selected = selected == index, onClick = null)
                                Text(label, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (selected >= 0) {
                    ParchmentCard(
                        title = if (selected == q.correctIndex) "Correct" else "A chance to learn"
                    ) {
                        Text("Answer: ${q.options[q.correctIndex]}")
                        Text(q.explanation)
                        Text("Source: ${q.sourceUrl}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                AtlasButton(
                    onClick = onNext,
                    enabled = selected >= 0 && !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (state.saving) "Saving…"
                        else if (state.index == state.questions.lastIndex) "Finish"
                        else "Next question"
                    )
                }
                Text(
                    "Leaving early does not record an incomplete round.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
