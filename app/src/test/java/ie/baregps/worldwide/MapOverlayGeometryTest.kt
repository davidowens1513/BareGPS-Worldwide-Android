package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds

class MapOverlayGeometryTest {
    @Test
    fun boundsForCoordinatesReturnsNullWhenEmpty() {
        assertNull(MapOverlayGeometry.boundsForCoordinates(emptyList()))
    }

    @Test
    fun boundsForCoordinatesIncludesAllCoordinates() {
        val bounds = MapOverlayGeometry.boundsForCoordinates(
            listOf(
                LatLng(53.0, -8.0),
                LatLng(54.0, -7.0),
                LatLng(52.5, -6.5),
            ),
        )!!

        assertEquals(54.0, bounds.latitudeNorth, 0.0)
        assertEquals(52.5, bounds.latitudeSouth, 0.0)
        assertEquals(-6.5, bounds.longitudeEast, 0.0)
        assertEquals(-8.0, bounds.longitudeWest, 0.0)
    }

    @Test
    fun cachedAreaHatchSegmentsFillValidBounds() {
        val bounds = LatLngBounds.from(54.0, -6.0, 53.0, -7.0)

        val segments = MapOverlayGeometry.cachedAreaHatchSegments(bounds)

        assertTrue(segments.size > 10)
        assertTrue(segments.all { it.size == 2 })
        assertTrue(segments.flatten().all { it.latitude in 53.0..54.0 && it.longitude in -7.0..-6.0 })
    }

    @Test
    fun cachedAreaHatchSegmentsReturnsEmptyForZeroSpanBounds() {
        val bounds = LatLngBounds.from(53.0, -6.0, 53.0, -6.0)

        assertTrue(MapOverlayGeometry.cachedAreaHatchSegments(bounds).isEmpty())
    }

    @Test
    fun distanceFromPointToSegmentUsesPerpendicularWhenProjectionFallsInsideSegment() {
        val distance = MapOverlayGeometry.distanceFromPointToSegment(
            pointX = 5f,
            pointY = 3f,
            startX = 0f,
            startY = 0f,
            endX = 10f,
            endY = 0f,
        )

        assertEquals(3f, distance, 0.001f)
    }

    @Test
    fun distanceFromPointToSegmentClampsToSegmentEnds() {
        val distance = MapOverlayGeometry.distanceFromPointToSegment(
            pointX = 13f,
            pointY = 4f,
            startX = 0f,
            startY = 0f,
            endX = 10f,
            endY = 0f,
        )

        assertEquals(5f, distance, 0.001f)
    }
}
