package ie.baregps.worldwide

import org.junit.Assert.assertTrue
import org.junit.Test

class RailLayoutDisplayTest {
    @Test
    fun standardScreenKeepsRightRailAboveBottomControls() {
        val heightDp = 760f
        val count = 10

        val spec = RailLayoutDisplay.layoutSpec(heightDp = heightDp, compactUiScale = 1.0f, count = count)

        assertTrue(spec.topDp >= 138)
        assertTrue(spec.spacingDp >= 42)
        assertTrue(RailLayoutDisplay.bottomEdgeDp(spec, count) <= heightDp.toInt() - 118)
    }

    @Test
    fun compactScaleKeepsRailUsableOnShortScreens() {
        val count = 10

        val spec = RailLayoutDisplay.layoutSpec(heightDp = 592f, compactUiScale = 0.86f, count = count)

        assertTrue(spec.topDp >= 138)
        assertTrue(spec.spacingDp in 42..54)
        assertTrue(RailLayoutDisplay.bottomEdgeDp(spec, count) <= (592f / 0.86f).toInt() - 118)
    }
}
