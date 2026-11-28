package au.edu.jcu.shiruichen.starlitatlas.data.remote

import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface IssApi {
    @GET("satellites/25544")
    suspend fun position(@Query("units") units: String = "kilometers"): IssPositionDto

    @GET("satellites/25544/positions")
    suspend fun positions(
        @Query("timestamps") timestamps: String,
        @Query("units") units: String = "kilometers",
    ): List<IssPositionDto>
}

@Serializable
data class IssPositionDto(
    val id: Int,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val timestamp: Long,
    val units: String,
) {
    fun asModel(): IssPosition {
        require(id == 25544 && units == "kilometers") { "Unexpected satellite or units." }
        return IssPosition(latitude, longitude, altitude, timestamp)
    }
}
