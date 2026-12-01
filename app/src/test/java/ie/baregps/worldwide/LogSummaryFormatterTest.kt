package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LogSummaryFormatterTest {
    @Test
    fun rowTextFormatsCountsAndPercent() {
        Locale.setDefault(Locale.US)

        assertEquals(
            "Arderin           25  100  25%",
            LogSummaryFormatter.rowText(LogSummaryRowData("Arderin", loggedCount = 25, totalCount = 100)),
        )
    }

    @Test
    fun rowTextUsesZeroPercentForEmptyRows() {
        Locale.setDefault(Locale.US)

        assertEquals(
            "Other              0    0   0%",
            LogSummaryFormatter.rowText(LogSummaryRowData("Other", loggedCount = 0, totalCount = 0)),
        )
    }

    @Test
    fun rowTextKeepsLongTitlesWithinCompactColumn() {
        Locale.setDefault(Locale.US)

        assertEquals(
            "County Tops: I…    5   32  16%",
            LogSummaryFormatter.rowText(LogSummaryRowData("County Tops: Ireland", loggedCount = 5, totalCount = 32)),
        )
    }

    @Test
    fun summaryTextUsesHeightHeadingForHeightSchema() {
        val text = LogSummaryFormatter.summaryText(
            FilterSchema.Height,
            listOf(LogSummaryRowData("600m+", loggedCount = 2, totalCount = 3)),
        )

        assertTrue(text.contains("Height Bands"))
        assertTrue(text.contains("600m+"))
    }

    @Test
    fun summaryTextUsesCategoryHeadingsForClassificationSchema() {
        val text = LogSummaryFormatter.summaryText(
            FilterSchema.Classification,
            listOf(
                LogSummaryFormatter.heading("Irish Categories"),
                LogSummaryRowData("Other", loggedCount = 1, totalCount = 2),
                LogSummaryFormatter.heading("British Categories"),
                LogSummaryRowData("Furth", loggedCount = 3, totalCount = 4),
                LogSummaryFormatter.heading("Other Categories"),
                LogSummaryRowData("P500", loggedCount = 5, totalCount = 6),
            ),
        )

        assertTrue(text.contains("Irish Categories"))
        assertTrue(text.contains("British Categories"))
        assertTrue(text.contains("Other Categories"))
        assertTrue(text.indexOf("Irish Categories") < text.indexOf("Other"))
        assertTrue(text.indexOf("British Categories") < text.indexOf("Furth"))
        assertTrue(text.indexOf("Other Categories") < text.indexOf("P500"))
    }
}
