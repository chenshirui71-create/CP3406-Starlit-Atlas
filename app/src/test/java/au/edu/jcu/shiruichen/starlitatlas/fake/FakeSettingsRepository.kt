package au.edu.jcu.shiruichen.starlitatlas.fake

import au.edu.jcu.shiruichen.starlitatlas.data.repository.SettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** In-memory [SettingsRepository] for ViewModel tests. */
class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {

    private val state = MutableStateFlow(initial)

    override val settings: Flow<UserSettings> = state

    override suspend fun setCalmMode(enabled: Boolean) =
        state.update { it.copy(calmMode = enabled) }

    override suspend fun setSoundEffects(enabled: Boolean) =
        state.update { it.copy(soundEffects = enabled) }

    override suspend fun setAmbientMusic(enabled: Boolean) =
        state.update { it.copy(ambientMusic = enabled) }

    override suspend fun setVolume(volume: Float) = state.update { it.copy(volume = volume) }

    override suspend fun setDifficulty(difficulty: Difficulty) =
        state.update { it.copy(difficulty = difficulty) }
}
