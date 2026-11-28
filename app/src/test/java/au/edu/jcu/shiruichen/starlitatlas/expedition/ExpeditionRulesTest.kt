package au.edu.jcu.shiruichen.starlitatlas.expedition

import java.time.LocalDate
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ExpeditionRulesTest {
    @Test
    fun scoreWeightsAndUnknownValuesAreExplicit() {
        assertEquals(100, observingScore(0, 0))
        assertEquals(0, observingScore(100, 100))
        assertEquals(50, observingScore(50, 50))
        assertEquals(80, observingScore(0, 100))
        assertNull(observingScore(null, 0))
        assertNull(observingScore(0, null))
        assertNull(observingScore(-1, 50))
        assertNull(observingScore(0, 101))
    }

    @Test
    fun blurringIncludesNegativeCoordinatesAndStableRegionKeys() {
        val a = Area("A", -27.4698, 153.0251, "Australia/Brisbane").blurred()
        assertEquals(-27.5, a.latitude, 0.00001)
        assertEquals(153.0, a.longitude, 0.00001)
        assertEquals(
            a.key,
            Area("Different label", -27.48, 153.01, "Australia/Brisbane").blurred().key,
        )
        assertEquals(a, Json.decodeFromString<Area>(Json.encodeToString(a)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidCoordinatesAreRejected() {
        Area("Invalid", Double.NaN, 20.0)
    }

    @Test
    fun streakCrossesYearAndAllowsYesterdayButNotMissingDays() {
        val today = LocalDate.of(2027, 1, 2)
        val days = setOf(today.minusDays(1), today.minusDays(2), today.minusDays(3))
        assertEquals(3, activeStreak(days, today))
        assertEquals(0, activeStreak(setOf(today.minusDays(2)), today))
        assertEquals(0, activeStreak(setOf(today.plusDays(1)), today))
    }

    @Test
    fun syntheticCandidatesNarrowOnlyWithinTheGivenToySet() {
        val trails =
            listOf(
                listOf(1, 2, 4, 6),
                listOf(1, 2, 4, 7),
                listOf(1, 2, 5, 7),
                listOf(1, 3, 5, 6),
                listOf(2, 2, 4, 6),
            )
        assertEquals(listOf(0, 1, 2, 3), matchingTrails(listOf(0 to 1), trails))
        assertEquals(listOf(0, 1), matchingTrails(listOf(0 to 1, 1 to 2, 2 to 4), trails))
        assertEquals(listOf(0), matchingTrails(listOf(0 to 1, 1 to 2, 2 to 4, 3 to 6), trails))
        val coarse = trails.map { it.map { v -> v / 2 } }
        assertTrue(matchingTrails(listOf(0 to 0, 1 to 1, 2 to 2, 3 to 3), coarse).size >= 2)
    }

    @Test
    fun allPatternsHaveDistinctStableIdentitiesAndValidEdges() {
        assertEquals(4, patterns.size)
        assertEquals(4, patterns.map { it.id }.toSet().size)
        patterns.forEach { p ->
            assertTrue(p.clue.isNotBlank() && p.explanation.isNotBlank())
            assertTrue(p.edges.all { (a, b) -> a in p.points.indices && b in p.points.indices })
            assertTrue(p.points.all { it.first in 0f..1f && it.second in 0f..1f })
        }
    }

    @Test
    fun recognitionAnswersRoundTripForRestoration() {
        val rows = patterns.map { RecognitionAnswer(it.id, it.id) }
        assertEquals(
            rows,
            Json.decodeFromString<List<RecognitionAnswer>>(Json.encodeToString(rows)),
        )
    }
}
