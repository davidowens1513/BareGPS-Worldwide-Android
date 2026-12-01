package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapExternalLinksTest {
    @Test
    fun mountainViewsSummitUrlUsesTrimmedSummitId() {
        assertEquals("https://mountainviews.ie/summit/123/", MapExternalLinks.mountainViewsSummitUrl(peak(" 123 ")))
    }

    @Test
    fun mountainViewsSummitUrlReturnsNullWithoutId() {
        assertNull(MapExternalLinks.mountainViewsSummitUrl(peak(" ")))
    }

    @Test
    fun mountainViewsStartUrlUsesStartNumberOnlyForMountainViewsProvider() {
        assertEquals(
            "https://mountainviews.ie/start/456",
            MapExternalLinks.mountainViewsStartUrl(start(" 456 ", StartPlaceProvider.MountainViews)),
        )
    }

    @Test
    fun mountainViewsStartUrlFallsBackToHomeForOtherProviders() {
        assertEquals(
            "https://mountainviews.ie",
            MapExternalLinks.mountainViewsStartUrl(start("456", StartPlaceProvider.Coillte)),
        )
    }

    @Test
    fun googleMapsDirectionsUrlUsesStartCoordinates() {
        assertEquals(
            "https://www.google.com/maps/dir/?api=1&destination=53.0,-8.0&travelmode=driving",
            MapExternalLinks.googleMapsDirectionsUrl(start("1", StartPlaceProvider.MountainViews)),
        )
    }

    private fun peak(mvIndex: String): Peak = Peak(
        name = "Hill",
        mvIndex = mvIndex,
        latitude = 53.0,
        longitude = -8.0,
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

    private fun start(
        startNumber: String,
        provider: StartPlaceProvider,
        latitude: Double = 53.0,
        longitude: Double = -8.0,
    ): StartPlace = StartPlace(
        startNumber = startNumber,
        nameOnMap = "Start",
        longName = "Start",
        gridReference = "",
        latitude = latitude,
        longitude = longitude,
        heightM = null,
        provider = provider,
        status = "",
        parking = "",
        nearbyHills = "",
    )
}
