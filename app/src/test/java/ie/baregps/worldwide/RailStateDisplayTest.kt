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
    fun recordingPresentationShowsRedDotOnlyWhileRecording() {
        assertFalse(RailStateDisplay.recordingPresentation(isRecording = false, blue = 10).redDot)
        assertTrue(RailStateDisplay.recordingPresentation(isRecording = true, blue = 10).redDot)
    }

    @Test
    fun cachePresentationDimsUnavailableCacheButton() {
        assertEquals(RailButtonPresentation(iconColor = 10), RailStateDisplay.cachePresentation(true, blue = 10, disabledGrey = 20))
        assertEquals(
            RailButtonPresentation(iconColor = 20, alpha = 0.72f),
            RailStateDisplay.cachePresentation(false, blue = 10, disabledGrey = 20),
        )
    }
}
