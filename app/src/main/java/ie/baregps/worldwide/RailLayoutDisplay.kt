package ie.baregps.worldwide

import kotlin.math.roundToInt

data class RailLayoutSpec(
    val topDp: Int,
    val spacingDp: Int,
    val buttonDp: Int,
)

object RailLayoutDisplay {
    fun layoutSpec(
        heightDp: Float,
        compactUiScale: Float,
        count: Int,
        buttonDp: Int = 44,
        preferredTop: Int = 236,
        minimumTop: Int = 138,
        preferredSpacing: Int = 54,
        minimumSpacing: Int = 42,
        bottomReserve: Int = 118,
    ): RailLayoutSpec {
        val itemCount = count.coerceAtLeast(1)
        val logicalHeight = heightDp / compactUiScale.coerceAtLeast(0.1f)
        val preferredEnd = preferredTop + (itemCount - 1) * preferredSpacing + buttonDp
        val maxEnd = (logicalHeight - bottomReserve).roundToInt().coerceAtLeast(minimumTop + buttonDp)
        val top = if (preferredEnd <= maxEnd) {
            preferredTop
        } else {
            (maxEnd - ((itemCount - 1) * minimumSpacing + buttonDp)).coerceIn(minimumTop, preferredTop)
        }
        val spacing = if (itemCount <= 1) {
            preferredSpacing
        } else {
            ((maxEnd - top - buttonDp).toFloat() / (itemCount - 1))
                .roundToInt()
                .coerceIn(minimumSpacing, preferredSpacing)
        }
        return RailLayoutSpec(topDp = top, spacingDp = spacing, buttonDp = buttonDp)
    }

    fun bottomEdgeDp(spec: RailLayoutSpec, count: Int): Int =
        spec.topDp + (count.coerceAtLeast(1) - 1) * spec.spacingDp + spec.buttonDp
}
