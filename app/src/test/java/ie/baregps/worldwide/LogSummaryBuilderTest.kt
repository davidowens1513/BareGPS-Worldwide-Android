package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogSummaryBuilderTest {
    @Test
    fun classificationRowsIncludeHeadingsAndLoggedCounts() {
        val peaks = listOf(
            peak("1"),
            peak("2"),
            peak("3"),
        )
        val sections = listOf(
            ClassificationSection(
                title = "Irish Categories",
                options = listOf(
                    FilterOption("A", "Arderin (2)", count = 2),
                    FilterOption("V", "Vandeleur-Lynam (1)", count = 1),
                ),
            ),
        )
        val rows = LogSummaryBuilder.rows(
            schema = FilterSchema.Classification,
            peaks = peaks,
            loggedPeakIds = setOf("1", "3"),
            classificationSections = sections,
            heightBandOptions = emptyList(),
            classificationCodes = { peak -> if (peak.mvIndex == "3") setOf("V") else setOf("A") },
        )

        assertTrue(rows[0].isHeading)
        assertEquals("Irish Categories", rows[0].title)
        assertEquals(LogSummaryRowData("Arderin", loggedCount = 1, totalCount = 2), rows[1])
        assertEquals(LogSummaryRowData("Vandeleur-Lynam", loggedCount = 1, totalCount = 1), rows[2])
    }

    @Test
    fun classificationRowsIncludeTumpInBritishCategories() {
        val peaks = listOf(peak("1", prominenceM = 40.0))
        val sections = listOf(
            ClassificationSection(
                title = "British Categories",
                options = listOf(FilterOption("TU", "TuMP", count = 1)),
            ),
        )

        val rows = LogSummaryBuilder.rows(
            schema = FilterSchema.Classification,
            peaks = peaks,
            loggedPeakIds = setOf("1"),
            classificationSections = sections,
            heightBandOptions = emptyList(),
            classificationCodes = { setOf("TU") },
        )

        assertEquals("British Categories", rows[0].title)
        assertEquals(LogSummaryRowData("TuMP", loggedCount = 1, totalCount = 1), rows[1])
    }

    @Test
    fun heightRowsUseHeightBandPredicates() {
        val peaks = listOf(
            peak("1", heightM = 500.0),
            peak("2", heightM = 650.0),
            peak("3", heightM = 800.0),
        )
        val rows = LogSummaryBuilder.rows(
            schema = FilterSchema.Height,
            peaks = peaks,
            loggedPeakIds = setOf("2"),
            classificationSections = emptyList(),
            heightBandOptions = listOf(
                HeightBandOption("600", "600m+", includes = { it.heightM >= 600.0 }),
                HeightBandOption("750", "750m+", includes = { it.heightM >= 750.0 }),
            ),
            classificationCodes = { emptySet() },
        )

        assertEquals(LogSummaryRowData("600m+", loggedCount = 1, totalCount = 2), rows[0])
        assertEquals(LogSummaryRowData("750m+", loggedCount = 0, totalCount = 1), rows[1])
    }

    private fun peak(mvIndex: String, heightM: Double = 600.0, prominenceM: Double = 100.0): Peak =
        Peak(
            name = "Peak $mvIndex",
            mvIndex = mvIndex,
            latitude = 53.0,
            longitude = -8.0,
            heightM = heightM,
            prominenceM = prominenceM,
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
