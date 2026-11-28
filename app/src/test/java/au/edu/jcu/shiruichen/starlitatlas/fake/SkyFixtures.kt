package au.edu.jcu.shiruichen.starlitatlas.fake

import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyDailyDto
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyForecastDto
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyHourlyDto
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyUnitsDto
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import java.time.Instant
import java.time.ZoneId

object SkyFixtures {
    val now = Instant.parse("2026-11-26T04:00:00Z").toEpochMilli()

    fun response(
        city: SkyCity = SkyCity.SINGAPORE,
        at: Long = now,
        cloud: Int? = 25,
    ): SkyForecastDto {
        val zone = ZoneId.of(city.zone)
        val date = city.localDate(at)
        val midnight = date.atStartOfDay(zone).toEpochSecond()
        return SkyForecastDto(
            city.zone,
            SkyHourlyDto(
                (0..47).map { midnight + it * 3600L },
                List(48) { cloud },
                List(48) { 10 },
            ),
            SkyDailyDto(
                (0..1).map { date.plusDays(it.toLong()).atStartOfDay(zone).toEpochSecond() },
                (0..1).map { date.plusDays(it.toLong()).atTime(6, 0).atZone(zone).toEpochSecond() },
                (0..1).map {
                    date.plusDays(it.toLong()).atTime(18, 45).atZone(zone).toEpochSecond()
                },
            ),
            SkyUnitsDto("%", "%"),
        )
    }
}
