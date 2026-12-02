package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailStateDisplayTest {
    @Test
    fun northPresentationShowsRedDotWhenMapIsNotNorthUp() {
        assertFalse(RailStateDisplay.northPresentation(mapBearingDegrees = 0.5, blue = 10).redDot)
        assertTrue(RailStateDisplay.northPresentation(mapBearingDegrees = 2.0, blue = 10).redDot)
        assertFalse(RailStateDisplay.northPresentation(mapBearingDegrees = 359.5, blue = 10).redDot)
    }

    @Test
    fun recordingPresentationUsesRedWhileRecordingAndBlueForUnsavedPoints() {
        val empty = RailStateDisplay.recordingPresentation(false, false, blue = 10, red = 20)
        val recording = RailStateDisplay.recordingPresentation(true, false, blue = 10, red = 20)
        val unsaved = RailStateDisplay.recordingPresentation(false, true, blue = 10, red = 20)

        assertFalse(empty.redDot)
        assertTrue(recording.redDot)
        assertEquals(20, recording.dotColor)
        assertTrue(unsaved.redDot)
        assertEquals(10, unsaved.dotColor)
    }

    @Test
    fun cachePresentationDimsUnavailableCacheButton() {
        assertEquals(
            RailButtonPresentation(iconColor = 10),
            RailStateDisplay.cachePresentation(true, false, blue = 10, disabledGrey = 20, green = 30),
        )
        assertEquals(
            RailButtonPresentation(iconColor = 10, redDot = true, dotColor = 30),
            RailStateDisplay.cachePresentation(true, true, blue = 10, disabledGrey = 20, green = 30),
        )
        assertEquals(
            RailButtonPresentation(iconColor = 20, alpha = 0.72f, enabled = false),
            RailStateDisplay.cachePresentation(false, true, blue = 10, disabledGrey = 20, green = 30),
        )
    }
}
