package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.prediction.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PredictionContentTest {
    @get:Rule val compose = createComposeRule()
    private val round =
        PredictionRound(
            "one",
            IssPosition(0.0, 0.0, 408.0, 1000),
            IssPosition(10.0, 20.0, 408.0, 1600),
            IssPosition(20.0, 40.0, 408.0, 2200),
        )

    @Test
    fun manualCoordinateEntryEnablesSubmissionWithoutTouchingTheGrid() {
        var state by mutableStateOf(PredictionUiState(round = round))
        var submissions = 0
        compose.setContent {
            StarlitAtlasTheme {
                PredictionContent(
                    state,
                    {},
                    { lat, lon -> state = state.copy(guess = GeoGuess(lat, lon)) },
                    { submissions++ },
                    {},
                )
            }
        }
        compose.onNodeWithText("Check and save").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Enter coordinates instead").performScrollTo().performClick()
        compose.onNodeWithText("Latitude (−90 to 90)").performScrollTo().performTextInput("20")
        compose.onNodeWithText("Longitude (−180 to 180)").performScrollTo().performTextInput("40")
        compose.onNodeWithText("Use coordinates").performScrollTo().performClick()
        compose.onNodeWithText("Check and save").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, submissions) }
    }
}
