package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class ScaleBarMathTest {
    @Test
    fun picksOneTwoFiveScaleSteps() {
        assertEquals(100.0, ScaleBarMath.niceScaleDistance(140.0), 0.0)
        assertEquals(200.0, ScaleBarMath.niceScaleDistance(240.0), 0.0)
        assertEquals(500.0, ScaleBarMath.niceScaleDistance(760.0), 0.0)
        assertEquals(1000.0, ScaleBarMath.niceScaleDistance(1200.0), 0.0)
    }

    @Test
    fun fallsBackForInvalidDistances() {
        assertEquals(100.0, ScaleBarMath.niceScaleDistance(0.0), 0.0)
        assertEquals(100.0, ScaleBarMath.niceScaleDistance(Double.NaN), 0.0)
    }
}
