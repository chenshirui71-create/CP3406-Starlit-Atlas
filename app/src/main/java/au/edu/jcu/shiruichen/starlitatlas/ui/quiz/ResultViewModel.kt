package au.edu.jcu.shiruichen.starlitatlas.ui.quiz

import androidx.lifecycle.*
import androidx.navigation.toRoute
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.PracticeResult
import au.edu.jcu.shiruichen.starlitatlas.ui.navigation.QuizResultRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*

data class ResultUiState(
    val loading: Boolean = true,
    val result: PracticeResult? = null,
    val error: Boolean = false,
)

@HiltViewModel
class ResultViewModel @Inject constructor(repository: LearningRepository, saved: SavedStateHandle) :
    ViewModel() {
    private val route = saved.toRoute<QuizResultRoute>()
    val state =
        repository
            .result(route.sessionId)
            .map { ResultUiState(loading = false, result = it) }
            .catch { emit(ResultUiState(loading = false, error = true)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResultUiState())
}
