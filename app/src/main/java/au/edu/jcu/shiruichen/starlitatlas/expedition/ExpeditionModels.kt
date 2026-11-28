package au.edu.jcu.shiruichen.starlitatlas.expedition

import java.time.*
import kotlin.math.*
import kotlinx.serialization.Serializable

/** A user-reviewed area; blur before persistence or transmission, never claim anonymity. */
@Serializable
data class Area(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val zone: String = "auto",
) {
    init {
        require(
            latitude.isFinite() &&
                latitude in -90.0..90.0 &&
                longitude.isFinite() &&
                longitude in -180.0..180.0
        )
        require(name.isNotBlank())
        require(zone == "auto" || runCatching { ZoneId.of(zone) }.isSuccess)
    }

    val key: String
        get() = "${round(latitude*10).toInt()}:${round(longitude*10).toInt()}:$zone"

    fun blurred() =
        copy(latitude = round(latitude * 10) / 10, longitude = round(longitude * 10) / 10)
}

@Serializable
data class AreaForecast(
    val area: Area,
    val date: String,
    val fetched: Long,
    val cloud: Int?,
    val rain: Int?,
    val sunset: Long?,
    val sunrise: Long?,
) {
    init {
        LocalDate.parse(date)
        ZoneId.of(area.zone)
        require(fetched > 0)
        require(cloud == null || cloud in 0..100)
        require(rain == null || rain in 0..100)
    }

    val score: Int?
        get() = observingScore(cloud, rain)

    fun tonight(now: Long) =
        date == Instant.ofEpochMilli(now).atZone(ZoneId.of(area.zone)).toLocalDate().toString()
}

/** App-designed educational heuristic, not a validated visibility, weather or safety model. */
fun observingScore(cloud: Int?, rain: Int?): Int? {
    if (cloud == null || rain == null || cloud !in 0..100 || rain !in 0..100) return null
    return (100 - cloud * .8 - rain * .2).roundToInt().coerceIn(0, 100)
}

@Serializable
data class Apod(
    val date: String,
    val title: String,
    val explanation: String,
    val url: String,
    @kotlinx.serialization.SerialName("media_type") val mediaType: String,
    val copyright: String? = null,
    val hdurl: String? = null,
    val credit: String? = null,
    val alt: String? = null,
) {
    val imageUrl: String?
        get() = hdurl?.takeIf { mediaType == "image" && it.startsWith("https://") }
}

@Serializable data class RecognitionAnswer(val pattern: String, val selected: String)

@Serializable
data class StarPattern(
    val id: String,
    val name: String,
    val points: List<Pair<Float, Float>>,
    val edges: List<Pair<Int, Int>>,
    val clue: String,
    val explanation: String,
)

// Original simplified pattern schematics; no official boundaries, scale, orientation or visibility
// claims.
val patterns =
    listOf(
        StarPattern(
            "orion",
            "Orion",
            listOf(
                .25f to .18f,
                .72f to .23f,
                .43f to .48f,
                .51f to .50f,
                .59f to .52f,
                .28f to .83f,
                .75f to .78f,
            ),
            listOf(0 to 1, 0 to 2, 1 to 4, 2 to 3, 3 to 4, 2 to 5, 4 to 6, 5 to 6),
            "Look for three close stars in a belt.",
            "The three-star belt is a useful clue for this simplified Orion pattern. Its stars are not all physically close together.",
        ),
        StarPattern(
            "cassiopeia",
            "Cassiopeia",
            listOf(.12f to .35f, .32f to .7f, .5f to .28f, .69f to .65f, .88f to .25f),
            listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4),
            "Find the zigzag of five main stars.",
            "Cassiopeia is often recognised by a W-like zigzag. A pattern may appear rotated as the sky changes.",
        ),
        StarPattern(
            "crux",
            "Crux",
            listOf(.49f to .12f, .47f to .85f, .2f to .43f, .79f to .46f, .60f to .64f),
            listOf(0 to 1, 2 to 3),
            "Two crossing lines have unequal lengths.",
            "Crux, the Southern Cross, has a long axis and a shorter crossbar. This drawing alone cannot tell you when it is visible.",
        ),
        StarPattern(
            "scorpius",
            "Scorpius",
            listOf(
                .17f to .18f,
                .30f to .25f,
                .43f to .36f,
                .51f to .49f,
                .58f to .65f,
                .72f to .78f,
                .85f to .71f,
                .86f to .54f,
            ),
            listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 7),
            "Follow a long curve to a hooked tail.",
            "Scorpius is often recognised by its curved body and hooked tail. Constellations are officially sky regions, not the connecting lines.",
        ),
    )

fun activeStreak(days: Set<LocalDate>, today: LocalDate): Int {
    var day = if (today in days) today else today.minusDays(1)
    var count = 0
    while (day in days) {
        count++
        day = day.minusDays(1)
    }
    return count
}

fun matchingTrails(selected: List<Pair<Int, Int>>, trails: List<List<Int>>): List<Int> =
    trails.indices.filter { index -> selected.all { (t, v) -> trails[index].getOrNull(t) == v } }
