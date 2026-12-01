package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HillFilterEvaluatorTest {
    @Test
    fun filteredPeaksUsesLocalHundredMembership() {
        val evaluator = HillFilterEvaluator(
            peaks = listOf(peak("local"), peak("other")),
            highestHundredIds = emptySet(),
            localHundredPeakIds = setOf("local"),
            rangeHighpointIds = emptySet(),
            provinceTopFiftyIds = emptySet(),
        )
        val state = HillFilterState().apply { toggleClassification("L100") }

        assertEquals(listOf("local"), evaluator.filteredPeaks(state).map { it.mvIndex })
    }

    @Test
    fun filteredPeaksUsesHeightSchema() {
        val evaluator = HillFilterEvaluator(
            peaks = listOf(peak("low", heightM = 500.0), peak("high", heightM = 650.0)),
            highestHundredIds = emptySet(),
            localHundredPeakIds = emptySet(),
            rangeHighpointIds = emptySet(),
            provinceTopFiftyIds = emptySet(),
        )
        val state = HillFilterState().apply { toggleHeightBand("600_plus") }

        assertEquals(listOf("high"), evaluator.filteredPeaks(state).map { it.mvIndex })
    }

    @Test
    fun filterOptionsExposeSpecialClassificationMemberships() {
        val evaluator = HillFilterEvaluator(
            peaks = listOf(peak("range")),
            highestHundredIds = emptySet(),
            localHundredPeakIds = emptySet(),
            rangeHighpointIds = setOf("range"),
            provinceTopFiftyIds = emptySet(),
        )

        assertTrue(evaluator.filterOptions().any { it.code == "RHP" && it.count == 1 })
    }

    private fun peak(mvIndex: String, heightM: Double = 400.0): Peak =
        Peak(
            name = "Peak $mvIndex",
            mvIndex = mvIndex,
            latitude = 53.0,
            longitude = -8.0,
            heightM = heightM,
            prominenceM = 30.0,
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
