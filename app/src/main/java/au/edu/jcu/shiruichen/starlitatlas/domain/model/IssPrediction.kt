package au.edu.jcu.shiruichen.starlitatlas.domain.model

import kotlin.math.*
import kotlinx.serialization.Serializable

@Serializable
data class GeoGuess(val latitude: Double, val longitude: Double) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
    }
}

@Serializable
data class PredictionRound(
    val id: String,
    val earlier: IssPosition,
    val current: IssPosition,
    val target: IssPosition,
    val historyRevision: Long = 0,
) {
    init {
        require(id.isNotBlank())
        require(historyRevision >= 0)
        require(current.timestampSeconds - earlier.timestampSeconds == 600L)
        require(target.timestampSeconds - current.timestampSeconds == 600L)
    }
}

object PredictionScoring {
    /** Spherical Earth approximation; distance between subpoints, not distance through space. */
    fun errorKm(guess: GeoGuess, target: GeoGuess): Double {
        val lat1 = Math.toRadians(guess.latitude)
        val lat2 = Math.toRadians(target.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(target.longitude - guess.longitude)
        val a =
            (sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)).coerceIn(0.0, 1.0)
        return 6371.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    /** A transparent practice rule, not scientific accuracy or mastery. */
    fun points(errorKm: Double): Int {
        require(errorKm.isFinite() && errorKm >= 0)
        return (100 - (errorKm / 100).coerceAtMost(100.0).roundToInt()).coerceIn(0, 100)
    }
}

data class PredictionSummary(
    val attempts: Int = 0,
    val averageErrorKm: Double? = null,
    val bestScore: Int? = null,
)

data class PredictionAttempt(
    val sessionId: String,
    val completedAt: Long,
    val sourceTimeSeconds: Long,
    val targetTimeSeconds: Long,
    val startLatitude: Double,
    val startLongitude: Double,
    val guessLatitude: Double,
    val guessLongitude: Double,
    val targetLatitude: Double,
    val targetLongitude: Double,
    val errorKm: Double,
    val score: Int,
)
