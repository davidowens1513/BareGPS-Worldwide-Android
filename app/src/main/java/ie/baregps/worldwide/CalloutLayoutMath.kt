package ie.baregps.worldwide

import kotlin.math.roundToInt

object CalloutLayoutMath {
    fun anchorY(screenHeightPx: Int): Int =
        (screenHeightPx / 3f).roundToInt()

    fun anchoredTopDp(screenHeightPx: Int, density: Float, markerOffsetPx: Int): Int =
        ((anchorY(screenHeightPx) + markerOffsetPx) / density).roundToInt()
}
