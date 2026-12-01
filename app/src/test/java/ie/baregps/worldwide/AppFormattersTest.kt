package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailCoordinate
import ie.baregps.worldwide.data.TrailOverview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppFormattersTest {
    @Test
    fun durationUsesMinutesThenHours() {
        assertEquals("59:59", AppFormatters.duration(3_599_000L))
        assertEquals("01:00", AppFormatters.duration(3_600_000L))
        assertEquals("02:07", AppFormatters.duration(7_620_000L))
    }

    @Test
    fun distanceAndRecordingAscentSwitchToKilometresAtOneThousandMetres() {
        assertEquals("999 m", AppFormatters.distance(999.0))
        assertEquals("1.0 km", AppFormatters.distance(1000.0))
        assertEquals("1.2 km", AppFormatters.recordingAscent(1200.0))
    }

    @Test
    fun scaleDistanceUsesIntegerKilometresWherePossible() {
        assertEquals("500 m", AppFormatters.scaleDistance(500.0))
        assertEquals("1 km", AppFormatters.scaleDistance(1000.0))
        assertEquals("1.5 km", AppFormatters.scaleDistance(1500.0))
        assertEquals("12 km", AppFormatters.scaleDistance(12_000.0))
    }

    @Test
    fun routeDetailCombinesProviderMetricsAndMappedState() {
        val trail = TrailOverview(
            id = "t1",
            name = "Loop",
            provider = StartPlaceProvider.SportIreland,
            lengthMeters = 2500.0,
            ascentMeters = 120.0,
            startLatitude = null,
            startLongitude = null,
            finishLatitude = null,
            finishLongitude = null,
            coordinateSegments = listOf(listOf(TrailCoordinate(53.0, -8.0), TrailCoordinate(53.1, -8.1))),
        )

        assertEquals("Sport Ireland • 2.5km, 120m↑ • mapped route", AppFormatters.routeDetail(trail))
    }

    @Test
    fun alternateHillNameIsHiddenWhenItDuplicatesMainName() {
        val peak = peak(name = "Knocknarea Mountain", alternateHillName = "Knocknarea")

        assertNull(AppFormatters.alternateHillNameForDisplay(peak))
        assertEquals("Benbulben", AppFormatters.alternateHillNameForDisplay(peak(alternateHillName = "Benbulben")))
    }

    private fun peak(name: String = "Main Hill", alternateHillName: String): Peak =
        Peak(
            name = name,
            mvIndex = "1",
            latitude = 53.0,
            longitude = -8.0,
            heightM = 500.0,
            prominenceM = 100.0,
            classification = "A",
            administrativeAreaName = "County",
            rangeName = "Range",
            regionalSubdivisionName = "Region",
            alternateHillName = alternateHillName,
            highpointAreaNames = "",
            projectedEastingMeters = null,
            projectedNorthingMeters = null,
        )
}
