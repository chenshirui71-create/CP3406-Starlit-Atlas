package au.edu.jcu.shiruichen.starlitatlas.data.remote

import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * One shared gate for feed and challenge requests; the provider allows roughly 1 request/second.
 */
class RateLimitedIssApi(private val delegate: IssApi, private val clock: MonotonicClock) : IssApi {
    private val mutex = Mutex()
    private var lastRequest: Long? = null

    private suspend fun <T> request(block: suspend () -> T): T =
        mutex.withLock {
            val previous = lastRequest
            if (previous != null) {
                val remaining = 1250 - (clock.millis() - previous)
                if (remaining > 0) delay(remaining)
            }
            lastRequest = clock.millis()
            block()
        }

    override suspend fun position(units: String): IssPositionDto = request {
        delegate.position(units)
    }

    override suspend fun positions(timestamps: String, units: String): List<IssPositionDto> =
        request {
            delegate.positions(timestamps, units)
        }
}
