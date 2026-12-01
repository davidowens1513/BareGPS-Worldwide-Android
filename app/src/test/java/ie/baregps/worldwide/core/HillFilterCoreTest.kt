package ie.baregps.worldwide.core

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HillFilterCoreTest {
    @Test
    fun derivesCoreMountainClassifications() {
        val peak = peak(height = 920.0, prominence = 650.0)

        val codes = HillFilterCore.classificationCodes(peak)

        assertTrue("Arderin", "A" in codes)
        assertTrue("Vandeleur-Lynam", "VL" in codes)
        assertTrue("Furth", "F" in codes)
        assertTrue("Hewitt", "HEW" in codes)
        assertTrue("Marilyn", "MA" in codes)
        assertTrue("Hump", "HU" in codes)
        assertTrue("TuMP", "TU" in codes)
        assertTrue("P500", "P500" in codes)
        assertTrue("P600", "P600" in codes)
    }

    @Test
    fun distinguishesArderinBegFromArderinByProminence() {
        val arderinBeg = peak(height = 550.0, prominence = 20.0)

        val codes = HillFilterCore.classificationCodes(arderinBeg)

        assertTrue("AB" in codes)
        assertFalse("A" in codes)
    }

    @Test
    fun appliesSpecialListMemberships() {
        val peak = peak(mvIndex = "42", height = 300.0, prominence = 20.0, classification = "Munster", highpointAreaNames = "Kerry")

        val codes = HillFilterCore.classificationCodes(
            peak,
            highestHundredIds = setOf("42"),
            localHundredPeakIds = setOf("42"),
            rangeHighpointIds = setOf("42"),
            provinceTopFiftyIds = setOf("42"),
        )

        assertTrue("HH" in codes)
        assertTrue("L100" in codes)
        assertTrue("RHP" in codes)
        assertTrue("PT50_MUNSTER" in codes)
        assertTrue("COH" in codes)
    }

    @Test
    fun fallsBackToOtherWhenNoClassificationMatches() {
        assertEquals(setOf("OTHER"), HillFilterCore.classificationCodes(peak(height = 50.0, prominence = 5.0)))
    }

    @Test
    fun tumpOnlyHillDoesNotFallBackToOther() {
        val codes = HillFilterCore.classificationCodes(peak(height = 300.0, prominence = 40.0))

        assertTrue("TU" in codes)
        assertFalse("OTHER" in codes)
    }

    @Test
    fun heightBandFilteringUsesExpectedBoundaries() {
        val peaks = listOf(
            peak(mvIndex = "low", height = 99.9),
            peak(mvIndex = "hundred", height = 100.0),
            peak(mvIndex = "five", height = 500.0),
            peak(mvIndex = "six", height = 600.0),
        )

        assertEquals(listOf("low"), HillFilterCore.filterByHeightBands(peaks, setOf("0_100")).map { it.mvIndex })
        assertEquals(listOf("hundred"), HillFilterCore.filterByHeightBands(peaks, setOf("100_200")).map { it.mvIndex })
        assertEquals(listOf("five"), HillFilterCore.filterByHeightBands(peaks, setOf("500_600")).map { it.mvIndex })
        assertEquals(listOf("six"), HillFilterCore.filterByHeightBands(peaks, setOf("600_plus")).map { it.mvIndex })
    }

    private fun peak(
        mvIndex: String = "1",
        height: Double = 500.0,
        prominence: Double = 30.0,
        classification: String = "",
        highpointAreaNames: String = "",
    ) = Peak(
        name = "Peak $mvIndex",
        mvIndex = mvIndex,
        latitude = 53.0,
        longitude = -8.0,
        heightM = height,
        prominenceM = prominence,
        classification = classification,
        administrativeAreaName = "",
        rangeName = "",
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = highpointAreaNames,
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )
}
