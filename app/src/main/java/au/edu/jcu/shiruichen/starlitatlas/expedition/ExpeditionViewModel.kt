package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.graphics.Bitmap
import androidx.lifecycle.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.*
import kotlinx.serialization.json.Json

/**
 * Owns explorer UI state and user-initiated actions; opening a screen does not start a network
 * load.
 */
@HiltViewModel
class ExpeditionViewModel
@Inject
constructor(
    private val repository: ExpeditionRepository,
    private val iss: IssRepository,
    private val saved: SavedStateHandle,
) : ViewModel() {
    val journal =
        repository.journal
            .catch {
                _error.value = "Learning journal could not be loaded. Try reopening this page."
                emit(Journal())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Journal())
    val favorites =
        repository.favorites.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList(),
        )
    val forecasts =
        repository.forecasts.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList(),
        )
    val presets =
        repository.presetForecasts.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList(),
        )
    private val _busy = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _apod = MutableStateFlow<Apod?>(null)
    private val _bitmap = MutableStateFlow<Bitmap?>(null)
    private val _places = MutableStateFlow<List<Area>>(emptyList())
    private val _selected =
        MutableStateFlow(
            saved.get<String>("area")?.let {
                runCatching { Json.decodeFromString<Area>(it) }.getOrNull()
            }
        )
    private val _forecast = MutableStateFlow<AreaForecast?>(null)
    private val _cached = MutableStateFlow(false)
    private val _orbit = MutableStateFlow<List<IssPosition>>(emptyList())
    private val _snapshot = MutableStateFlow(iss.cachedPosition())
    val busy = _busy.asStateFlow()
    val error = _error.asStateFlow()
    val apod = _apod.asStateFlow()
    val bitmap = _bitmap.asStateFlow()
    val places = _places.asStateFlow()
    val selected = _selected.asStateFlow()
    val forecast = _forecast.asStateFlow()
    val cached = _cached.asStateFlow()
    val orbit = _orbit.asStateFlow()
    val snapshot = _snapshot.asStateFlow()
    val daily = repository.daily
    val dailyImage = repository.dailyImage

    fun decodeAnswers(raw: String) = repository.decodeAnswers(raw)

    private var task: Job? = null

    private fun action(block: suspend () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        _error.value = null
        task =
            viewModelScope.launch {
                try {
                    block()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    _error.value =
                        "Could not complete this action. Check your connection, wait a few seconds and retry. Saved records are kept."
                } finally {
                    _busy.value = false
                }
            }
    }

    fun search(query: String) = action {
        _places.value = repository.search(query)
        if (_places.value.isEmpty())
            _error.value = "No matching cities. Try a nearby city or a different spelling."
    }

    fun select(area: Area) {
        if (_busy.value) return
        _selected.value = area.blurred()
        saved["area"] = Json.encodeToString(_selected.value!!)
        _forecast.value = null
        _cached.value = false
        _error.value = null
    }

    fun loadArea() = action {
        _selected.value?.let {
            val result = repository.loadArea(it)
            _forecast.value = result.first
            _cached.value = result.second
        }
    }

    fun nasa() = action {
        _apod.value = repository.loadApod()
        _bitmap.value = null
    }

    fun showFavorite(value: Apod) {
        _apod.value = value
        _bitmap.value = null
    }

    fun image() = action {
        _apod.value
            ?.takeIf { it.mediaType == "image" }
            ?.imageUrl
            ?.let { _bitmap.value = repository.image(it) }
    }

    fun favorite(item: Apod, save: Boolean) = action { repository.favorite(item, save) }

    fun refreshSnapshot() {
        _snapshot.value =
            listOfNotNull(iss.cachedPosition(), repository.latestIss.value).maxByOrNull {
                it.timestampSeconds
            }
    }

    fun summary() = action {
        val failures = mutableListOf<String>()
        try {
            repository.loadArea(Area("Singapore", 1.3, 103.8, "Asia/Singapore"))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failures += "sky"
        }
        try {
            _snapshot.value = iss.fetchPosition()
            repository.rememberIss(requireNotNull(_snapshot.value))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failures += "ISS"
        }
        if (failures.isNotEmpty())
            _error.value =
                "Could not update ${failures.joinToString(" and ")}. Any available previous data remains labelled with its time."
    }

    fun loadOrbit() = action {
        val start = System.currentTimeMillis() / 1000
        val times = (0..9).map { start + it * 600 }
        val rows = repository.orbitPositions(times)
        require(rows.size == 10 && rows.map { it.timestampSeconds } == times)
        _orbit.value = rows
        _snapshot.value = rows.first()
        repository.rememberIss(rows.first())
    }

    fun cancelOperation() {
        task?.cancel()
        _busy.value = false
    }

    fun clearAreaCache() = action {
        repository.clearAreaCache()
        _forecast.value = null
    }

    // Fixed round identity, order and answer choices survive ordinary process recreation.
    val roundId: String
        get() =
            saved.get<String>("visualId")
                ?: UUID.randomUUID().toString().also { saved["visualId"] = it }

    private val _answers =
        MutableStateFlow(
            saved.get<String>("visualAnswers")?.let {
                runCatching { Json.decodeFromString<List<RecognitionAnswer>>(it) }.getOrNull()
            } ?: emptyList()
        )
    private val _completed = MutableStateFlow(saved.get<Boolean>("visualDone") ?: false)
    val answers = _answers.asStateFlow()
    val completed = _completed.asStateFlow()
    private var revision: Long? = null
    private val started: Long =
        saved.get<Long>("visualStarted")
            ?: System.currentTimeMillis().also { saved["visualStarted"] = it }

    init {
        viewModelScope.launch {
            revision =
                saved.get<Long>("visualRevision")
                    ?: repository.historyRevision().also { saved["visualRevision"] = it }
        }
    }

    fun choose(pattern: String, selection: String) {
        if (_answers.value.any { it.pattern == pattern } || _completed.value) return
        _answers.value = _answers.value + RecognitionAnswer(pattern, selection)
        saved["visualAnswers"] = Json.encodeToString(_answers.value)
    }

    fun finish() = action {
        val rev = revision ?: throw IllegalStateException("Preparing round")
        repository.saveRecognition(
            roundId,
            _answers.value,
            ((System.currentTimeMillis() - started) / 1000).coerceAtLeast(0),
            rev,
        )
        _completed.value = true
        saved["visualDone"] = true
    }
}
