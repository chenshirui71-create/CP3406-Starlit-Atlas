package au.edu.jcu.shiruichen.starlitatlas.data.repository

import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/** Source of truth for user preferences. UI code depends on this interface, not on DataStore. */
interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setCalmMode(enabled: Boolean)

    suspend fun setSoundEffects(enabled: Boolean)

    suspend fun setAmbientMusic(enabled: Boolean)

    suspend fun setVolume(volume: Float)

    suspend fun setDifficulty(difficulty: Difficulty)
}
