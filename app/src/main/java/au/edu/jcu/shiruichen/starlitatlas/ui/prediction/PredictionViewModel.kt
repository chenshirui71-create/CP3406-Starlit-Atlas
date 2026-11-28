package au.edu.jcu.shiruichen.starlitatlas.ui.prediction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.PredictionRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.GeoGuess
import au.edu.jcu.shiruichen.starlitatlas.domain.model.HistoryClearedException
import au.edu.jcu.shiruichen.starlitatlas.domain.model.PredictionAttempt
import au.edu.jcu.shiruichen.starlitatlas.domain.model.PredictionRound
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class PredictionUiState(
    val round: PredictionRound? = null,
    val guess: GeoGuess? = null,
    val record: PredictionAttempt? = null,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class PredictionViewModel
@Inject
constructor(private val repository: PredictionRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    private val restored =
        runCatching {
                saved.get<String>("round")?.let { Json.decodeFromString<PredictionRound>(it) }
            }
            .getOrNull()
    private val restoredGuess =
        runCatching {
                val latitude = saved.get<Double>("guessLat")
                val longitude = saved.get<Double>("guessLon")
                if (latitude != null && longitude != null) GeoGuess(latitude, longitude) else null
            }
            .getOrNull()
    private val mutableState =
        MutableStateFlow(
            PredictionUiState(round = restored, guess = restoredGuess, loading = restored != null)
        )
    val state = mutableState.asStateFlow()

    init {
        if (restored != null)
            viewModelScope.launch {
                try {
                    if (restored.historyRevision != repository.currentHistoryRevision())
                        throw HistoryClearedException()
                    val record = repository.find(restored.id)
                    mutableState.update {
                        it.copy(
                            loading = false,
                            record = record,
                            guess =
                                record?.let { row ->
                                    GeoGuess(row.guessLatitude, row.guessLongitude)
                                } ?: it.guess,
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: HistoryClearedException) {
                    discardOldRound()
                } catch (_: Exception) {
                    mutableState.update {
                        it.copy(
                            loading = false,
                            error =
                                "Saved progress could not be checked. Submission can be retried safely.",
                        )
                    }
                }
            }
    }

    fun start() {
        if (state.value.loading || state.value.saving) return
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val round = repository.prepare()
                saved["round"] = Json.encodeToString(round)
                saved.remove<Double>("guessLat")
                saved.remove<Double>("guessLon")
                mutableState.value = PredictionUiState(round = round)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.update {
                    it.copy(
                        loading = false,
                        error =
                            "Could not prepare the challenge. Check your connection and try again later.",
                    )
                }
            }
        }
    }

    fun choose(latitude: Double, longitude: Double) {
        val current = state.value
        if (current.round == null || current.loading || current.saving || current.record != null)
            return
        val guess = runCatching { GeoGuess(latitude, longitude) }.getOrNull()
        if (guess == null) {
            mutableState.update {
                it.copy(error = "Use latitude −90 to 90 and longitude −180 to 180.")
            }
            return
        }
        saved["guessLat"] = latitude
        saved["guessLon"] = longitude
        mutableState.update { it.copy(guess = guess, error = null) }
    }

    private fun discardOldRound() {
        saved.remove<String>("round")
        saved.remove<Double>("guessLat")
        saved.remove<Double>("guessLon")
        mutableState.value =
            PredictionUiState(error = "History was deleted. Start a new challenge.")
    }

    fun submit() {
        val current = state.value
        val round = current.round ?: return
        val guess = current.guess ?: return
        if (current.loading || current.saving || current.record != null) return
        mutableState.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                val record = repository.save(round, guess)
                mutableState.update {
                    it.copy(
                        saving = false,
                        record = record,
                        guess = GeoGuess(record.guessLatitude, record.guessLongitude),
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: HistoryClearedException) {
                discardOldRound()
            } catch (_: Exception) {
                mutableState.update {
                    it.copy(
                        saving = false,
                        error = "Your result was not saved. Tap Check and save to retry.",
                    )
                }
            }
        }
    }
}
