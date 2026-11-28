package au.edu.jcu.shiruichen.starlitatlas.data.remote

import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheDao
import au.edu.jcu.shiruichen.starlitatlas.data.local.SkyCacheEntity
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import au.edu.jcu.shiruichen.starlitatlas.data.repository.SkyRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.WallClock
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyForecast
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyLoad
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CachedSkyRepository(
    private val api: SkyApi,
    private val cache: SkyCacheDao,
    private val wall: WallClock,
    private val monotonic: MonotonicClock,
) : SkyRepository {
    private val mutex = Mutex()
    private val requestedAt = mutableMapOf<SkyCity, Long>()

    override suspend fun load(city: SkyCity): SkyLoad =
        mutex.withLock {
            val now = wall.millis()
            var cacheReadFailed = false
            val row =
                try {
                    cache.prune(now - RETENTION_MS)
                    cache.get(city.name)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    cacheReadFailed = true
                    null
                }
            val saved =
                try {
                    row?.let { Json.decodeFromString<SkyForecast>(it.payload) }
                } catch (_: Exception) {
                    null
                }
            val age = if (saved == null) Long.MAX_VALUE else now - saved.fetchedAtMillis
            val usable =
                saved?.takeIf { it.city == city && age in 0..RETENTION_MS && it.isForTonight(now) }
            if (usable != null && age < FRESH_MS)
                return@withLock SkyLoad(usable, fromCache = true, stale = false)
            try {
                val previous = requestedAt[city]
                val tick = monotonic.millis()
                require(previous == null || tick - previous >= RETRY_MS) {
                    "Wait five seconds before retrying."
                }
                requestedAt[city] = tick
                val response = api.forecast(city.latitude, city.longitude, city.zone)
                val receivedAt = wall.millis()
                val forecast = response.asModel(city, receivedAt)
                var notice: String? =
                    if (cacheReadFailed)
                        "Cache could not be read; this forecast was fetched online."
                    else null
                try {
                    cache.put(SkyCacheEntity(city.name, receivedAt, Json.encodeToString(forecast)))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    notice = "Forecast loaded, but it could not be saved for offline use."
                }
                SkyLoad(forecast, fromCache = false, stale = false, notice = notice)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (usable != null)
                    SkyLoad(
                        usable,
                        fromCache = true,
                        stale = true,
                        notice = "Refresh failed. Showing an older cached forecast for tonight.",
                    )
                else throw error
            }
        }

    override suspend fun clearCache() =
        mutex.withLock {
            cache.clear()
            // Preserve request throttling even if a user repeatedly clears the cache.
        }

    companion object {
        const val FRESH_MS = 15 * 60 * 1000L
        const val RETENTION_MS = 24 * 60 * 60 * 1000L
        const val RETRY_MS = 5_000L
    }
}
