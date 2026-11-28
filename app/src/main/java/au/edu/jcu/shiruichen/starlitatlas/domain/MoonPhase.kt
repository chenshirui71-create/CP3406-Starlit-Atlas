package au.edu.jcu.shiruichen.starlitatlas.domain

import java.time.Instant
import kotlin.math.floor

/** Educational mean-cycle approximation, not a precision ephemeris or a visibility model. */
object MoonPhase {
    const val SYNODIC_DAYS = 29.530588
    // NASA/GSFC table: new Moon, 24 January 2001 13:07 UT (minute precision).
    val REFERENCE: Instant = Instant.parse("2001-01-24T13:07:00Z")
    private val names =
        listOf(
            "New Moon",
            "Waxing crescent",
            "First quarter",
            "Waxing gibbous",
            "Full Moon",
            "Waning gibbous",
            "Third quarter",
            "Waning crescent",
        )

    fun fraction(at: Instant): Double {
        val days = (at.epochSecond - REFERENCE.epochSecond) / 86400.0
        return ((days % SYNODIC_DAYS + SYNODIC_DAYS) % SYNODIC_DAYS) / SYNODIC_DAYS
    }

    fun label(at: Instant): String = names[floor(fraction(at) * 8 + 0.5).toInt() % 8]
}
