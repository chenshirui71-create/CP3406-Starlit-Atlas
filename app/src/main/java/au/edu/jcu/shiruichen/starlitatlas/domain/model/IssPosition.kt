package au.edu.jcu.shiruichen.starlitatlas.domain.model

import kotlinx.serialization.Serializable

/** A provider-computed ISS position, not a measurement of the learner's location. */
@Serializable
data class IssPosition(
    val latitude: Double,
    val longitude: Double,
    val altitudeKm: Double,
    val timestampSeconds: Long
) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
        require(altitudeKm.isFinite() && altitudeKm > 0)
        require(timestampSeconds in 1..253402300799L)
    }

    val snapshotId: String get() = "$timestampSeconds:$latitude:$longitude"
}

enum class LatitudeRegion(val label: String) {
    NORTH("North of the equator"),
    SOUTH("South of the equator"),
    EQUATOR("On the equator")
}

object IssCoordinates {
    fun latitudeRegion(latitude: Double): LatitudeRegion {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        return when {
            latitude > 0 -> LatitudeRegion.NORTH
            latitude < 0 -> LatitudeRegion.SOUTH
            else -> LatitudeRegion.EQUATOR
        }
    }

    /** Equirectangular grid coordinates, not a terrain map or orbit prediction. */
    fun gridPoint(position: IssPosition): Pair<Float, Float> =
        ((position.longitude + 180) / 360).toFloat() to
            ((90 - position.latitude) / 180).toFloat()
}
