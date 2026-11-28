package au.edu.jcu.shiruichen.starlitatlas.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SettingsRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.Difficulty
import au.edu.jcu.shiruichen.starlitatlas.domain.model.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Exposes user preferences to the UI and forwards changes to the repository. */
@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: SettingsRepository) :
    ViewModel() {

    val settings: StateFlow<UserSettings> =
        repository.settings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = UserSettings(),
        )

    fun setCalmMode(enabled: Boolean) {
        viewModelScope.launch { repository.setCalmMode(enabled) }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEffects(enabled) }
    }

    fun setAmbientMusic(enabled: Boolean) {
        viewModelScope.launch { repository.setAmbientMusic(enabled) }
    }

    /** Volume is clamped here so no caller can store a value outside 0..1. */
    fun setVolume(volume: Float) {
        viewModelScope.launch { repository.setVolume(volume.coerceIn(0f, 1f)) }
    }

    fun setDifficulty(difficulty: Difficulty) {
        viewModelScope.launch { repository.setDifficulty(difficulty) }
    }
}
