package au.edu.jcu.shiruichen.starlitatlas.data.remote

import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssCooldownException
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** No background polling. Successful snapshots are reused for 30 seconds in memory only. */
class NetworkIssRepository(private val api: IssApi, private val clock: MonotonicClock) :
    IssRepository {
    private val mutex = Mutex()
    @Volatile private var cached: IssPosition? = null
    private var fetchedAt: Long? = null
    private var requestedAt: Long? = null

    override fun cachedPosition(): IssPosition? = cached

    override suspend fun fetchPosition(): IssPosition =
        mutex.withLock {
            val now = clock.millis()
            val sample = cached
            val previousFetch = fetchedAt
            if (sample != null && previousFetch != null && now - previousFetch < CACHE_MS) {
                return@withLock sample
            }
            val previousRequest = requestedAt
            if (previousRequest != null && now - previousRequest < RETRY_MS) {
                throw IssCooldownException()
            }
            requestedAt = now
            val position = api.position().asModel()
            // A failed response never replaces a previously valid sample.
            cached = position
            fetchedAt = clock.millis()
            position
        }

    companion object {
        const val CACHE_MS = 30_000L
        const val RETRY_MS = 5_000L
    }
}
