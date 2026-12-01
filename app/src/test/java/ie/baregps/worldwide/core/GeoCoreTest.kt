package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoCoreTest {
    @Test
    fun distanceBetweenNearbyIrishPointsIsPlausible() {
        val start = GeoPoint(53.0, -8.0)
        val northAboutOneKm = GeoPoint(53.009, -8.0)

        assertEquals(1000.0, distanceMeters(start, northAboutOneKm), 12.0)
    }

    @Test
    fun bearingCardinalsAreStable() {
        val origin = GeoPoint(53.0, -8.0)

        assertEquals(0.0, bearingDegrees(origin, GeoPoint(54.0, -8.0)), 0.5)
        assertEquals(90.0, bearingDegrees(origin, GeoPoint(53.0, -7.0)), 0.5)
        assertEquals(180.0, bearingDegrees(origin, GeoPoint(52.0, -8.0)), 0.5)
        assertEquals(270.0, bearingDegrees(origin, GeoPoint(53.0, -9.0)), 0.5)
    }
}
