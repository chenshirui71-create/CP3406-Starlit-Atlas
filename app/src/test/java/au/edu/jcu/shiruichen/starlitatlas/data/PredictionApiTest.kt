package au.edu.jcu.shiruichen.starlitatlas.data

import au.edu.jcu.shiruichen.starlitatlas.data.remote.*
import au.edu.jcu.shiruichen.starlitatlas.data.repository.MonotonicClock
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class PredictionApiTest {
    @Test
    fun `position list requests explicit timestamps and kilometers`() = runTest {
        val server = MockWebServer().apply { start() }
        try {
            val api =
                Retrofit.Builder()
                    .baseUrl(server.url("/v1/"))
                    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
                    .build()
                    .create(IssApi::class.java)
            server.enqueue(
                MockResponse()
                    .setBody(
                        """[{"id":25544,"latitude":10.0,"longitude":20.0,"altitude":408.0,"timestamp":1000,"units":"kilometers"}]"""
                    )
            )
            assertEquals(1000L, api.positions("400,1000,1600").single().asModel().timestampSeconds)
            val url = server.takeRequest(2, TimeUnit.SECONDS)!!.requestUrl!!
            assertEquals("/v1/satellites/25544/positions", url.encodedPath)
            assertEquals("400,1000,1600", url.queryParameter("timestamps"))
            assertEquals("kilometers", url.queryParameter("units"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `feed and challenge share a request spacing gate`() = runTest {
        val requested = mutableListOf<Long>()
        val raw =
            object : IssApi {
                override suspend fun position(units: String): IssPositionDto {
                    requested += testScheduler.currentTime
                    return IssPositionDto(25544, 0.0, 0.0, 408.0, 1000, units)
                }

                override suspend fun positions(
                    timestamps: String,
                    units: String,
                ): List<IssPositionDto> {
                    requested += testScheduler.currentTime
                    return emptyList()
                }
            }
        val gated = RateLimitedIssApi(raw, MonotonicClock { testScheduler.currentTime })
        gated.position()
        gated.positions("400,1000,1600")
        assertEquals(listOf(0L, 1250L), requested)
    }
}
