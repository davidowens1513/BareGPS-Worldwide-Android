package ie.baregps.worldwide.core

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCoreTest {
    private val hill = Peak(
        name = "Carrauntoohil",
        mvIndex = "123",
        latitude = 51.9995,
        longitude = -9.7426,
        heightM = 1039.0,
        prominenceM = 1039.0,
        classification = "A",
        administrativeAreaName = "Kerry",
        rangeName = "MacGillycuddy's Reeks",
        regionalSubdivisionName = "Munster",
        alternateHillName = "Corran Tuathail",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )

    private val start = StartPlace(
        startNumber = "MV1",
        nameOnMap = "Cronin's Yard",
        longName = "Cronin's Yard",
        gridReference = "V 836 873",
        latitude = 52.024,
        longitude = -9.696,
        heightM = 140.0,
        provider = StartPlaceProvider.MountainViews,
        status = "",
        parking = "Parking",
        nearbyHills = "Carrauntoohil",
    )

    @Test
    fun returnsHillStartAndPlaceMatchesWithKindLabels() {
        val results = SearchCore.suggestions(
            rawQuery = "car",
            filteredPeaks = listOf(hill),
            startPlaces = listOf(start),
            places = listOf(PlaceSearchItem("Carlow", "Ceatharlach", "Carlow", GeoPoint(52.84, -6.93))),
            visibleProviders = setOf(StartPlaceProvider.MountainViews),
        )

        assertEquals(listOf(SearchResultKind.Place, SearchResultKind.Hill, SearchResultKind.Start), results.map { it.kind })
    }

    @Test
    fun excludesHiddenStartProviders() {
        val results = SearchCore.suggestions(
            rawQuery = "cronin",
            filteredPeaks = emptyList(),
            startPlaces = listOf(start),
            places = emptyList(),
            visibleProviders = emptySet(),
        )

        assertTrue(results.isEmpty())
    }

    @Test
    fun ignoresQueriesShorterThanTwoCharacters() {
        assertTrue(SearchCore.suggestions("c", listOf(hill), listOf(start), emptyList(), setOf(StartPlaceProvider.MountainViews)).isEmpty())
    }
}
