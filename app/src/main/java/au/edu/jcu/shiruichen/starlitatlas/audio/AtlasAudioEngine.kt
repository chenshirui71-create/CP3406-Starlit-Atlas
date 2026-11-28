package au.edu.jcu.shiruichen.starlitatlas.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import au.edu.jcu.shiruichen.starlitatlas.R
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings

/** One owner per Activity composition. Only resumed UI plays; no service or network audio. */
class AtlasAudioEngine(context: Context) : AtlasAudio, AutoCloseable {
    private val app = context.applicationContext
    private val manager = requireNotNull(app.getSystemService(AudioManager::class.java))
    private val attributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    private var settings = UserSettings()
    private var resumed = false
    private var released = false
    private var focusHeld = false
    private var focusRequested = false
    private var blocked = false
    private var prepared = false
    private var player: MediaPlayer? = null
    override var status by mutableStateOf("Music off")
        private set

    val isMusicPlaying: Boolean
        get() = runCatching { player?.isPlaying == true }.getOrDefault(false)

    val loadedEffectCount: Int
        get() = loaded.size

    private val loaded = mutableSetOf<Int>()
    private val streams = ArrayDeque<Int>()
    private val pool =
        SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    private val sounds: Map<AudioCue, Int>
    private val focusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener(
                { change ->
                    if (!released) {
                        focusHeld = change == AudioManager.AUDIOFOCUS_GAIN
                        if (change == AudioManager.AUDIOFOCUS_LOSS) {
                            focusRequested = false
                            blocked = true
                        }
                        sync()
                    }
                },
                Handler(Looper.getMainLooper()),
            )
            .build()

    init {
        pool.setOnLoadCompleteListener { _, id, result ->
            if (!released && result == 0) loaded.add(id)
        }
        sounds =
            mapOf(
                    AudioCue.TAP to R.raw.atlas_tap,
                    AudioCue.CORRECT to R.raw.atlas_correct,
                    AudioCue.REFLECT to R.raw.atlas_reflect,
                    AudioCue.COMPLETE to R.raw.atlas_complete,
                )
                .mapValues { pool.load(app, it.value, 1) }
    }

    fun update(value: UserSettings) {
        if (released) return
        if (!settings.ambientMusic && value.ambientMusic) blocked = false
        if (!value.soundEffects || value.volume <= 0f) stopEffects()
        settings = value.copy(volume = value.volume.coerceIn(0f, 1f))
        sync()
    }

    fun setResumed(value: Boolean) {
        if (released) return
        resumed = value
        if (!value) stopEffects()
        sync()
    }

    private fun prepareMusic() {
        if (player != null || released) return
        val candidate = MediaPlayer()
        player = candidate
        try {
            candidate.setAudioAttributes(attributes)
            app.resources.openRawResourceFd(R.raw.atlas_ambient).use { fd ->
                candidate.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            candidate.isLooping = true
            candidate.setOnPreparedListener {
                if (!released && player === it) {
                    prepared = true
                    sync()
                }
            }
            candidate.setOnErrorListener { failed, _, _ ->
                if (player === failed) {
                    prepared = false
                    player = null
                    blocked = true
                    status = "Audio unavailable. Toggle music to retry."
                }
                runCatching { failed.release() }
                true
            }
            candidate.prepareAsync()
        } catch (_: Exception) {
            runCatching { candidate.release() }
            player = null
            prepared = false
            blocked = true
            status = "Audio unavailable. Toggle music to retry."
        }
    }

    private fun sync() {
        if (released) return
        if (!resumed || !settings.ambientMusic || settings.volume <= 0f) {
            if (prepared) runCatching { if (player?.isPlaying == true) player?.pause() }
            if (focusRequested || focusHeld) manager.abandonAudioFocusRequest(focusRequest)
            focusRequested = false
            focusHeld = false
            status =
                if (!resumed) "Audio paused outside the app"
                else if (settings.volume <= 0f) "Audio muted" else "Music off"
            return
        }
        if (!blocked && !focusRequested) {
            focusRequested = true
            focusHeld =
                manager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (!focusHeld) {
                blocked = true
                focusRequested = false
            }
        }
        if (!blocked) prepareMusic()
        val shouldPlay =
            AudioRules.music(settings.ambientMusic, resumed, focusHeld, prepared, settings.volume)
        if (prepared)
            runCatching {
                    player?.setVolume(settings.volume * .25f, settings.volume * .25f)
                    if (shouldPlay && player?.isPlaying == false) player?.start()
                    else if (!shouldPlay && player?.isPlaying == true) player?.pause()
                }
                .onFailure {
                    status = "Audio unavailable. Toggle music to retry."
                    blocked = true
                }
        status =
            when {
                blocked -> "Audio paused. Toggle music to resume."
                !focusHeld -> "Music paused for another app"
                !prepared -> "Preparing local ambience…"
                else -> "Space ambience playing"
            }
    }

    override fun play(cue: AudioCue) {
        if (released) return
        val id = sounds.getValue(cue)
        if (!AudioRules.effect(settings.soundEffects, resumed, id in loaded, settings.volume))
            return
        if (settings.ambientMusic && !focusHeld) return
        val stream = pool.play(id, settings.volume * .4f, settings.volume * .4f, 1, 0, 1f)
        if (stream != 0) {
            streams.addLast(stream)
            if (streams.size > 6) streams.removeFirst()
        }
    }

    private fun stopEffects() {
        streams.forEach(pool::stop)
        streams.clear()
    }

    override fun close() {
        if (released) return
        resumed = false
        stopEffects()
        if (focusRequested || focusHeld) manager.abandonAudioFocusRequest(focusRequest)
        released = true
        prepared = false
        runCatching { player?.release() }
        player = null
        pool.release()
        loaded.clear()
    }
}
