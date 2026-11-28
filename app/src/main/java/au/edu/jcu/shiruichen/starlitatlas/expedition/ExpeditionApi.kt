package au.edu.jcu.shiruichen.starlitatlas.expedition

import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class GeoReply(val results: List<GeoPlace> = emptyList())

@Serializable
data class GeoPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "auto",
    val country: String = "",
    val admin1: String = "",
) {
    fun area() =
        Area(
                listOf(name, admin1, country)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString(", "),
                latitude,
                longitude,
                timezone,
            )
            .blurred()
}

interface GeoApi {
    @GET("v1/search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 5,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
    ): GeoReply
}

interface ApodApi {
    @GET("wp-json/wp/v2/apod-basic/")
    suspend fun today(
        @Query("api_key") key: String,
        @Query("per_page") perPage: Int = 1,
    ): List<Apod>
}

data class Journal(
    val recognition: List<RecognitionEntity> = emptyList(),
    val days: List<DailyEntity> = emptyList(),
    val badges: List<BadgeEntity> = emptyList(),
    val activeSeconds: Long = 0,
)
