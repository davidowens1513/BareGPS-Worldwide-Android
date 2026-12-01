package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchSuggestionBuilderTest {
    @Test
    fun startPlaceDisplayTitleTrimsDuplicateSecondarySuffixOnlyWhenNeeded() {
        val ordinarySecondary = start(longName = "Glendasan (Secondary)")
        val namedSecondary = start(longName = "Secondary Road (Secondary)")

        assertEquals("Glendasan (Secondary)", SearchSuggestionBuilder.startPlaceDisplayTitle(ordinarySecondary))
        assertEquals("Secondary Road", SearchSuggestionBuilder.startPlaceDisplayTitle(namedSecondary))
    }

    @Test
    fun suggestionsIncludeHillStartAndPlaceWithAndroidSubtitles() {
        val suggestions = SearchSuggestionBuilder.suggestions(
            rawQuery = "bray",
            filteredPeaks = listOf(peak(name = "Bray Head", heightM = 241.0, rangeName = "Wicklow")),
            startPlaces = listOf(start(nameOnMap = "Bray Head car park", provider = StartPlaceProvider.Coillte)),
            irelandPlaces = listOf(IrelandPlace("Bray", "", "Wicklow", 53.2, -6.1)),
            visibleStartPlaceProviders = setOf(StartPlaceProvider.Coillte),
            startPlacePassesRouteLengthFilter = { true },
            limit = 8,
        )

        assertEquals(listOf(SearchKind.Place, SearchKind.Hill, SearchKind.Start), suggestions.map { it.kind })
        assertEquals("Place • Wicklow", suggestions[0].subtitle)
        assertEquals("Hill • 241m • Wicklow", suggestions[1].subtitle)
        assertEquals("Start • Coillte", suggestions[2].subtitle)
    }

    @Test
    fun hillAndStartSelectionsUseCalloutZoomCappedByMaximumUsableZoom() {
        assertEquals(
            SearchSelectionPresentation(zoom = 13.4, opensCallout = true, clearsActiveCallout = false),
            SearchSelectionDisplay.presentation(SearchKind.Hill, maximumUsableZoom = 13.4),
        )
        assertEquals(
            SearchSelectionPresentation(zoom = 14.0, opensCallout = true, clearsActiveCallout = false),
            SearchSelectionDisplay.presentation(SearchKind.Start, maximumUsableZoom = 15.0),
        )
    }

    @Test
    fun placeSelectionClearsCalloutAndUsesPlaceZoomCappedByMaximumUsableZoom() {
        assertEquals(
            SearchSelectionPresentation(zoom = 12.2, opensCallout = false, clearsActiveCallout = true),
            SearchSelectionDisplay.presentation(SearchKind.Place, maximumUsableZoom = 12.2),
        )
        assertEquals(
            SearchSelectionPresentation(zoom = 13.0, opensCallout = false, clearsActiveCallout = true),
            SearchSelectionDisplay.presentation(SearchKind.Place, maximumUsableZoom = 15.0),
        )
    }

    private fun peak(
        name: String,
        heightM: Double,
        rangeName: String,
    ): Peak = Peak(
        name = name,
        mvIndex = "1",
        latitude = 53.1,
        longitude = -6.2,
        heightM = heightM,
        prominenceM = 30.0,
        classification = "",
        administrativeAreaName = "Wicklow",
        rangeName = rangeName,
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )

    private fun start(
        nameOnMap: String = "Bray start",
        longName: String = nameOnMap,
        provider: StartPlaceProvider = StartPlaceProvider.MountainViews,
    ): StartPlace = StartPlace(
        startNumber = "S1",
        nameOnMap = nameOnMap,
        longName = longName,
        gridReference = "",
        latitude = 53.1,
        longitude = -6.2,
        heightM = null,
        provider = provider,
        status = "",
        parking = "",
        nearbyHills = "",
    )
}
