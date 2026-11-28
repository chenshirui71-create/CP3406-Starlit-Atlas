package au.edu.jcu.shiruichen.starlitatlas.audio

import org.junit.Assert.*
import org.junit.Test

class AudioRulesTest {
    @Test
    fun musicNeedsAnExplicitOptIn() {
        assertFalse(AudioRules.music(false, true, true, true, .6f))
    }

    @Test
    fun musicStopsOutsideTheResumedActivity() {
        assertFalse(AudioRules.music(true, false, true, true, .6f))
    }

    @Test
    fun deniedFocusNeverStartsMusic() {
        assertFalse(AudioRules.music(true, true, false, true, .6f))
    }

    @Test
    fun unpreparedMusicCannotStart() {
        assertFalse(AudioRules.music(true, true, true, false, .6f))
    }

    @Test
    fun zeroVolumeMutesMusicAndEffects() {
        assertFalse(AudioRules.music(true, true, true, true, 0f))
        assertFalse(AudioRules.effect(true, true, true, 0f))
    }

    @Test
    fun enabledPreparedForegroundMusicCanPlay() {
        assertTrue(AudioRules.music(true, true, true, true, .6f))
    }

    @Test
    fun effectsRespectMuteAndLifecycle() {
        assertFalse(AudioRules.effect(false, true, true, .6f))
        assertFalse(AudioRules.effect(true, false, true, .6f))
    }

    @Test
    fun effectsWaitForDecodedSamples() {
        assertFalse(AudioRules.effect(true, true, false, .6f))
        assertTrue(AudioRules.effect(true, true, true, .6f))
    }
}
