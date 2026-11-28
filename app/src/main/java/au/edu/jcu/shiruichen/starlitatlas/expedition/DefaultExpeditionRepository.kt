package au.edu.jcu.shiruichen.starlitatlas.expedition

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.room.withTransaction
import au.edu.jcu.shiruichen.starlitatlas.BuildConfig
import au.edu.jcu.shiruichen.starlitatlas.data.local.*
import au.edu.jcu.shiruichen.starlitatlas.data.remote.*
import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import java.time.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import okhttp3.*
import retrofit2.http.*

/**
 * Coordinates optional online content and the local explorer journal. Room handles remain private;
 * callers use the repository contract rather than DAOs.
 */
@Singleton
class DefaultExpeditionRepository
@Inject
constructor(
    private val db: AtlasDatabase,
    private val weatherCache: SkyCacheDatabase,
    private val skyApi: SkyApi,
    private val issApi: IssApi,
    private val geo: GeoApi,
    private val nasa: ApodApi,
) : ExpeditionRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private val client =
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .build()
    private val dao = db.expeditionDao()
    override val favorites =
        dao.favorites().map { rows ->
            rows.mapNotNull { runCatching { json.decodeFromString<Apod>(it.payload) }.getOrNull() }
        }
    override val forecasts =
        dao.forecasts().map { rows ->
            rows.mapNotNull {
                runCatching { json.decodeFromString<AreaForecast>(it.payload) }.getOrNull()
            }
        }
    override val presetForecasts =
        weatherCache.cacheDao().observeAll().map { rows ->
            rows.mapNotNull {
                runCatching { json.decodeFromString<SkyForecast>(it.payload) }.getOrNull()
            }
        }
    private val gate = Mutex()
    private var lastSkyRequest = 0L
    private val _latestIss = MutableStateFlow<IssPosition?>(null)
    override val latestIss: StateFlow<IssPosition?> = _latestIss.asStateFlow()
    private val _daily = MutableStateFlow<Apod?>(null)
    override val daily: StateFlow<Apod?> = _daily.asStateFlow()
    private val _dailyImage = MutableStateFlow<Bitmap?>(null)
    override val dailyImage: StateFlow<Bitmap?> = _dailyImage.asStateFlow()
    private var apod: Apod? = null
    private var apodTick = 0L
    private var apodDay: String? = null
    override val journal =
        combine(
                db.learningDao().allAttempts(),
                db.predictionDao().allAttempts(),
                dao.recognitions(),
                dao.studyTimes(),
            ) { _, _, _, _ ->
                Unit
            }
            .mapLatest { rebuildJournal() }

    override suspend fun recordActive(seconds: Long) =
        db.withTransaction {
            require(seconds in 1..60)
            val day = LocalDate.now().toString()
            val previous = dao.readStudyTimes().firstOrNull { it.date == day }?.seconds ?: 0L
            dao.studyTime(StudyTimeEntity(day, Math.addExact(previous, seconds)))
        }

    override suspend fun rebuildJournal(): Journal =
        db.withTransaction {
            val quizzes = db.learningDao().readAttempts()
            val predictions = db.predictionDao().readAttempts()
            val visuals = dao.allRecognition()
            val events =
                quizzes.map { Triple(it.completedAt, it.questionCount, it.durationSeconds) } +
                    predictions.map { Triple(it.completedAt, 1, 0L) } +
                    visuals.map {
                        Triple(it.completedAt, decodeAnswers(it.answers).size, it.seconds)
                    }
            val zone = ZoneId.systemDefault()
            val days =
                events
                    .groupBy {
                        Instant.ofEpochMilli(it.first).atZone(zone).toLocalDate().toString()
                    }
                    .map { (date, rows) ->
                        DailyEntity(date, rows.sumOf { it.second }, rows.sumOf { it.third })
                    }
                    .sortedBy { it.date }
            val badges = buildList {
                quizzes
                    .minByOrNull { it.completedAt }
                    ?.let { add(BadgeEntity("first_quiz", it.completedAt)) }
                visuals
                    .minByOrNull { it.completedAt }
                    ?.let { add(BadgeEntity("pattern_explorer", it.completedAt)) }
                predictions
                    .minByOrNull { it.completedAt }
                    ?.let { add(BadgeEntity("orbit_navigator", it.completedAt)) }
                var total = 0
                events
                    .sortedBy { it.first }
                    .firstOrNull {
                        total += it.second
                        total >= 10
                    }
                    ?.let { add(BadgeEntity("ten_questions", it.first)) }
                val dates = days.map { LocalDate.parse(it.date) }.toSet()
                val third =
                    dates.sorted().firstOrNull {
                        it.minusDays(1) in dates && it.minusDays(2) in dates
                    }
                third?.let {
                    add(BadgeEntity("three_days", it.atStartOfDay(zone).toInstant().toEpochMilli()))
                }
            }
            dao.clearDays()
            dao.daily(days)
            dao.badges(badges)
            Journal(visuals, days, dao.readBadges(), dao.readStudyTimes().sumOf { it.seconds })
        }

    override fun decodeAnswers(raw: String): List<RecognitionAnswer> =
        runCatching { json.decodeFromString<List<RecognitionAnswer>>(raw) }
            .getOrDefault(emptyList())

    override suspend fun saveRecognition(
        id: String,
        answers: List<RecognitionAnswer>,
        seconds: Long,
        revision: Long,
    ) =
        db.withTransaction<Unit> {
            require(
                answers.size == patterns.size &&
                    answers.map { it.pattern }.toSet() == patterns.map { it.id }.toSet()
            )
            require(
                answers.all { a -> patterns.any { it.id == a.selected } } &&
                    seconds >= 0 &&
                    id.isNotBlank()
            )
            if ((db.historyAdminDao().generation() ?: 0) != revision)
                throw HistoryClearedException()
            dao.recognition(
                RecognitionEntity(
                    id,
                    System.currentTimeMillis(),
                    json.encodeToString(answers),
                    seconds,
                )
            )
        }

    override suspend fun search(query: String) =
        gate.withLock {
            require(query.trim().length in 2..80)
            geo.search(query.trim()).results.mapNotNull { runCatching { it.area() }.getOrNull() }
        }

    override suspend fun loadArea(input: Area): Pair<AreaForecast, Boolean> =
        gate.withLock {
            val area = input.blurred()
            val now = System.currentTimeMillis()
            dao.prune(now - 86400000L)
            val cached =
                dao.cache(area.key)?.let {
                    runCatching { json.decodeFromString<AreaForecast>(it.payload) }.getOrNull()
                }
            val usable = cached?.takeIf { it.tonight(now) && now - it.fetched in 0..86400000L }
            if (usable != null && now - usable.fetched < 900000L) return@withLock usable to true
            try {
                require(
                    android.os.SystemClock.elapsedRealtime() - lastSkyRequest >= 5000 ||
                        lastSkyRequest == 0L
                ) {
                    "Wait five seconds before trying again."
                }
                lastSkyRequest = android.os.SystemClock.elapsedRealtime()
                val dto = skyApi.forecast(area.latitude, area.longitude, area.zone)
                val zone = ZoneId.of(dto.timezone)
                val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
                val start = date.atTime(18, 0).atZone(zone).toEpochSecond()
                val end = date.plusDays(1).atTime(6, 0).atZone(zone).toEpochSecond()
                val expectedHours = ((end - start) / 3600).toInt()
                require(dto.hourly.time.zipWithNext().all { (a, b) -> b - a == 3600L })
                val indices =
                    dto.hourly.time.indices.filter { dto.hourly.time[it] in start until end }
                fun summary(values: List<Int?>, unit: String?, max: Boolean): Int? {
                    val vs = indices.map { values.getOrNull(it) }
                    if (
                        unit != "%" ||
                            vs.size != expectedHours ||
                            vs.any { it == null || it !in 0..100 }
                    )
                        return null
                    return if (max) vs.maxOf { it!! } else vs.map { it!! }.average().toInt()
                }
                fun event(day: LocalDate, values: List<Long?>) =
                    values
                        .getOrNull(
                            dto.daily.time.indexOfFirst {
                                Instant.ofEpochSecond(it).atZone(zone).toLocalDate() == day
                            }
                        )
                        ?.takeIf { it > 0 }
                val result =
                    AreaForecast(
                        area.copy(zone = dto.timezone),
                        date.toString(),
                        System.currentTimeMillis(),
                        summary(dto.hourly.cloud, dto.units.cloud, false),
                        summary(dto.hourly.rain, dto.units.rain, true),
                        event(date, dto.daily.sunset),
                        event(date.plusDays(1), dto.daily.sunrise),
                    )
                dao.cache(ObservationEntity(area.key, result.fetched, json.encodeToString(result)))
                result to false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (usable != null) usable to true else throw e
            }
        }

    override suspend fun clearAreaCache() = gate.withLock { dao.clearCache() }

    override suspend fun loadApod(): Apod =
        gate.withLock {
            val tick = android.os.SystemClock.elapsedRealtime()
            val day = LocalDate.now(ZoneOffset.UTC).toString()
            apod
                ?.takeIf { apodDay == day && tick - apodTick < 3600000L }
                ?.let {
                    return@withLock it
                }
            require(apodTick == 0L || tick - apodTick >= 10000L) { "Wait before retrying NASA." }
            apodTick = tick
            nasa
                .today(BuildConfig.NASA_API_KEY)
                .filter {
                    runCatching { LocalDate.parse(it.date) <= LocalDate.parse(day) }
                        .getOrDefault(false)
                }
                .maxByOrNull { it.date }
                .let { requireNotNull(it) { "No published APOD available" } }
                .also {
                    require(
                        it.title.isNotBlank() && runCatching { LocalDate.parse(it.date) }.isSuccess
                    )
                    require(it.mediaType in listOf("image", "video", "iframe"))
                    if (apod?.url != it.url) _dailyImage.value = null
                    apod = it
                    apodDay = day
                    _daily.value = it
                }
        }

    override suspend fun favorite(item: Apod, save: Boolean) =
        gate.withLock {
            if (save) dao.favorite(FavoriteEntity(item.date, json.encodeToString(item)))
            else dao.removeFavorite(item.date)
        }

    override suspend fun image(url: String): Bitmap =
        withContext(Dispatchers.IO) {
            require(url.startsWith("https://"))
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                require(response.isSuccessful)
                val body = requireNotNull(response.body)
                require(body.contentLength() <= 6000000)
                val bytes =
                    body.byteStream().use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= 6000000)
                            out.write(buffer, 0, count)
                        }
                        out.toByteArray()
                    }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                require(bounds.outWidth > 0 && bounds.outHeight > 0)
                var sample = 1
                while (
                    bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600
                ) sample *= 2
                requireNotNull(
                        BitmapFactory.decodeByteArray(
                            bytes,
                            0,
                            bytes.size,
                            BitmapFactory.Options().apply { inSampleSize = sample },
                        )
                    )
                    .also { if (daily.value?.imageUrl == url) _dailyImage.value = it }
            }
        }

    override suspend fun historyRevision(): Long = db.historyAdminDao().generation() ?: 0L

    override fun rememberIss(position: IssPosition) {
        _latestIss.value = position
    }

    override suspend fun orbitPositions(times: List<Long>): List<IssPosition> {
        val rows =
            issApi
                .positions(times.joinToString(","))
                .map { it.asModel() }
                .sortedBy { it.timestampSeconds }
        require(rows.size == times.size && rows.map { it.timestampSeconds } == times)
        return rows
    }
}
