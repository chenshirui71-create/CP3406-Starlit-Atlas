package au.edu.jcu.shiruichen.starlitatlas.ui

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import au.edu.jcu.shiruichen.starlitatlas.MainActivity
import java.io.ByteArrayOutputStream
import org.junit.Rule
import org.junit.Test

/** Real Activity, repositories and navigation. Captures only this isolated CI/test installation. */
class VisualSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun allObservatoryPagesRemainReachableWithRealStoredPractice() {
        compose.onNodeWithText("Starlit Atlas").assertIsDisplayed()
        capture("HOME")
        compose.onNodeWithText("Begin a four-question mission").performScrollTo().performClick()
        compose.waitUntil(15000) {
            compose.onAllNodesWithText("Start constellations").fetchSemanticsNodes().isNotEmpty()
        }
        capture("LEARN")
        compose.onNodeWithText("Field guide").performScrollTo().performClick()
        compose.onNodeWithText("Sky regions").performScrollTo().performClick()
        compose
            .onNodeWithText(
                "Astronomers divide the sky into 88 official constellation regions. The borders describe directions, not boxes around nearby stars."
            )
            .performScrollTo()
            .assertIsDisplayed()
        capture("GUIDE")
        compose.onNodeWithText("Practice").performScrollTo().performClick()
        compose.onNodeWithText("Start constellations").performScrollTo().performClick()
        compose.waitUntil(15000) {
            compose
                .onAllNodes(
                    SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        capture("QUIZ")
        repeat(4) { index ->
            compose
                .onAllNodes(
                    SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
                )
                .onFirst()
                .performScrollTo()
                .performClick()
            compose
                .onNodeWithText(if (index < 3) "Next question" else "Finish")
                .performScrollTo()
                .performClick()
        }
        compose.waitUntil(15000) {
            compose
                .onAllNodesWithText(
                    "Saved on this device. Review the ideas below, then return when you are ready."
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        capture("RESULT")
        compose.onNodeWithText("Back to learning").performScrollTo().performClick()
        compose.onNodeWithTag("nav-progress").performClick()
        compose.waitUntil(15000) {
            compose.onAllNodesWithTag("stats-loaded").fetchSemanticsNodes().isNotEmpty()
        }
        capture("PROGRESS")
        compose.onNodeWithTag("nav-settings").performClick()
        capture("SETTINGS")
        compose.onNodeWithText("Privacy & data").performScrollTo().performClick()
        compose.onNodeWithText("What is sent online?").performScrollTo().assertIsDisplayed()
        capture("PRIVACY")
        compose.onNodeWithTag("nav-home").performClick()
        compose.onNodeWithText("Plan tonight").performScrollTo().performClick()
        compose.onNodeWithText("Load tonight's forecast").performScrollTo().assertIsDisplayed()
        capture("SKY")
        compose.onNodeWithTag("nav-learn").performClick()
        compose.onNodeWithText("Explore the online ISS Lab").performScrollTo().performClick()
        compose.onNodeWithText("Try the prediction challenge").performScrollTo().assertIsDisplayed()
        capture("ISS")
        compose.onNodeWithText("Try the prediction challenge").performScrollTo().performClick()
        compose.onNodeWithText("Start online challenge").performScrollTo().assertIsDisplayed()
        capture("PREDICTION")
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        try {
            compose.waitUntil(15000) {
                runCatching {
                        compose.onRoot().fetchSemanticsNode().size.let { it.width > it.height }
                    }
                    .getOrDefault(false)
            }
            compose.onNodeWithText("Where next?").performScrollTo().assertIsDisplayed()
            listOf("home", "learn", "progress", "settings").forEach {
                compose.onNodeWithTag("nav-$it").assertIsDisplayed()
            }
            capture("LANDSCAPE")
        } finally {
            compose.activityRule.scenario.onActivity {
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    private fun capture(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val bytes = ByteArrayOutputStream()
        @Suppress("DEPRECATION") bitmap.compress(Bitmap.CompressFormat.WEBP, 72, bytes)
        val pieces = Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP).chunked(2800)
        Log.i("AtlasVisual", "ATLAS_IMAGE_START $name ${pieces.size}")
        pieces.forEachIndexed { i, piece ->
            Log.i("AtlasVisual", "ATLAS_IMAGE_CHUNK $name $i $piece")
        }
        Log.i("AtlasVisual", "ATLAS_IMAGE_END $name")
    }
}
