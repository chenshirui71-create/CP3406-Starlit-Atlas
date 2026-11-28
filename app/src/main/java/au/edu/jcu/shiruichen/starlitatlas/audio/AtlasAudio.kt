package au.edu.jcu.shiruichen.starlitatlas.audio

import androidx.compose.runtime.staticCompositionLocalOf

enum class AudioCue {
    TAP,
    CORRECT,
    REFLECT,
    COMPLETE,
}

interface AtlasAudio {
    fun play(cue: AudioCue)

    val status: String
        get() = "Audio off"
}

val LocalAtlasAudio =
    staticCompositionLocalOf<AtlasAudio> {
        object : AtlasAudio {
            override fun play(cue: AudioCue) = Unit
        }
    }

/** Pure playback gates, shared by runtime and unit tests. */
object AudioRules {
    fun music(
        enabled: Boolean,
        resumed: Boolean,
        focus: Boolean,
        prepared: Boolean,
        volume: Float,
    ) = enabled && resumed && focus && prepared && volume > 0f

    fun effect(enabled: Boolean, resumed: Boolean, loaded: Boolean, volume: Float) =
        enabled && resumed && loaded && volume > 0f
}
