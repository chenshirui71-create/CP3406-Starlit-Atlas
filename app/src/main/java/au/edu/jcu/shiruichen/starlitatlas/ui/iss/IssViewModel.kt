package au.edu.jcu.shiruichen.starlitatlas.ui.iss

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssCooldownException
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.domain.model.LatitudeRegion
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class IssUiState(
    val position: IssPosition? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val choice: LatitudeRegion? = null,
)

@HiltViewModel
class IssViewModel
@Inject
constructor(private val repository: IssRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    private val cached = repository.cachedPosition()
    private val mutableState =
        MutableStateFlow(IssUiState(position = cached, choice = restoredChoice(cached)))
    val state = mutableState.asStateFlow()

    // Opening Home or this screen does not start a request. The learner chooses to connect.
    fun refresh() {
        if (state.value.loading) return
        mutableState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val sample = repository.fetchPosition()
                mutableState.value = IssUiState(position = sample, choice = restoredChoice(sample))
            } catch (cancelled: CancellationException) {
                mutableState.update { it.copy(loading = false) }
                throw cancelled
            } catch (error: Exception) {
                val message =
                    when (error) {
                        is IssCooldownException -> "Please wait five seconds, then retry."
                        is HttpException ->
                            if (error.code() == 429) {
                                "The ISS service is busy. Wait a minute, then retry."
                            } else "The ISS service is unavailable. Please try again later."
                        is IOException -> "Could not connect. Check your connection and retry."
                        else -> "The ISS response could not be read. Please try again later."
                    }
                mutableState.update { it.copy(loading = false, error = message) }
            }
        }
    }

    fun choose(region: LatitudeRegion) {
        val current = state.value
        val sample = current.position ?: return
        if (current.choice != null || current.loading) return
        saved["challengeSnapshot"] = sample.snapshotId
        saved["challengeChoice"] = region.name
        mutableState.update { it.copy(choice = region) }
    }

    private fun restoredChoice(sample: IssPosition?): LatitudeRegion? {
        if (sample == null || saved.get<String>("challengeSnapshot") != sample.snapshotId)
            return null
        val choice = saved.get<String>("challengeChoice")
        return LatitudeRegion.entries.firstOrNull { it.name == choice }
    }
}
