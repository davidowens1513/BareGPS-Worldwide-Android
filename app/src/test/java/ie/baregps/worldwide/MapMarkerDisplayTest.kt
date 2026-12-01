package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapMarkerDisplayTest {
    @Test
    fun peakPresentationUsesDefaultIconForUnloggedUnselectedHill() {
        val presentation = MapMarkerDisplay.peakPresentation(peak(), loggedPeakIds = emptySet(), selectedPeakId = null)

        assertEquals("Galtymore", presentation.title)
        assertEquals("919 m • Galty Mountains", presentation.snippet)
        assertEquals(PeakMarkerIconKind.Default, presentation.iconKind)
    }

    @Test
    fun peakPresentationUsesLoggedSelectedIconWhenBothApply() {
        val presentation = MapMarkerDisplay.peakPresentation(peak(), loggedPeakIds = setOf("mv1"), selectedPeakId = "mv1")

        assertEquals(PeakMarkerIconKind.SelectedLogged, presentation.iconKind)
    }

    @Test
    fun peakPresentationUsesSelectedDefaultIconForSelectedUnloggedHill() {
        val presentation = MapMarkerDisplay.peakPresentation(peak(), loggedPeakIds = emptySet(), selectedPeakId = "mv1")

        assertEquals(PeakMarkerIconKind.SelectedDefault, presentation.iconKind)
    }

    @Test
    fun peakPresentationUsesLoggedIconForLoggedUnselectedHill() {
        val presentation = MapMarkerDisplay.peakPresentation(peak(), loggedPeakIds = setOf("mv1"), selectedPeakId = "other")

        assertEquals(PeakMarkerIconKind.Logged, presentation.iconKind)
    }

    @Test
    fun startPresentationUsesProviderAndSelectionKey() {
        val start = start()

        val selected = MapMarkerDisplay.startPresentation(start, selectedStartPlaceKey = "key") { "key" }
        val unselected = MapMarkerDisplay.startPresentation(start, selectedStartPlaceKey = "other") { "key" }

        assertEquals("Trailhead", selected.title)
        assertEquals("MountainViews", selected.snippet)
        assertTrue(selected.selected)
        assertFalse(unselected.selected)
    }

    @Test
    fun currentLocationDirectionIsHiddenWhenLocationBearingIsUnavailable() {
        assertEquals(
            null,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = null, mapBearingDegrees = 120.0),
        )
    }

    @Test
    fun currentLocationDirectionOffsetsByMapBearingAndWrapsPositive() {
        assertEquals(
            330.0,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = 10.0, mapBearingDegrees = 40.0)!!,
            0.0,
        )
        assertEquals(
            20.0,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = 400.0, mapBearingDegrees = 20.0)!!,
            0.0,
        )
    }

    private fun peak(): Peak = Peak(
        name = "Galtymore",
        mvIndex = "mv1",
        latitude = 52.0,
        longitude = -8.0,
        heightM = 919.4,
        prominenceM = 200.0,
        classification = "",
        administrativeAreaName = "Tipperary",
        rangeName = "Galty Mountains",
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )

    private fun start(): StartPlace = StartPlace(
        startNumber = "S1",
        nameOnMap = "Trailhead",
        longName = "",
        gridReference = "",
        latitude = 52.0,
        longitude = -8.0,
        heightM = null,
        provider = StartPlaceProvider.MountainViews,
        status = "",
        parking = "",
        nearbyHills = "",
    )
}
