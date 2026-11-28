package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import au.edu.jcu.shiruichen.starlitatlas.ui.stats.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Rule
import org.junit.Test

class StatsContentTest {
    @get:Rule val compose = createComposeRule()
    private val fixture =
        StatsUiState(
            loading = false,
            summary = ProgressSummary(2, 8, 6, 125),
            predictionSummary =
                PredictionSummary(attempts = 3, averageErrorKm = 123.0, bestScore = 84),
        )

    private fun show(state: StatsUiState, scale: Float = 1f) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
                StarlitAtlasTheme(reduceMotion = true) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        StatsContent(state, {})
                    }
                }
            }
        }
    }

    @Test
    fun emptyRecordsNeverInventZeroPercentOrAnIssScore() {
        show(StatsUiState(loading = false))
        compose
            .onNodeWithText("Complete a quiz round to begin.")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("0%").assertDoesNotExist()
        compose
            .onNodeWithText("Your first flight record is waiting.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun widgetsUseActualSummariesAndKeepIssSeparate() {
        show(fixture)
        compose.onNodeWithText("75%").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("2m 5s").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("View ISS records").performScrollTo().performClick()
        compose.onNodeWithText("84").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("123 km").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun largeFontsKeepMetricValuesAndActionsReachable() {
        show(fixture, 1.6f)
        compose.onNodeWithText("75%").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("2m 5s").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("View ISS records").performScrollTo().assertIsDisplayed()
    }
}
