package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSelectionStateTest {
    @Test
    fun defaultsMatchExistingAppDefaults() {
        val state = AppSelectionState()

        assertEquals(CacheDetailLevel.Standard, state.cacheDetailLevel)
        assertEquals(TrackRecordingQuality.Standard, state.trackRecordingQuality)
        assertEquals(FilterSchema.Classification, state.summarySchema)
    }
}
