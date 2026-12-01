package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Test

class HillFilterOptionsTest {
    @Test
    fun keepsIosClassificationOrderAndSections() {
        val options = listOf(
            FilterOption("A", "Arderin (Ard)", 2),
            FilterOption("OTHER", "Other", 1),
            FilterOption("F", "Furth", 1),
            FilterOption("TU", "TuMP", 1),
            FilterOption("P500", "P500", 1),
        )

        val sections = HillFilterOptions.classificationSections(options)

        assertEquals(listOf("Irish Categories", "British Categories", "Other Categories"), sections.map { it.title })
        assertEquals(listOf("A", "OTHER"), sections[0].options.map { it.code })
        assertEquals(listOf("F", "TU"), sections[1].options.map { it.code })
        assertEquals(listOf("P500"), sections[2].options.map { it.code })
    }

    @Test
    fun classificationOptionsExposeTump() {
        val options = HillFilterOptions.classificationOptions(
            peaks = listOf(peak(height = 301.0, prominence = 31.0)),
            localHundredPeakIds = emptySet(),
            classificationCodes = { setOf("TU") },
        )

        assertEquals(listOf("L100", "TU"), options.map { it.code })
        assertEquals("TuMP", options.first { it.code == "TU" }.title)
        assertEquals(1, options.first { it.code == "TU" }.count)
    }

    @Test
    fun includesNearestHundredEvenWhenCountIsZero() {
        val options = HillFilterOptions.classificationOptions(
            peaks = emptyList(),
            localHundredPeakIds = emptySet(),
            classificationCodes = { emptySet() },
        )

        assertEquals(listOf("L100"), options.map { it.code })
        assertEquals(0, options.first().count)
    }

    @Test
    fun countsHeightBands() {
        val options = HillFilterOptions.heightBandOptions(listOf(peak(height = 75.0), peak(height = 625.0)))

        assertEquals(listOf("600_plus", "0_100"), options.map { it.id })
        assertEquals(listOf(1, 1), options.map { it.count })
    }

    private fun peak(height: Double, prominence: Double = 0.0): Peak =
        Peak(
            name = "Peak",
            mvIndex = height.toString(),
            latitude = 53.0,
            longitude = -8.0,
            heightM = height,
            prominenceM = prominence,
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
