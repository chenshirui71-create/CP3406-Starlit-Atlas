package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import au.edu.jcu.shiruichen.starlitatlas.ui.theme.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Bare text above the starfield must remain readable without a wrapping Surface. */
class ThemeDefaultsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun unframedBodyTextInheritsIvory() {
        compose.setContent { StarlitAtlasTheme { Text("Saved on this device") } }
        compose.onNodeWithText("Saved on this device").performSemanticsAction(
            SemanticsActions.GetTextLayoutResult
        ) { get ->
            val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            get(results)
            assertEquals(AtlasIvory, results.single().layoutInput.style.color)
        }
    }
}
