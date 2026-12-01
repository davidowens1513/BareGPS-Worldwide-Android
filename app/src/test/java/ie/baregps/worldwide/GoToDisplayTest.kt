package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class GoToDisplayTest {
    @Test
    fun lineTitleUsesTargetTitleForNamedTargets() {
        val target = GoToTarget("Hill Name", "Grid Ref: A 12345 67890", LatLng(54.0, -8.0))

        assertEquals("Hill Name", GoToDisplay.lineTitle(target))
    }

    @Test
    fun lineTitleUsesGridReferenceForSelectedMapPoint() {
        val target = GoToTarget("Selected Map Point", "Grid Ref: A 12345 67890", LatLng(54.0, -8.0), showsMapMarker = true)

        assertEquals("A 12345 67890", GoToDisplay.lineTitle(target))
    }

    @Test
    fun lineDetailFallsBackToSubtitleWithoutLocation() {
        val target = GoToTarget("Target", "Grid Ref: A 12345 67890", LatLng(54.0, -8.0))

        assertEquals(
            "Grid Ref: A 12345 67890",
            GoToDisplay.lineDetail(
                current = null,
                target = target,
                distanceText = { "" },
                bearingText = { _, _, _, _ -> "" },
            ),
        )
    }

    @Test
    fun lineDetailFormatsDistanceAndBearingWithLocation() {
        val target = GoToTarget("Target", "Grid Ref: A 12345 67890", LatLng(54.0, -8.0))

        assertEquals(
            "111 km • 000°",
            GoToDisplay.lineDetail(
                current = GeoPoint(53.0, -8.0),
                target = target,
                distanceText = { "111 km" },
                bearingText = { _, _, _, _ -> "000°" },
            ),
        )
    }

    @Test
    fun lineDetailUsesSuppliedBearingFormatter() {
        val target = GoToTarget("Target", "Grid Ref: A 12345 67890", LatLng(53.0, -7.0))

        assertEquals(
            "67 km • 090°",
            GoToDisplay.lineDetail(
                current = GeoPoint(53.0, -8.0),
                target = target,
                distanceText = { "67 km" },
                bearingText = { _, _, _, _ -> "090°" },
            ),
        )
    }

    @Test
    fun pointPillTextIncludesGridReferenceDistanceAndBearing() {
        val target = GoToTarget("Selected Map Point", "Grid Ref: A 12345 67890", LatLng(53.0, -7.0), showsMapMarker = true)

        assertEquals(
            "A 12345 67890 67 km 090°",
            GoToDisplay.pointPillText(
                current = GeoPoint(53.0, -8.0),
                target = target,
                distanceText = { "67 km" },
                bearingText = { _, _, _, _ -> "090°" },
            ),
        )
    }

    @Test
    fun pointPillTextFallsBackToGridReferenceWithoutLocation() {
        val target = GoToTarget("Selected Map Point", "Grid Ref: A 12345 67890", LatLng(53.0, -7.0), showsMapMarker = true)

        assertEquals(
            "A 12345 67890",
            GoToDisplay.pointPillText(
                current = null,
                target = target,
                distanceText = { "" },
                bearingText = { _, _, _, _ -> "" },
            ),
        )
    }
}
