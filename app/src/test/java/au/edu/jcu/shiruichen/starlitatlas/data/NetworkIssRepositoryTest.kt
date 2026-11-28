package au.edu.jcu.shiruichen.starlitatlas.data

import au.edu.jcu.shiruichen.starlitatlas.data.remote.IssApi
import au.edu.jcu.shiruichen.starlitatlas.data.remote.NetworkIssRepository
import au.edu.jcu.shiruichen.starlitatlas.data.repository.IssCooldownException
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class NetworkIssRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: NetworkIssRepository
    private var time = 0L

    @Before
    fun setup() {
        server = MockWebServer().apply { start() }
        val api =
            Retrofit.Builder()
                .baseUrl(server.url("/v1/"))
                .addConverterFactory(
                    Json { ignoreUnknownKeys = true }
                        .asConverterFactory("application/json".toMediaType())
                )
                .build()
                .create(IssApi::class.java)
        repository = NetworkIssRepository(api, MonotonicClock { time })
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `decodes provider sample and explicitly requests kilometers`() = runTest {
        server.enqueue(sample())
        val position = repository.fetchPosition()
        assertEquals(-24.5, position.latitude, 0.0)
        assertEquals(17.6, position.longitude, 0.0)
        assertEquals(408.0, position.altitudeKm, 0.0)
        assertEquals(
            "/v1/satellites/25544?units=kilometers",
            server.takeRequest(2, TimeUnit.SECONDS)?.path,
        )
    }

    @Test
    fun `cache expires exactly at thirty seconds`() = runTest {
        server.enqueue(sample())
        repository.fetchPosition()
        time = 29_999
        repository.fetchPosition()
        assertEquals(1, server.requestCount)
        server.enqueue(sample(200))
        time = 30_000
        assertEquals(200L, repository.fetchPosition().timestampSeconds)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `failed request has a five second retry cooldown`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        expectFailure<HttpException> { repository.fetchPosition() }
        time = 4_999
        expectFailure<IssCooldownException> { repository.fetchPosition() }
        assertEquals(1, server.requestCount)
        server.enqueue(sample())
        time = 5_000
        assertEquals(100L, repository.fetchPosition().timestampSeconds)
    }

    @Test
    fun `failed refresh preserves the earlier snapshot`() = runTest {
        server.enqueue(sample())
        val previous = repository.fetchPosition()
        time = 30_000
        server.enqueue(MockResponse().setResponseCode(503))
        expectFailure<HttpException> { repository.fetchPosition() }
        assertEquals(previous, repository.cachedPosition())
    }

    @Test
    fun `missing latitude is an error instead of a zero value`() = runTest {
        server.enqueue(
            MockResponse()
                .setBody(
                    """{"id":25544,"longitude":17.6,"altitude":408.0,"timestamp":100,"units":"kilometers"}"""
                )
        )
        expectFailure<SerializationException> { repository.fetchPosition() }
        assertNull(repository.cachedPosition())
    }

    @Test
    fun `unexpected units are rejected`() = runTest {
        server.enqueue(
            MockResponse()
                .setBody(
                    """{"id":25544,"latitude":0.0,"longitude":17.6,"altitude":253.0,"timestamp":100,"units":"miles"}"""
                )
        )
        expectFailure<IllegalArgumentException> { repository.fetchPosition() }
        assertNull(repository.cachedPosition())
    }

    private fun sample(timestamp: Long = 100) =
        MockResponse()
            .setHeader("Content-Type", "application/json")
            .setBody(
                """{"id":25544,"latitude":-24.5,"longitude":17.6,"altitude":408.0,"timestamp":$timestamp,"units":"kilometers","extra_field":"ignored"}"""
            )

    private suspend inline fun <reified T : Throwable> expectFailure(block: () -> Unit) {
        try {
            block()
            fail("Expected ${T::class.java.simpleName}")
        } catch (error: Throwable) {
            if (error !is T) throw error
        }
    }
}
