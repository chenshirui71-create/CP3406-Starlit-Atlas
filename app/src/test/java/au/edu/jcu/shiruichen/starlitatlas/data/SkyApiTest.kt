package au.edu.jcu.shiruichen.starlitatlas.data

import au.edu.jcu.shiruichen.starlitatlas.data.remote.SkyApi
import au.edu.jcu.shiruichen.starlitatlas.domain.model.SkyCity
import au.edu.jcu.shiruichen.starlitatlas.fake.SkyFixtures
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class SkyApiTest {
    @Test
    fun `request uses city area UTC timestamps and two forecast days`() = runTest {
        val server = MockWebServer().apply { start() }
        try {
            val api =
                Retrofit.Builder()
                    .baseUrl(server.url("/"))
                    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
                    .build()
                    .create(SkyApi::class.java)
            server.enqueue(MockResponse().setBody(Json.encodeToString(SkyFixtures.response())))
            val city = SkyCity.SINGAPORE
            val dto = api.forecast(city.latitude, city.longitude, city.zone)
            assertEquals(12, dto.asModel(city, SkyFixtures.now).hours.size)
            val url = server.takeRequest(2, TimeUnit.SECONDS)!!.requestUrl!!
            assertEquals("/v1/forecast", url.encodedPath)
            assertEquals("1.3", url.queryParameter("latitude"))
            assertEquals("103.8", url.queryParameter("longitude"))
            assertEquals("Asia/Singapore", url.queryParameter("timezone"))
            assertEquals("unixtime", url.queryParameter("timeformat"))
            assertEquals("2", url.queryParameter("forecast_days"))
            assertEquals("cloud_cover,precipitation_probability", url.queryParameter("hourly"))
        } finally {
            server.shutdown()
        }
    }
}
