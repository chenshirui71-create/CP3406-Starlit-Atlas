package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.shiruichen.starlitatlas.ui.components.ParchmentCard
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.StarlitAtlasTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** First GUI test: confirms shared components render their title and content. */
@RunWith(AndroidJUnit4::class)
class ParchmentCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cardShowsTitleAndBody() {
        composeRule.setContent {
            StarlitAtlasTheme {
                ParchmentCard(title = "Orion") {
                    Text("Look for the three stars of the belt.")
                }
            }
        }

        composeRule.onNodeWithText("Orion").assertIsDisplayed()
        composeRule.onNodeWithText("Look for the three stars of the belt.").assertIsDisplayed()
    }
}
