package au.edu.jcu.shiruichen.starlitatlas.ui.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LearnUiState(
    val loading: Boolean = true,
    val objects: List<CelestialObject> = emptyList(),
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val error: Boolean = false,
)

@HiltViewModel
class LearnViewModel
@Inject
constructor(private val repository: LearningRepository, private val settings: SettingsRepository) :
    ViewModel() {
    private val mutableState = MutableStateFlow(LearnUiState())
    val state = mutableState.asStateFlow()
    private var loadJob: Job? = null

    init {
        retry()
    }

    fun retry() {
        loadJob?.cancel()
        mutableState.value = LearnUiState()
        loadJob =
            viewModelScope.launch {
                repository
                    .observeObjects()
                    .combine(settings.settings) { objects, prefs ->
                        LearnUiState(
                            loading = false,
                            objects = objects,
                            difficulty = prefs.difficulty,
                        )
                    }
                    .catch { emit(LearnUiState(loading = false, error = true)) }
                    .collect { mutableState.value = it }
            }
    }
}
