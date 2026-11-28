package au.edu.jcu.shiruichen.starlitatlas.ui.quiz

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import au.edu.jcu.shiruichen.starlitatlas.ui.components.*

@Composable
fun ResultScreen(onDone: () -> Unit, viewModel: ResultViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StudyPage {
        AtlasHeader(
            "Round complete",
            "II-B",
            "Review this round's answers and explanations.",
            "orbit",
        )
        when {
            state.loading -> CircularProgressIndicator()
            state.error || state.result == null ->
                Text("This saved result is unavailable. Return to learning to try another round.")
            else -> {
                val result = requireNotNull(state.result)
                Text(
                    "${result.attempt.correctCount} / ${result.attempt.questionCount}",
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    "Saved on this device. Review the ideas below, then return when you are ready."
                )
                result.answers.forEachIndexed { index, answer ->
                    ParchmentCard(
                        title = "${index + 1}. ${if (answer.correct) "Correct" else "Review"}"
                    ) {
                        Text(answer.prompt)
                        Text("Your answer: ${answer.selected}")
                        Text("Correct answer: ${answer.correctAnswer}")
                        Text(answer.explanation)
                    }
                }
            }
        }
        AtlasButton(
            onClick = onDone,
            cue =
                if (state.result != null) au.edu.jcu.shiruichen.starlitatlas.audio.AudioCue.COMPLETE
                else au.edu.jcu.shiruichen.starlitatlas.audio.AudioCue.TAP,
        ) {
            Text("Back to learning")
        }
    }
}
