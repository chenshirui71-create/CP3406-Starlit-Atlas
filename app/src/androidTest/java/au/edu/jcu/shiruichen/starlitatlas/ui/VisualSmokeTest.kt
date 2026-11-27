package au.edu.jcu.shiruichen.starlitatlas.ui

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import au.edu.jcu.shiruichen.starlitatlas.MainActivity
import java.io.ByteArrayOutputStream
import org.junit.Rule
import org.junit.Test

/** Real Activity, repositories and navigation. Captures only this isolated CI/test installation. */
class VisualSmokeTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @Test fun illustratedHomeLearningAndPrivacyRemainReachable() {
        compose.onNodeWithText("Starlit Atlas").assertIsDisplayed()
        capture("HOME")
        compose.onNodeWithText("Begin a four-question mission").performScrollTo().performClick()
        compose.onNodeWithText("Discover").assertIsDisplayed()
        capture("LEARN")
        compose.onNodeWithText("Field guide").performClick()
        compose.onNodeWithText("Sky regions").performScrollTo().performClick()
        compose.onNodeWithText("Astronomers divide the sky into 88 official constellation regions. The borders describe directions, not boxes around nearby stars.")
            .performScrollTo().assertIsDisplayed()
        capture("GUIDE")
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Privacy & data").performScrollTo().performClick()
        compose.onNodeWithText("What is sent online?").performScrollTo().assertIsDisplayed()
    }
    private fun capture(name: String) {
        val bitmap=compose.onRoot().captureToImage().asAndroidBitmap()
        val bytes=ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        bitmap.compress(Bitmap.CompressFormat.WEBP,72,bytes)
        val pieces=Base64.encodeToString(bytes.toByteArray(),Base64.NO_WRAP).chunked(2800)
        Log.i("AtlasVisual","ATLAS_IMAGE_START $name ${pieces.size}")
        pieces.forEachIndexed { i,piece->Log.i("AtlasVisual","ATLAS_IMAGE_CHUNK $name $i $piece") }
        Log.i("AtlasVisual","ATLAS_IMAGE_END $name")
    }
}
