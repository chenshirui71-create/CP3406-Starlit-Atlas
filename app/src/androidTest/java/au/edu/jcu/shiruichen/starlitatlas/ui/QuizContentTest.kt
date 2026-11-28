package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.quiz.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuizContentTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun answerUnlocksFinishAndShowsAnExplanation() {
        val q =
            QuizQuestion(
                "q",
                "mercury",
                LearningTopic.PLANETS,
                Difficulty.EASY,
                "Nearest planet to the Sun?",
                listOf("Mercury", "Venus", "Earth", "Mars"),
                0,
                "Mercury has the innermost orbit.",
                "https://science.nasa.gov/mercury/facts/",
            )
        val state =
            mutableStateOf(
                QuizUiState(loading = false, questions = listOf(q), answers = listOf(-1))
            )
        var submitted = 0
        compose.setContent {
            StarlitAtlasTheme {
                QuizContent(
                    state.value,
                    { index -> state.value = state.value.copy(answers = listOf(index)) },
                    { submitted++ },
                    {},
                    {},
                )
            }
        }
        compose.onNodeWithText("Finish").assertIsNotEnabled()
        compose.onNodeWithText("Mercury").performClick()
        compose
            .onNodeWithText("Mercury has the innermost orbit.")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Finish").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, submitted) }
    }
}
