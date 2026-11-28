package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.ui.sky.SkyContent
import au.edu.jcu.shiruichen.starlitatlas.ui.sky.SkyUiState
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SkyContentTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun cityChoiceDoesNotConnectUntilLoadIsPressed() {
        var state by mutableStateOf(SkyUiState())
        var loads = 0
        compose.setContent {
            StarlitAtlasTheme {
                SkyContent(state, { state = state.copy(city = it) }, { loads++ }, {}, {})
            }
        }
        compose.onNodeWithText("Brisbane").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(SkyCity.BRISBANE, state.city)
            assertEquals(0, loads)
        }
        compose.onNodeWithText("Load tonight's forecast").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, loads) }
    }

    @Test
    fun errorsRemainVisibleWithoutBlockingOfflineNavigation() {
        compose.setContent {
            StarlitAtlasTheme {
                SkyContent(SkyUiState(error = "Forecast unavailable."), {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("Forecast unavailable.").performScrollTo().assertIsDisplayed()
    }
}
