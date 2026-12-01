package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherTargetDisplayTest {
    @Test
    fun titleUsesNearestPeakWithinFifteenKilometers() {
        val title = WeatherTargetDisplay.titleForCenter(
            center = GeoPoint(53.0, -8.0),
            peaks = listOf(peak("Nearby", 53.01, -8.0), peak("Far", 54.0, -8.0)),
            gridReference = "M 12345 67890",
        )

        assertEquals("Nearby", title)
    }

    @Test
    fun titleUsesGridReferenceWhenNoPeakIsNearby() {
        val title = WeatherTargetDisplay.titleForCenter(
            center = GeoPoint(53.0, -8.0),
            peaks = listOf(peak("Far", 54.0, -8.0)),
            gridReference = "M 12345 67890",
        )

        assertEquals("M 12345 67890", title)
    }

    @Test
    fun titleFallsBackToCoordinatesWhenGridReferenceIsUnavailable() {
        val title = WeatherTargetDisplay.titleForCenter(
            center = GeoPoint(53.0, -8.0),
            peaks = emptyList(),
            gridReference = "n/a",
        )

        assertEquals("53.00000, -8.00000", title)
    }

    private fun peak(name: String, latitude: Double, longitude: Double): Peak = Peak(
        name = name,
        mvIndex = name,
        latitude = latitude,
        longitude = longitude,
        heightM = 500.0,
        prominenceM = 100.0,
        classification = "",
        administrativeAreaName = "",
        rangeName = "",
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )
}
