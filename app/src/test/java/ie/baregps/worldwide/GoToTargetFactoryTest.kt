package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class GoToTargetFactoryTest {
    @Test
    fun waypointTargetUsesWaypointNameSubtitleAndCoordinate() {
        val waypoint = SavedWaypoint("1", "Camp", 53.0, -8.0, 0L)

        val target = GoToTargetFactory.waypointTarget(waypoint, "Grid Ref: M 12345 67890")

        assertEquals("Camp", target.title)
        assertEquals("Grid Ref: M 12345 67890", target.subtitle)
        assertEquals(LatLng(53.0, -8.0), target.coordinate)
    }

    @Test
    fun selectedMapPointTargetUsesStandardTitleAndGridSubtitle() {
        val coordinate = LatLng(53.0, -8.0)

        val target = GoToTargetFactory.selectedMapPointTarget(coordinate, "M 12345 67890")

        assertEquals("Selected Map Point", target.title)
        assertEquals("Grid Ref: M 12345 67890", target.subtitle)
        assertEquals(coordinate, target.coordinate)
    }

    @Test
    fun peakTargetUsesHillNameElevationGridAndCoordinate() {
        val peak = Peak(
            name = "Galtymore",
            mvIndex = "mv1",
            latitude = 52.0,
            longitude = -8.0,
            heightM = 919.0,
            prominenceM = 200.0,
            classification = "",
            administrativeAreaName = "Tipperary",
            rangeName = "Galty Mountains",
            regionalSubdivisionName = "",
            alternateHillName = "",
            highpointAreaNames = "",
            projectedEastingMeters = 100.0,
            projectedNorthingMeters = 200.0,
        )

        val target = GoToTargetFactory.peakTarget(
            peak = peak,
            compactElevation = { "${it.toInt()}m" },
            gridReferenceText = { easting, northing -> "$easting/$northing" },
        )

        assertEquals("Galtymore", target.title)
        assertEquals("919m • Grid Ref: 100.0/200.0", target.subtitle)
        assertEquals(LatLng(52.0, -8.0), target.coordinate)
    }
}
