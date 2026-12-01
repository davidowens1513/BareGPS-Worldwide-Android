package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CacheDisplayTest {
    @Test
    fun layerAvailabilityMatchesAppCachePolicy() {
        assertTrue(CacheDisplay.canCacheLayer("OpenTopo"))
        assertTrue(CacheDisplay.canCacheLayer("Satellite"))
        assertFalse(CacheDisplay.canCacheLayer("OpenBareMap"))
        assertFalse(CacheDisplay.canCacheLayer("OpenStreetMap"))
    }

    @Test
    fun cacheDetailZoomRangesMatchIosDefaults() {
        assertEquals(8.0, CacheDetailLevel.Light.minZoom, 0.0)
        assertEquals(12.0, CacheDetailLevel.Light.maxZoom, 0.0)
        assertEquals(8.0, CacheDetailLevel.Standard.minZoom, 0.0)
        assertEquals(14.0, CacheDetailLevel.Standard.maxZoom, 0.0)
        assertEquals(8.0, CacheDetailLevel.Deep.minZoom, 0.0)
        assertEquals(16.0, CacheDetailLevel.Deep.maxZoom, 0.0)
    }

    @Test
    fun progressTextReportsPercentAndBytes() {
        val text = CacheDisplay.progressText(completed = 3, expected = 4, bytes = 2048L) { "${it}b" }

        assertEquals("3 of 4 tiles cached (75%) • 2048b", text)
    }

    @Test
    fun failureMessagesAreNormalisedForCommonCases() {
        assertEquals("No network connection.", CacheDisplay.normalizedFailureMessage("device offline"))
        assertEquals("Download timed out.", CacheDisplay.normalizedFailureMessage("request timed out"))
        assertEquals("Not enough storage space.", CacheDisplay.normalizedFailureMessage("disk full"))
        assertEquals("Download was cancelled.", CacheDisplay.normalizedFailureMessage("cancelled"))
        assertEquals("Offline download failed.", CacheDisplay.normalizedFailureMessage(" "))
    }
}
