package au.edu.jcu.shiruichen.starlitatlas.data.remote

import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyForecast
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyHour
import java.time.Instant
import java.time.ZoneId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface SkyApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("timezone") timezone: String,
        @Query("hourly") hourly: String = "cloud_cover,precipitation_probability",
        @Query("daily") daily: String = "sunrise,sunset",
        @Query("forecast_days") days: Int = 2,
        @Query("timeformat") timeformat: String = "unixtime",
    ): SkyForecastDto
}

@Serializable
data class SkyForecastDto(
    val timezone: String,
    val hourly: SkyHourlyDto,
    val daily: SkyDailyDto,
    @SerialName("hourly_units") val units: SkyUnitsDto,
) {
    fun asModel(city: SkyCity, nowMillis: Long): SkyForecast {
        require(timezone == city.zone) { "Unexpected forecast time zone." }
        require(
            hourly.time.isNotEmpty() && hourly.time.zipWithNext().all { (a, b) -> b - a == 3600L }
        )
        require(hourly.cloud.isEmpty() || hourly.cloud.size == hourly.time.size)
        require(hourly.rain.isEmpty() || hourly.rain.size == hourly.time.size)
        require(daily.sunrise.isEmpty() || daily.sunrise.size == daily.time.size)
        require(daily.sunset.isEmpty() || daily.sunset.size == daily.time.size)
        val zone = ZoneId.of(city.zone)
        val date = city.localDate(nowMillis)
        val start = date.atTime(18, 0).atZone(zone).toEpochSecond()
        val hours =
            hourly.time.mapIndexedNotNull { index, time ->
                if (time < start || time >= start + 12 * 3600) null
                else
                    SkyHour(
                        time,
                        if (units.cloud == "%") hourly.cloud.getOrNull(index) else null,
                        if (units.rain == "%") hourly.rain.getOrNull(index) else null,
                    )
            }
        fun dayIndex(day: java.time.LocalDate) =
            daily.time.indexOfFirst { Instant.ofEpochSecond(it).atZone(zone).toLocalDate() == day }
        val sunset = daily.sunset.getOrNull(dayIndex(date))
        val sunrise = daily.sunrise.getOrNull(dayIndex(date.plusDays(1)))
        return SkyForecast(city, date.toString(), nowMillis, sunset, sunrise, hours)
    }
}

@Serializable
data class SkyHourlyDto(
    val time: List<Long>,
    @SerialName("cloud_cover") val cloud: List<Int?> = emptyList(),
    @SerialName("precipitation_probability") val rain: List<Int?> = emptyList(),
)

@Serializable
data class SkyDailyDto(
    val time: List<Long>,
    val sunrise: List<Long?> = emptyList(),
    val sunset: List<Long?> = emptyList(),
)

@Serializable
data class SkyUnitsDto(
    @SerialName("cloud_cover") val cloud: String? = null,
    @SerialName("precipitation_probability") val rain: String? = null,
)
