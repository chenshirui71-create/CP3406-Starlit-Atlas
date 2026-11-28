package au.edu.jcu.shiruichen.starlitatlas.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** [SettingsRepository] backed by Preferences DataStore. */
@Singleton
class DataStoreSettingsRepository
@Inject
constructor(private val dataStore: DataStore<Preferences>) : SettingsRepository {

    private object Keys {
        val CALM_MODE = booleanPreferencesKey("calm_mode")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val AMBIENT_MUSIC = booleanPreferencesKey("ambient_music")
        val VOLUME = floatPreferencesKey("volume")
        val DIFFICULTY = stringPreferencesKey("difficulty")
    }

    override val settings: Flow<UserSettings> =
        dataStore.data
            .catch { error ->
                // A corrupted read should fall back to defaults rather than crash the app.
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { prefs ->
                val defaults = UserSettings()
                UserSettings(
                    calmMode = prefs[Keys.CALM_MODE] ?: defaults.calmMode,
                    soundEffects = prefs[Keys.SOUND_EFFECTS] ?: defaults.soundEffects,
                    ambientMusic = prefs[Keys.AMBIENT_MUSIC] ?: defaults.ambientMusic,
                    volume = prefs[Keys.VOLUME] ?: defaults.volume,
                    difficulty =
                        prefs[Keys.DIFFICULTY]?.let { name ->
                            runCatching { Difficulty.valueOf(name) }.getOrNull()
                        } ?: defaults.difficulty,
                )
            }

    override suspend fun setCalmMode(enabled: Boolean) {
        dataStore.edit { it[Keys.CALM_MODE] = enabled }
    }

    override suspend fun setSoundEffects(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    override suspend fun setAmbientMusic(enabled: Boolean) {
        dataStore.edit { it[Keys.AMBIENT_MUSIC] = enabled }
    }

    override suspend fun setVolume(volume: Float) {
        dataStore.edit { it[Keys.VOLUME] = volume }
    }

    override suspend fun setDifficulty(difficulty: Difficulty) {
        dataStore.edit { it[Keys.DIFFICULTY] = difficulty.name }
    }
}
