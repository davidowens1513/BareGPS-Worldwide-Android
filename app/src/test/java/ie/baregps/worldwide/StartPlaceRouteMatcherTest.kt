package ie.baregps.worldwide

import ie.baregps.worldwide.data.BareGpsData
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StartPlaceRouteMatcherTest {
    @Test
    fun sportIrelandCandidatesIncludeBareAndPrefixedIds() {
        assertEquals(
            setOf("sportireland-123", "123"),
            StartPlaceRouteMatcher.sportIrelandRouteIDCandidates("sportireland-123"),
        )
    }

    @Test
    fun mappedSportIrelandTrailBeatsDistanceFallback() {
        val start = start("S1", StartPlaceProvider.SportIreland, latitude = 53.0, longitude = -8.0)
        val mapped = trail("route-1", StartPlaceProvider.SportIreland, name = "Mapped", latitude = 54.0, longitude = -8.0)
        val nearby = trail("nearby", StartPlaceProvider.SportIreland, name = "Nearby", latitude = 53.0005, longitude = -8.0)
        val data = BareGpsData(
            peaks = emptyList(),
            startPlaces = listOf(start),
            trails = listOf(nearby, mapped),
            sportIrelandTrailIDByStartPlaceID = mapOf("S1" to "route-1"),
        )

        val result = StartPlaceRouteMatcher.providerTrailsForStart(start, data, minimumRouteLengthMeters = null)

        assertEquals(listOf("Mapped"), result.map { it.name })
    }

    @Test
    fun routeLengthFilterAllowsStartsWithNoRoutesAndFiltersShortRoutes() {
        val longRouteStart = start("L", StartPlaceProvider.Outscape)
        val shortRouteStart = start("S", StartPlaceProvider.Outscape)
        val noRouteStart = start("N", StartPlaceProvider.Outscape)
        val data = BareGpsData(
            peaks = emptyList(),
            startPlaces = listOf(longRouteStart, shortRouteStart, noRouteStart),
            trails = listOf(
                trail("L", StartPlaceProvider.Outscape, lengthMeters = 5_000.0),
                trail("S", StartPlaceProvider.Outscape, lengthMeters = 500.0),
            ),
        )

        assertTrue(StartPlaceRouteMatcher.startPlacePassesRouteLengthFilter(longRouteStart, data, 1_000.0))
        assertTrue(StartPlaceRouteMatcher.startPlacePassesRouteLengthFilter(noRouteStart, data, 1_000.0))
        assertEquals(false, StartPlaceRouteMatcher.startPlacePassesRouteLengthFilter(shortRouteStart, data, 1_000.0))
    }

    @Test
    fun coillteShortNameDropsStartAndFinishSuffixes() {
        val start = start("C", StartPlaceProvider.Coillte, longName = "Forest Loop (Start)")

        assertEquals("Forest Loop", StartPlaceRouteMatcher.shortDisplayName(start))
    }

    private fun start(
        id: String,
        provider: StartPlaceProvider,
        latitude: Double = 53.0,
        longitude: Double = -8.0,
        longName: String = "Start $id",
    ): StartPlace = StartPlace(
        startNumber = id,
        nameOnMap = "Start $id",
        longName = longName,
        gridReference = "",
        latitude = latitude,
        longitude = longitude,
        heightM = null,
        provider = provider,
        status = "",
        parking = "",
        nearbyHills = "",
    )

    private fun trail(
        id: String,
        provider: StartPlaceProvider,
        name: String = id,
        latitude: Double = 53.0,
        longitude: Double = -8.0,
        lengthMeters: Double? = null,
    ): TrailOverview = TrailOverview(
        id = id,
        name = name,
        provider = provider,
        lengthMeters = lengthMeters,
        ascentMeters = null,
        startLatitude = latitude,
        startLongitude = longitude,
        finishLatitude = null,
        finishLongitude = null,
    )

    @Suppress("unused")
    private fun peak(): Peak = Peak(
        name = "Hill",
        mvIndex = "1",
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
}
