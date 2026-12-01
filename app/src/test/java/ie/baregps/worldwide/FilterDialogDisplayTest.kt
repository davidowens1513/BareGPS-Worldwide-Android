package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class FilterDialogDisplayTest {
    @Test
    fun countTextMentionsClassificationsForClassificationSchema() {
        assertEquals(
            "Your filter choices are remembered. Turn on one or more classifications to filter the map.\nHills currently visible on map: 42",
            FilterDialogDisplay.countText(FilterSchema.Classification, visibleHillCount = 42),
        )
    }

    @Test
    fun countTextMentionsHeightBandsForHeightSchema() {
        assertEquals(
            "Your filter choices are remembered. Turn on one or more height bands to filter the map.\nHills currently visible on map: 42",
            FilterDialogDisplay.countText(FilterSchema.Height, visibleHillCount = 42),
        )
    }

    @Test
    fun shareTextReportsCurrentFilteredCount() {
        assertEquals(
            "Currently selected: 42 hills. Share the current filtered list as PDF or CSV.",
            FilterDialogDisplay.shareText(visibleHillCount = 42),
        )
    }
}
