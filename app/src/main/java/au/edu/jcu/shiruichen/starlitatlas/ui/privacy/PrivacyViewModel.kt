package au.edu.jcu.shiruichen.starlitatlas.ui.privacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PrivacyRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.StoredDataCounts
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PrivacyUiState(
    val loading: Boolean = true,
    val counts: StoredDataCounts = StoredDataCounts(),
    val countsAvailable: Boolean = false,
    val deleting: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val historyDeleted: Boolean = false,
)

@HiltViewModel
class PrivacyViewModel @Inject constructor(private val repository: PrivacyRepository) :
    ViewModel() {
    private val mutableState = MutableStateFlow(PrivacyUiState())
    val state = mutableState.asStateFlow()
    private var observer: Job? = null

    init {
        retry()
    }

    fun retry() {
        observer?.cancel()
        mutableState.update { it.copy(loading = true, error = null) }
        observer =
            viewModelScope.launch {
                repository.counts
                    .catch {
                        mutableState.update {
                            it.copy(
                                loading = false,
                                error = "Stored data could not be read. Try again.",
                            )
                        }
                    }
                    .collect { counts ->
                        mutableState.update {
                            it.copy(loading = false, counts = counts, countsAvailable = true)
                        }
                    }
            }
    }

    fun deleteHistory() = performDelete(history = true)

    fun clearWeather() = performDelete(history = false)

    fun handledDeletion() {
        mutableState.update { it.copy(historyDeleted = false) }
    }

    private fun performDelete(history: Boolean) {
        if (state.value.loading || state.value.deleting) return
        mutableState.update { it.copy(deleting = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                if (history) repository.deleteLearningHistory() else repository.clearWeatherCache()
                mutableState.update {
                    it.copy(
                        deleting = false,
                        historyDeleted = history,
                        message =
                            if (history) "Learning history deleted."
                            else "Weather cache cleared. Learning records are unchanged.",
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.update {
                    it.copy(
                        deleting = false,
                        error =
                            "Deletion could not be completed. Your confirmation did not reset the app; please retry.",
                    )
                }
            }
        }
    }
}
