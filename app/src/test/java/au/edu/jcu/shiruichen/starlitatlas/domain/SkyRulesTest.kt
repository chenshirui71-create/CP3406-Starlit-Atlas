package au.edu.jcu.shiruichen.starlitatlas.domain

import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.fake.SkyFixtures
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class SkyRulesTest {
    @Test
    fun `both city windows use twelve local hours across midnight`() {
        SkyCity.entries.forEach { city ->
            val forecast = SkyFixtures.response(city).asModel(city, SkyFixtures.now)
            val zone = ZoneId.of(city.zone)
            assertEquals(12, forecast.hours.size)
            assertEquals(
                18,
                Instant.ofEpochSecond(forecast.hours.first().timestampSeconds).atZone(zone).hour,
            )
            assertEquals(
                5,
                Instant.ofEpochSecond(forecast.hours.last().timestampSeconds).atZone(zone).hour,
            )
            assertEquals(
                forecast.planningDate,
                Instant.ofEpochSecond(forecast.sunsetSeconds!!)
                    .atZone(zone)
                    .toLocalDate()
                    .toString(),
            )
            assertEquals(
                city.localDate(SkyFixtures.now).plusDays(1),
                Instant.ofEpochSecond(forecast.sunriseSeconds!!).atZone(zone).toLocalDate(),
            )
        }
    }

    @Test
    fun `cloud summary checks both sides of each threshold`() {
        val city = SkyCity.SINGAPORE
        mapOf(25 to "Mostly clear", 26 to "Mixed cloud", 60 to "Mixed cloud", 61 to "Cloudy")
            .forEach { (cloud, text) ->
                assertTrue(
                    SkyFixtures.response(cloud = cloud)
                        .asModel(city, SkyFixtures.now)
                        .cloudSummary
                        .startsWith(text)
                )
            }
    }

    @Test
    fun `missing cloud is unknown rather than clear`() {
        val forecast =
            SkyFixtures.response(cloud = null).asModel(SkyCity.SINGAPORE, SkyFixtures.now)
        assertNull(forecast.averageCloud)
        assertEquals("Cloud forecast incomplete", forecast.cloudSummary)
    }

    @Test
    fun `partial window is not presented as a full night average`() {
        val forecast = SkyFixtures.response().asModel(SkyCity.SINGAPORE, SkyFixtures.now)
        val partial = forecast.copy(hours = forecast.hours.dropLast(1))
        assertNull(partial.averageCloud)
        assertNull(partial.maximumRain)
    }

    @Test
    fun `invalid percentages and misaligned arrays are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            SkyFixtures.response(cloud = 101).asModel(SkyCity.SINGAPORE, SkyFixtures.now)
        }
        val dto = SkyFixtures.response()
        assertThrows(IllegalArgumentException::class.java) {
            dto.copy(hourly = dto.hourly.copy(cloud = listOf(10)))
                .asModel(SkyCity.SINGAPORE, SkyFixtures.now)
        }
    }

    @Test
    fun `city clocks can have different calendar days at the same instant`() {
        val time = Instant.parse("2026-11-26T15:00:00Z").toEpochMilli()
        assertEquals("2026-11-26", SkyCity.SINGAPORE.localDate(time).toString())
        assertEquals("2026-11-27", SkyCity.BRISBANE.localDate(time).toString())
    }

    @Test
    fun `mean moon cycle handles reference half cycle and earlier dates`() {
        assertEquals("New Moon", MoonPhase.label(MoonPhase.REFERENCE))
        val half = MoonPhase.REFERENCE.plusSeconds((MoonPhase.SYNODIC_DAYS * 86400 / 2).toLong())
        assertEquals("Full Moon", MoonPhase.label(half))
        val before = MoonPhase.fraction(MoonPhase.REFERENCE.minusSeconds(86400))
        assertTrue(before in 0.0..1.0)
        assertTrue(before > 0.9)
    }
}
