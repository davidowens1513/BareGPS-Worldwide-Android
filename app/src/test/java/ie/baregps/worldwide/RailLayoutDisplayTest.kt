package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class RailLayoutDisplayTest {
    @Test
    fun eightButtonRailMatchesIOSBottomAnchors() {
        assertEquals(
            listOf(450, 396, 342, 274, 220, 152, 98, 44),
            RailLayoutDisplay.bottomMarginsDp(count = 8),
        )
    }

    @Test
    fun singleButtonUsesRecenterBottomAnchor() {
        assertEquals(listOf(44), RailLayoutDisplay.bottomMarginsDp(count = 1))
    }
}
