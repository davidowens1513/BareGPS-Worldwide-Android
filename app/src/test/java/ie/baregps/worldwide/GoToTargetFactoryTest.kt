package ie.baregps.worldwide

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

}
