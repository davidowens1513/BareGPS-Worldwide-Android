package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class CalloutLayoutMathTest {
    @Test
    fun anchorYIsOneThirdOfScreenHeight() {
        assertEquals(300, CalloutLayoutMath.anchorY(900))
        assertEquals(267, CalloutLayoutMath.anchorY(800))
    }

    @Test
    fun anchoredTopDpIncludesMarkerOffsetAndDensity() {
        assertEquals(
            169,
            CalloutLayoutMath.anchoredTopDp(screenHeightPx = 900, density = 2.0f, markerOffsetPx = 38),
        )
    }
}
