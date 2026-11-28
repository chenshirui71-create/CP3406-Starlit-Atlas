package au.edu.jcu.shiruichen.starlitatlas.data

import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheDao
import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheEntity
import au.edu.jcu.shiruichen.starlitatlas.data.remote.CachedSkyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyApi
import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyForecastDto
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.fake.SkyFixtures
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CachedSkyRepositoryTest {
    private var now = SkyFixtures.now
    private var tick = 0L
    private val dao = FakeCache()
    private val api = FakeApi()

    private fun repository() =
        CachedSkyRepository(api, dao, WallClock { now }, MonotonicClock { tick })

    @Test
    fun `fresh cache avoids requests and expires at fifteen minutes`() = runTest {
        val repository = repository()
        repository.load(SkyCity.SINGAPORE)
        now += CachedSkyRepository.FRESH_MS - 1
        tick += CachedSkyRepository.FRESH_MS - 1
        assertTrue(repository.load(SkyCity.SINGAPORE).fromCache)
        assertEquals(1, api.requests)
        now++
        tick++
        assertFalse(repository.load(SkyCity.SINGAPORE).fromCache)
        assertEquals(2, api.requests)
    }

    @Test
    fun `offline refresh returns labelled old forecast for same night`() = runTest {
        val repository = repository()
        repository.load(SkyCity.SINGAPORE)
        now += CachedSkyRepository.FRESH_MS
        tick += CachedSkyRepository.FRESH_MS
        api.offline = true
        val result = repository.load(SkyCity.SINGAPORE)
        assertTrue(result.fromCache && result.stale)
        assertNotNull(result.notice)
    }

    @Test
    fun `yesterdays forecast is not reused after local midnight`() = runTest {
        val repository = repository()
        repository.load(SkyCity.SINGAPORE)
        now += 14 * 60 * 60 * 1000L
        tick += 14 * 60 * 60 * 1000L
        api.offline = true
        try {
            repository.load(SkyCity.SINGAPORE)
            fail("Old-night cache must not be used")
        } catch (_: IOException) {}
    }

    @Test
    fun `city cache keys do not leak another citys forecast`() = runTest {
        val repository = repository()
        repository.load(SkyCity.SINGAPORE)
        val result = repository.load(SkyCity.BRISBANE)
        assertEquals(SkyCity.BRISBANE, result.forecast.city)
        assertEquals(2, dao.rows.size)
    }

    @Test
    fun `expired records are pruned on access and cache can be deleted`() = runTest {
        val repository = repository()
        repository.load(SkyCity.SINGAPORE)
        now += CachedSkyRepository.RETENTION_MS + 1
        tick += CachedSkyRepository.RETENTION_MS + 1
        repository.load(SkyCity.BRISBANE)
        assertFalse(dao.rows.containsKey(SkyCity.SINGAPORE.name))
        repository.clearCache()
        assertTrue(dao.rows.isEmpty())
    }

    @Test
    fun `corrupt cache payload is treated as a miss`() = runTest {
        dao.rows[SkyCity.SINGAPORE.name] = SkyCacheEntity(SkyCity.SINGAPORE.name, now, "not JSON")
        assertFalse(repository().load(SkyCity.SINGAPORE).fromCache)
    }

    @Test
    fun `unreadable cache does not block an online forecast`() = runTest {
        dao.failReads = true
        val result = repository().load(SkyCity.SINGAPORE)
        assertFalse(result.fromCache)
        assertNotNull(result.notice)
    }

    private class FakeCache : SkyCacheDao {
        override fun observeAll() =
            kotlinx.coroutines.flow.flowOf(rows.values.sortedByDescending { it.fetchedAtMillis })

        val rows = mutableMapOf<String, SkyCacheEntity>()

        override fun observeCount() = kotlinx.coroutines.flow.flowOf(rows.size)

        var failReads = false

        override suspend fun get(cityId: String): SkyCacheEntity? {
            if (failReads) throw IllegalStateException("Cache unavailable")
            return rows[cityId]
        }

        override suspend fun put(row: SkyCacheEntity) {
            rows[row.cityId] = row
        }

        override suspend fun prune(cutoff: Long) {
            rows.entries.removeAll { it.value.fetchedAtMillis < cutoff }
        }

        override suspend fun clear() {
            rows.clear()
        }
    }

    private inner class FakeApi : SkyApi {
        var requests = 0
        var offline = false

        override suspend fun forecast(
            latitude: Double,
            longitude: Double,
            timezone: String,
            hourly: String,
            daily: String,
            days: Int,
            timeformat: String,
        ): SkyForecastDto {
            requests++
            if (offline) throw IOException("Offline")
            val city = SkyCity.entries.first { it.zone == timezone }
            return SkyFixtures.response(city, now)
        }
    }
}
