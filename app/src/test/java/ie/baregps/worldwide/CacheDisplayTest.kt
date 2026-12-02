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
    fun cachingActionTitlesMatchIosState() {
        assertEquals("Save Visible Area for Offline Use", CacheDisplay.actionTitle("OpenTopo"))
        assertEquals("Offline Save Unavailable", CacheDisplay.actionTitle("OpenBareMap"))
        assertEquals("Downloading…", CacheDisplay.actionTitle("Satellite", isDownloading = true))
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
    fun cachedAreaDetailOnlyAddsFailureMessageForFailedAreas() {
        val bounds = org.maplibre.android.geometry.LatLngBounds.from(54.0, -6.0, 53.0, -7.0)
        val ready = CachedOfflineArea("ready", "Ready", CacheDetailLevel.Standard, bounds, CachedAreaStatus.Ready, 10L, "OpenTopo • 1/1 tiles", null)
        val failed = CachedOfflineArea("failed", "Failed", CacheDetailLevel.Standard, bounds, CachedAreaStatus.Failed, 10L, "No network connection.", null)

        assertEquals("Standard • Ready • 10 B", CacheDisplay.areaDetailText(ready) { "$it B" })
        assertEquals("Standard • Failed • 10 B\nNo network connection.", CacheDisplay.areaDetailText(failed) { "$it B" })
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
