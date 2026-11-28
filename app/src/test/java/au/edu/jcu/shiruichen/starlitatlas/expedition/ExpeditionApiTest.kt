package au.edu.jcu.shiruichen.starlitatlas.expedition

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ExpeditionApiTest {
    private fun retrofit(server: MockWebServer) =
        Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }
                    .asConverterFactory("application/json".toMediaType())
            )
            .build()

    @Test
    fun searchUsesEncodedCityAndReturnsZone() = runTest {
        MockWebServer().use { s ->
            s.enqueue(
                MockResponse()
                    .setBody(
                        """{"results":[{"name":"New York","latitude":40.7,"longitude":-74.0,"timezone":"America/New_York","country":"United States"}]}"""
                    )
            )
            val result = retrofit(s).create(GeoApi::class.java).search("New York")
            assertEquals("America/New_York", result.results.single().area().zone)
            val request = s.takeRequest()
            assertEquals("New York", request.requestUrl!!.queryParameter("name"))
            assertEquals("5", request.requestUrl!!.queryParameter("count"))
        }
    }

    @Test
    fun apodIncludesKeyAndSupportsVideoWithoutInventingImage() = runTest {
        MockWebServer().use { s ->
            s.enqueue(
                MockResponse()
                    .setBody(
                        """[{"date":"2026-11-27","title":"Space","explanation":"A story","media_type":"video","url":"https://example.org/video","extra":"ignored"}]"""
                    )
            )
            val item = retrofit(s).create(ApodApi::class.java).today("test-key").single()
            assertEquals("video", item.mediaType)
            assertNull(item.copyright)
            val request = s.takeRequest()
            assertEquals("test-key", request.requestUrl!!.queryParameter("api_key"))
            assertEquals("1", request.requestUrl!!.queryParameter("per_page"))
            assertTrue(request.path!!.startsWith("/wp-json/wp/v2/apod-basic/"))
        }
    }

    @Test
    fun pictureResourceIsSeparateFromTheArticleUrl() {
        val item =
            Apod(
                "2026-11-27",
                "Space",
                "Explanation",
                "https://science.nasa.gov/story/",
                "image",
                hdurl = "https://assets.science.nasa.gov/picture.jpg",
            )
        assertEquals("https://assets.science.nasa.gov/picture.jpg", item.imageUrl)
        assertEquals("https://science.nasa.gov/story/", item.url)
        assertNull(item.copy(hdurl = null).imageUrl)
        assertNull(item.copy(mediaType = "iframe").imageUrl)
    }

    @Test
    fun nasaRateLimitRemainsAnError() = runTest {
        MockWebServer().use { s ->
            s.enqueue(MockResponse().setResponseCode(429))
            try {
                retrofit(s).create(ApodApi::class.java).today("test")
                fail("429 must not become a fake APOD")
            } catch (e: HttpException) {
                assertEquals(429, e.code())
            }
        }
    }
}
