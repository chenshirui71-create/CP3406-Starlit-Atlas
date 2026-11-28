package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.graphics.Bitmap
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyForecast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Boundary used by explorer screens and foreground timing. Implementations own networking,
 * persistence and stale-draft protection; consumers cannot access Room or mutate shared observable
 * state directly.
 */
interface ExpeditionRepository {
    val favorites: Flow<List<Apod>>
    val forecasts: Flow<List<AreaForecast>>
    val presetForecasts: Flow<List<SkyForecast>>
    val journal: Flow<Journal>
    val latestIss: StateFlow<IssPosition?>
    val daily: StateFlow<Apod?>
    val dailyImage: StateFlow<Bitmap?>

    suspend fun recordActive(seconds: Long)

    suspend fun rebuildJournal(): Journal

    fun decodeAnswers(raw: String): List<RecognitionAnswer>

    suspend fun historyRevision(): Long

    suspend fun saveRecognition(
        id: String,
        answers: List<RecognitionAnswer>,
        seconds: Long,
        revision: Long,
    )

    suspend fun search(query: String): List<Area>

    suspend fun loadArea(input: Area): Pair<AreaForecast, Boolean>

    suspend fun clearAreaCache()

    suspend fun loadApod(): Apod

    suspend fun favorite(item: Apod, save: Boolean)

    suspend fun image(url: String): Bitmap

    fun rememberIss(position: IssPosition)

    suspend fun orbitPositions(times: List<Long>): List<IssPosition>
}
