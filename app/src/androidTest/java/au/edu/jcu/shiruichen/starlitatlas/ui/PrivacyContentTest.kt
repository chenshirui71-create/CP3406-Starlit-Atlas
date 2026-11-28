package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import au.edu.jcu.shiruichen.starlitatlas.ui.privacy.*
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PrivacyContentTest {
    @get:Rule val compose = createComposeRule()
    private var deletions = 0
    private var clears = 0

    private fun show() =
        compose.setContent {
            StarlitAtlasTheme {
                PrivacyContent(
                    PrivacyUiState(loading = false, countsAvailable = true),
                    {},
                    { deletions++ },
                    { clears++ },
                    {},
                    {},
                )
            }
        }

    @Test
    fun cancellationDoesNotDeleteRecords() {
        show()
        compose.onNodeWithText("Delete learning history").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {
            assertEquals(0, deletions)
            assertEquals(0, clears)
        }
    }

    @Test
    fun explicitConfirmationDeletesOnce() {
        show()
        compose.runOnIdle { assertEquals(0, deletions) }
        compose.onNodeWithText("Delete learning history").performScrollTo().performClick()
        compose.onNodeWithText("Delete history").performClick()
        compose.runOnIdle {
            assertEquals(1, deletions)
            assertEquals(0, clears)
        }
    }

    @Test
    fun weatherClearingDoesNotRequestHistoryDeletion() {
        show()
        compose.onNodeWithText("Clear weather cache").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(0, deletions)
            assertEquals(1, clears)
        }
    }
}
