package au.edu.jcu.shiruichen.starlitatlas.domain

import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssCoordinates
import au.edu.jcu.shiruichen.starlitatlas.domain.model.IssPosition
import au.edu.jcu.shiruichen.starlitatlas.domain.model.LatitudeRegion
import org.junit.Assert.*
import org.junit.Test

class IssCoordinatesTest {
    @Test
    fun `latitude sign determines region including tiny values`() {
        assertEquals(LatitudeRegion.NORTH, IssCoordinates.latitudeRegion(0.0000001))
        assertEquals(LatitudeRegion.SOUTH, IssCoordinates.latitudeRegion(-0.0000001))
        assertEquals(LatitudeRegion.EQUATOR, IssCoordinates.latitudeRegion(0.0))
        assertEquals(LatitudeRegion.EQUATOR, IssCoordinates.latitudeRegion(-0.0))
    }

    @Test
    fun `grid maps poles and date line without swapping axes`() {
        assertEquals(0f to 0f, IssCoordinates.gridPoint(IssPosition(90.0, -180.0, 400.0, 1)))
        assertEquals(1f to 1f, IssCoordinates.gridPoint(IssPosition(-90.0, 180.0, 400.0, 1)))
        assertEquals(0.5f to 0.5f, IssCoordinates.gridPoint(IssPosition(0.0, 0.0, 400.0, 1)))
    }

    @Test
    fun `missing and invalid values cannot masquerade as zero coordinates`() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, -90.01, 90.01).forEach { latitude ->
            assertThrows(IllegalArgumentException::class.java) {
                IssPosition(latitude, 0.0, 400.0, 1)
            }
        }
        assertThrows(IllegalArgumentException::class.java) { IssPosition(0.0, 181.0, 400.0, 1) }
        assertThrows(IllegalArgumentException::class.java) { IssPosition(0.0, 0.0, 0.0, 1) }
        assertThrows(IllegalArgumentException::class.java) { IssPosition(0.0, 0.0, 400.0, 0) }
    }
}
