package au.edu.jcu.shiruichen.starlitatlas.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.LearningRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class StatsUiState(
    val loading: Boolean = true,
    val summary: ProgressSummary = ProgressSummary(),
    val topics: List<TopicProgress> = emptyList(),
    val recent: List<PracticeAttempt> = emptyList(),
    val error: Boolean = false,
    val predictionSummary: PredictionSummary = PredictionSummary(),
    val predictions: List<PredictionAttempt> = emptyList(),
)

@HiltViewModel
class StatsViewModel
@Inject
constructor(
    private val repository: LearningRepository,
    private val predictions: PredictionRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(StatsUiState())
    val state = mutableState.asStateFlow()
    private var loadJob: Job? = null

    init {
        retry()
    }

    fun retry() {
        loadJob?.cancel()
        mutableState.value = StatsUiState()
        loadJob =
            viewModelScope.launch {
                combine(
                        repository.summary,
                        repository.topics,
                        repository.recent,
                        predictions.summary,
                        predictions.recent,
                    ) { summary, topics, recent, predictionSummary, attempts ->
                        StatsUiState(
                            loading = false,
                            summary = summary,
                            topics = topics,
                            recent = recent,
                            predictionSummary = predictionSummary,
                            predictions = attempts,
                        )
                    }
                    .catch { emit(StatsUiState(loading = false, error = true)) }
                    .collect { mutableState.value = it }
            }
    }
}
