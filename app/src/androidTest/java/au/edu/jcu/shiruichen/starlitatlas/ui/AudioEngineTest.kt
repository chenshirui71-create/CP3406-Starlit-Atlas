package au.edu.jcu.shiruichen.starlitatlas.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import au.edu.jcu.shiruichen.starlitatlas.audio.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AudioEngineTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun realBundledAudioPreparesPlaysPausesAndReleases() {
        compose.setContent { Text("Audio lifecycle check") }
        lateinit var engine: AtlasAudioEngine
        compose.runOnIdle {
            engine = AtlasAudioEngine(InstrumentationRegistry.getInstrumentation().targetContext)
            engine.setResumed(true)
            engine.update(UserSettings(ambientMusic = true, volume = .5f))
        }
        try {
            compose.waitUntil(15000) { engine.loadedEffectCount == 4 && engine.isMusicPlaying }
            compose.runOnIdle {
                engine.play(AudioCue.CORRECT)
                engine.setResumed(false)
                assertFalse(engine.isMusicPlaying)
                engine.setResumed(true)
            }
            compose.waitUntil(5000) { engine.isMusicPlaying }
            compose.runOnIdle {
                engine.update(UserSettings(ambientMusic = false))
                assertFalse(engine.isMusicPlaying)
                engine.update(UserSettings(ambientMusic = true, volume = 0f))
                assertFalse(engine.isMusicPlaying)
            }
        } finally {
            compose.runOnIdle {
                engine.close()
                assertFalse(engine.isMusicPlaying)
            }
        }
    }
}
