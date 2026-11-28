package au.edu.jcu.shiruichen.starlitatlas.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.serialization.Serializable

/** Public city-area presets, not a learner's GPS coordinates. */
@Serializable
enum class SkyCity(
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val zone: String,
) {
    SINGAPORE("Singapore", 1.3, 103.8, "Asia/Singapore"),
    BRISBANE("Brisbane", -27.5, 153.0, "Australia/Brisbane");

    fun localDate(nowMillis: Long): LocalDate =
        Instant.ofEpochMilli(nowMillis).atZone(ZoneId.of(zone)).toLocalDate()
}

@Serializable
data class SkyHour(val timestampSeconds: Long, val cloudPercent: Int?, val rainPercent: Int?) {
    init {
        require(timestampSeconds > 0)
        require(cloudPercent == null || cloudPercent in 0..100)
        require(rainPercent == null || rainPercent in 0..100)
    }
}

@Serializable
data class SkyForecast(
    val city: SkyCity,
    val planningDate: String,
    val fetchedAtMillis: Long,
    val sunsetSeconds: Long?,
    val sunriseSeconds: Long?,
    val hours: List<SkyHour>,
) {
    init {
        val date = LocalDate.parse(planningDate)
        require(fetchedAtMillis > 0)
        require(sunsetSeconds == null || sunsetSeconds > 0)
        require(sunriseSeconds == null || sunriseSeconds > 0)
        require(hours.size <= 12 && hours.map { it.timestampSeconds }.distinct().size == hours.size)
        val start = date.atTime(18, 0).atZone(ZoneId.of(city.zone)).toEpochSecond()
        require(
            hours.all { it.timestampSeconds >= start && it.timestampSeconds < start + 12 * 3600 }
        )
    }

    // Incomplete data is unknown, never replaced by clear skies or zero rain.
    val averageCloud: Int?
        get() = if (completeCloud) hours.map { it.cloudPercent!! }.average().toInt() else null

    val maximumRain: Int?
        get() =
            if (hours.size == 12 && hours.all { it.rainPercent != null })
                hours.maxOf { it.rainPercent!! }
            else null

    private val completeCloud: Boolean
        get() = hours.size == 12 && hours.all { it.cloudPercent != null }

    val cloudSummary: String
        get() =
            when (val cover = averageCloud) {
                null -> "Cloud forecast incomplete"
                in 0..25 -> "Mostly clear in the planning window"
                in 26..60 -> "Mixed cloud in the planning window"
                else -> "Cloudy in the planning window"
            }

    fun isForTonight(nowMillis: Long): Boolean =
        planningDate == city.localDate(nowMillis).toString()
}

data class SkyLoad(
    val forecast: SkyForecast,
    val fromCache: Boolean,
    val stale: Boolean,
    val notice: String? = null,
)
