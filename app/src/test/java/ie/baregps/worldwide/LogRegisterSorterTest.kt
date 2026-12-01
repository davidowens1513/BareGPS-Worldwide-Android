package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Test

class LogRegisterSorterTest {
    @Test
    fun blankQuerySortsAlphabeticallyByName() {
        val peaks = listOf(
            peak("Lower Logged", "1", 400.0),
            peak("Tall Unlogged", "2", 900.0),
            peak("Alpha Logged", "3", 400.0),
        )

        val sorted = LogRegisterSorter.sortedPeaks(peaks, query = "", loggedPeakIds = setOf("1", "3"))

        assertEquals(listOf("Alpha Logged", "Lower Logged", "Tall Unlogged"), sorted.map { it.name })
    }

    @Test
    fun searchQueryFiltersMatchesAndRanksNamePrefixesFirst() {
        val peaks = listOf(
            peak("Big Hill", "1", 300.0, rangeName = "Croghan Range"),
            peak("Bray Other", "2", 900.0),
            peak("Croghan Unlogged", "3", 800.0),
            peak("Little Croghan", "4", 450.0),
        )

        val sorted = LogRegisterSorter.sortedPeaks(peaks, query = "croghan", loggedPeakIds = setOf("1"))

        assertEquals(listOf("Croghan Unlogged", "Little Croghan", "Big Hill"), sorted.map { it.name })
    }

    private fun peak(name: String, mvIndex: String, heightM: Double, rangeName: String = ""): Peak = Peak(
        name = name,
        mvIndex = mvIndex,
        latitude = 53.0,
        longitude = -8.0,
        heightM = heightM,
        prominenceM = 100.0,
        classification = "",
        administrativeAreaName = "",
        rangeName = rangeName,
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )
}
