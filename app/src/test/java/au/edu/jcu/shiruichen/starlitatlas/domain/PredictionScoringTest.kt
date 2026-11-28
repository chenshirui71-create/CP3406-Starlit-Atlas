package au.edu.jcu.shiruichen.starlitatlas.domain

import au.edu.jcu.shiruichen.starlitatlas.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class PredictionScoringTest {
    @Test
    fun `same ground point has zero error and full practice points`() {
        assertEquals(
            0.0,
            PredictionScoring.errorKm(GeoGuess(0.0, 0.0), GeoGuess(0.0, 0.0)),
            0.000001,
        )
        assertEquals(100, PredictionScoring.points(0.0))
    }

    @Test
    fun `date line uses short great circle path`() {
        assertEquals(
            222.39,
            PredictionScoring.errorKm(GeoGuess(0.0, 179.0), GeoGuess(0.0, -179.0)),
            0.1,
        )
    }

    @Test
    fun `opposite points remain finite and poles do not depend on longitude`() {
        assertEquals(
            Math.PI * 6371,
            PredictionScoring.errorKm(GeoGuess(0.0, 0.0), GeoGuess(0.0, 180.0)),
            0.001,
        )
        assertEquals(
            0.0,
            PredictionScoring.errorKm(GeoGuess(90.0, 0.0), GeoGuess(90.0, 180.0)),
            0.001,
        )
    }

    @Test
    fun `point boundaries and limits follow documented rule`() {
        assertEquals(100, PredictionScoring.points(49.99))
        assertEquals(99, PredictionScoring.points(50.0))
        assertEquals(0, PredictionScoring.points(10000.0))
        assertEquals(0, PredictionScoring.points(Double.MAX_VALUE))
        assertThrows(IllegalArgumentException::class.java) { PredictionScoring.points(-1.0) }
        assertThrows(IllegalArgumentException::class.java) { PredictionScoring.points(Double.NaN) }
    }

    @Test
    fun `invalid manual coordinates are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { GeoGuess(Double.NaN, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { GeoGuess(91.0, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { GeoGuess(0.0, -181.0) }
    }
}
