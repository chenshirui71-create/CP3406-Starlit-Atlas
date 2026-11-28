package au.edu.jcu.shiruichen.starlitatlas.ui

import android.Manifest
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.MainActivity
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import org.junit.Rule
import org.junit.Test

/**
 * Real new-feature journey. Network loads and the destructive reset are deliberately not triggered.
 */
class ExpeditionJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun visualPracticeAndAllNewDestinationsAreReachable() {
        compose.onNodeWithText("Begin a four-question mission").performScrollTo().performClick()
        awaitText("Start constellations")
        compose.onNodeWithText("Try visual star recognition").performScrollTo().performClick()
        awaitText("Read the stars")
        compose.onNodeWithText("Read the stars").performScrollTo().assertIsDisplayed()
        capture("PATTERN")
        repeat(4) { i ->
            awaitText("Orion")
            compose.onNodeWithText("Orion", substring = false).performScrollTo().performClick()
            compose
                .onNodeWithText(if (i < 3) "Next pattern" else "Save pattern round")
                .performScrollTo()
                .performClick()
        }
        compose.waitUntil(15000) {
            compose.onAllNodesWithText("Pattern round complete").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Pattern round complete").performScrollTo().assertIsDisplayed()
        capture("PATTERNRESULT")
        compose.onNodeWithText("Back to learning").performScrollTo().performClick()
        compose
            .onNodeWithText("Explore the trajectory privacy experiment")
            .performScrollTo()
            .performClick()
        awaitText("Reveal one more observation")
        repeat(3) {
            compose.onNodeWithText("Reveal one more observation").performScrollTo().performClick()
        }
        compose.onNodeWithText("1 / 10 candidate routes").performScrollTo().assertIsDisplayed()
        capture("INFERENCE")
        compose.onNodeWithText("Back", substring = false).performScrollTo().performClick()
        awaitText("Explore the online ISS Lab")
        compose.onNodeWithText("Explore the online ISS Lab").performScrollTo().performClick()
        awaitText("Explore the live map & 90-minute track")
        compose
            .onNodeWithText("Explore the live map & 90-minute track")
            .performScrollTo()
            .performClick()
        awaitText("Load 90-minute track")
        compose.onNodeWithText("Load 90-minute track").performScrollTo().assertIsDisplayed()
        capture("ORBIT")
        compose.onNodeWithTag("nav-home").performClick()
        awaitText("Plan tonight")
        compose.onNodeWithText("Plan tonight").performScrollTo().performClick()
        awaitText("Search cities or use approximate area")
        compose
            .onNodeWithText("Search cities or use approximate area")
            .performScrollTo()
            .performClick()
        awaitText("City name")
        compose.onNodeWithText("City name").performScrollTo().assertIsDisplayed()
        capture("AREA")
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation
            .executeShellCommand(
                "pm revoke ${instrumentation.targetContext.packageName} ${Manifest.permission.ACCESS_COARSE_LOCATION}"
            )
            .use { FileInputStream(it.fileDescriptor).readBytes() }
        compose.onNodeWithText("Use approximate location").performScrollTo().performClick()
        compose.waitUntil(10000) {
            val root = instrumentation.uiAutomation.rootInActiveWindow
            val deny =
                root
                    ?.findAccessibilityNodeInfosByViewId(
                        "com.android.permissioncontroller:id/permission_deny_button"
                    )
                    ?.firstOrNull()
            deny?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        }
        awaitText(
            "Location declined. City search and all offline learning remain available. You can change permission in Android app settings."
        )
        compose
            .onNodeWithText(
                "Location declined. City search and all offline learning remain available. You can change permission in Android app settings."
            )
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("City name").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Back to tonight's sky").performScrollTo().performClick()
        awaitText("Load tonight's forecast")
        compose.onNodeWithText("Back", substring = false).performScrollTo().performClick()
        awaitText("Explore daily astronomy picture")
        compose.onNodeWithText("Explore daily astronomy picture").performScrollTo().performClick()
        awaitText("Load latest APOD")
        compose.onNodeWithText("Load latest APOD").performScrollTo().assertIsDisplayed()
        capture("APOD")
        compose.onNodeWithTag("nav-progress").performClick()
        awaitText("View badges and star patterns")
        compose.onNodeWithText("View badges and star patterns").performScrollTo().performClick()
        compose.onNodeWithText("Star-pattern practice").performScrollTo().assertIsDisplayed()
        capture("BADGES")
        compose.onNodeWithTag("nav-settings").performClick()
        awaitText("Privacy & data")
        compose.onNodeWithText("Privacy & data").performScrollTo().performClick()
        awaitText("Reset all local app data")
        compose.onNodeWithText("Reset all local app data").performScrollTo().performClick()
        compose.onNodeWithText("Reset everything on this device?").assertIsDisplayed()
        compose.onNodeWithText("Cancel", substring = false).performClick()
        compose.onNodeWithText("Reset everything on this device?").assertDoesNotExist()
    }

    private fun awaitText(text: String) {
        compose.waitUntil(15000) {
            compose.onAllNodesWithText(text, substring = false).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun capture(name: String) {
        val bytes = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        compose
            .onRoot()
            .captureToImage()
            .asAndroidBitmap()
            .compress(Bitmap.CompressFormat.WEBP, 72, bytes)
        val pieces = Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP).chunked(2800)
        Log.i("AtlasVisual", "ATLAS_IMAGE_START $name ${pieces.size}")
        pieces.forEachIndexed { i, p -> Log.i("AtlasVisual", "ATLAS_IMAGE_CHUNK $name $i $p") }
        Log.i("AtlasVisual", "ATLAS_IMAGE_END $name")
    }
}
