package ie.baregps.worldwide

import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MarkerZoomInstrumentedTest {
    private val factory = MarkerBitmapFactory({ it }, { it }, Color.BLUE, Color.YELLOW)

    @Test fun zoomedOutMarkersHaveExpectedSizeAndNoInternalLogo() {
        for ((zoom, size) in listOf(10.0 to 14, 8.0 to 11, 6.0 to 8)) {
            val peak = factory.peak(Color.RED, zoom = zoom)
            val start = factory.start(Color.RED, zoom = zoom)
            assertEquals(size, peak.width)
            assertEquals(size, peak.height)
            assertTrue(peak.sameAs(start))
            assertEquals(Color.RED, peak.getPixel(size / 2, size / 2))
            assertEquals(0, Color.alpha(peak.getPixel(0, 0)))
        }
    }

    @Test fun selectedDotsKeepYellowOutlineAndProviderColour() {
        val bitmap = factory.start(Color.RED, selected = true, zoom = 9.0)
        assertEquals(18, bitmap.width)
        assertEquals(Color.RED, bitmap.getPixel(9, 9))
        assertEquals(Color.YELLOW, bitmap.getPixel(9, 3))
    }

    @Test fun fullMarkersRetainTheirArtworkAtZoomEleven() {
        val peak = factory.peak(Color.RED, zoom = 11.0)
        val dot = factory.peak(Color.RED, zoom = 10.99)
        assertTrue(peak.width > dot.width)
        assertFalse(peak.sameAs(dot))
    }
}
