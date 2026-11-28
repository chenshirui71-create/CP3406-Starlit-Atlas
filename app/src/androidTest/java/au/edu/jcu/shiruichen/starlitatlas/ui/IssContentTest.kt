package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.ui.iss.IssContent
import au.edu.jcu.shiruichen.starlitatlas.ui.iss.IssUiState
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Rule
import org.junit.Test

class IssContentTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun readingCoordinatesShowsFeedbackAndLocksChoice() {
        var state by mutableStateOf(IssUiState(position = IssPosition(-24.5, 17.6, 408.0, 100)))
        compose.setContent {
            StarlitAtlasTheme { IssContent(state, {}, { state = state.copy(choice = it) }, {}) }
        }
        compose.onNodeWithText("South of the equator").performScrollTo().performClick()
        compose
            .onNodeWithText("Correct! South of the equator.")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("North of the equator").assertIsNotEnabled()
    }

    @Test
    fun connectionFailureLeavesRetryAvailable() {
        compose.setContent {
            StarlitAtlasTheme {
                IssContent(
                    IssUiState(error = "Could not connect. Check your connection and retry."),
                    {},
                    {},
                    {},
                )
            }
        }
        compose
            .onNodeWithText("Could not connect. Check your connection and retry.")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Get ISS position").assertIsEnabled()
    }
}
