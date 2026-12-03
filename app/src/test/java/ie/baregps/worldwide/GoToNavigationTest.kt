package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class GoToNavigationTest {
    private val target = GoToTarget("Target", "Grid Ref: A 12345 67890", LatLng(53.0, -7.0))

    @Test
    fun presentationMatchesIosWaitingState() {
        val presentation = GoToNavigation.presentation(null, target, null) { "${it.toInt()} m" }

        assertEquals("Waiting for GPS…", presentation.distanceText)
        assertEquals("Waiting...", presentation.bearingText)
        assertEquals("Waiting...", presentation.headingText)
        assertEquals(0.0, presentation.targetRotationDegrees, 0.0)
        assertNull(presentation.northRotationDegrees)
    }

    @Test
    fun presentationUsesNumericBearingUntilHeadingArrives() {
        val presentation = GoToNavigation.presentation(GeoPoint(53.0, -8.0), target, null) { "67 km" }

        assertEquals("67 km", presentation.distanceText)
        assertEquals("90°", presentation.bearingText)
        assertEquals("Waiting...", presentation.headingText)
        assertEquals(90.0, presentation.targetRotationDegrees, 0.5)
    }

    @Test
    fun presentationExplainsWhenCompassHardwareIsUnavailable() {
        val presentation = GoToNavigation.presentation(
            current = GeoPoint(53.0, -8.0),
            target = target,
            headingDegrees = null,
            compassAvailable = false,
        ) { "67 km" }

        assertEquals("No Compass Detected", presentation.headingText)
        assertEquals(90.0, presentation.targetRotationDegrees, 0.5)
        assertNull(presentation.northRotationDegrees)
    }

    @Test
    fun presentationRotatesTargetAndNorthRelativeToDeviceHeading() {
        val presentation = GoToNavigation.presentation(GeoPoint(53.0, -8.0), target, 30.0) { "67 km" }

        assertEquals("90°", presentation.bearingText)
        assertEquals("30°", presentation.headingText)
        assertEquals(60.0, presentation.targetRotationDegrees, 0.5)
        assertEquals(-30.0, presentation.northRotationDegrees!!, 0.1)
    }

    @Test
    fun headingSmoothingCrossesNorthByShortestRoute() {
        assertEquals(0.8, GoToNavigation.smoothedHeading(359.0, 1.0, 0.9), 0.01)
    }
}
