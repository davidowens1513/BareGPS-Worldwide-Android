package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HillExportFormatterTest {
    @Test
    fun filteredRowsKeepExpectedColumnOrderAndFormatting() {
        val row = HillExportFormatter.filteredRow(peak(), orderedCodes = listOf("MA", "HU"), logged = true)

        assertEquals(HillExportFormatter.filteredHeader.size, row.size)
        assertEquals("MV1", row[0])
        assertEquals("Test Hill", row[1])
        assertEquals("600.4", row[6])
        assertEquals("151.2", row[7])
        assertEquals("MA|HU", row[14])
        assertEquals("Marilyn|Hump", row[15])
        assertEquals("Yes", row.last())
    }

    @Test
    fun pdfLineIncludesAlternateNameRangeProminenceAndLoggedStatus() {
        val line = HillExportFormatter.filteredPdfLine(peak(), logged = true)

        assertTrue(line.contains("Test Hill (Alt)"))
        assertTrue(line.contains("Prom 151.2 m"))
        assertTrue(line.endsWith(" - Logged"))
    }

    private fun peak(): Peak = Peak(
        name = "Test Hill",
        mvIndex = "MV1",
        latitude = 53.0,
        longitude = -8.0,
        heightM = 600.4,
        prominenceM = 151.2,
        classification = "Raw",
        administrativeAreaName = "County",
        rangeName = "Range",
        regionalSubdivisionName = "Province",
        alternateHillName = "Alt",
        highpointAreaNames = "County",
        projectedEastingMeters = 200_000.0,
        projectedNorthingMeters = 250_000.0,
    )
}
