package au.edu.jcu.shiruichen.starlitatlas.ui.sky

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyLoad
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class SkyUiState(
    val city: SkyCity = SkyCity.SINGAPORE,
    val loading: Boolean = false,
    val result: SkyLoad? = null,
    val error: String? = null,
    val message: String? = null,
)

@HiltViewModel
class SkyViewModel
@Inject
constructor(private val repository: SkyRepository, private val saved: SavedStateHandle) :
    ViewModel() {
    private val mutableState =
        MutableStateFlow(
            SkyUiState(
                city =
                    SkyCity.entries.firstOrNull { it.name == saved.get<String>("skyCity") }
                        ?: SkyCity.SINGAPORE
            )
        )
    val state = mutableState.asStateFlow()
    private var job: Job? = null

    fun selectCity(city: SkyCity) {
        if (city == state.value.city) return
        job?.cancel()
        saved["skyCity"] = city.name
        // A selection alone does not send a request or show the previous city's data.
        mutableState.value = SkyUiState(city = city)
    }

    fun load() {
        if (state.value.loading) return
        val city = state.value.city
        mutableState.update { it.copy(loading = true, error = null, message = null) }
        job =
            viewModelScope.launch {
                try {
                    val result = repository.load(city)
                    if (state.value.city == city)
                        mutableState.value = SkyUiState(city = city, result = result)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    val message =
                        when (error) {
                            is IOException -> "Could not connect. Check your connection and retry."
                            is HttpException ->
                                "The weather service is unavailable. Try again later."
                            else -> "Forecast unavailable. Wait a few seconds and retry."
                        }
                    if (state.value.city == city)
                        mutableState.update {
                            it.copy(loading = false, result = null, error = message)
                        }
                }
            }
    }

    fun clearCache() {
        if (state.value.loading) return
        mutableState.update { it.copy(loading = true, error = null) }
        job =
            viewModelScope.launch {
                try {
                    repository.clearCache()
                    mutableState.update {
                        it.copy(
                            loading = false,
                            result = null,
                            message = "Weather cache deleted. Quiz records are unchanged.",
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update {
                        it.copy(
                            loading = false,
                            error = "Could not delete the weather cache. Try again.",
                        )
                    }
                }
            }
    }
}
