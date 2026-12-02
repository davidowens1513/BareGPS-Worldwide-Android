package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RasterTileDownloadResultTest {
    @Test
    fun distinguishesCompletePartialAndFailedDownloads() {
        val complete = RasterTileDownloadResult(total = 10, failures = 0, bytes = 100)
        val partial = RasterTileDownloadResult(total = 10, failures = 2, bytes = 80)
        val failed = RasterTileDownloadResult(total = 10, failures = 10, bytes = 0)

        assertFalse(complete.failed)
        assertFalse(complete.partial)
        assertFalse(partial.failed)
        assertTrue(partial.partial)
        assertTrue(failed.failed)
        assertFalse(failed.partial)
    }
}
