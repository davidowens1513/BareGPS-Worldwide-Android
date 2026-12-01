package ie.baregps.worldwide

import kotlin.math.abs

data class RailButtonPresentation(
    val iconColor: Int,
    val redDot: Boolean = false,
    val alpha: Float = 1.0f,
)

object RailStateDisplay {
    fun northPresentation(mapBearingDegrees: Double, blue: Int): RailButtonPresentation =
        RailButtonPresentation(
            iconColor = blue,
            redDot = abs(((mapBearingDegrees + 540.0) % 360.0) - 180.0) > 1.0,
        )

    fun recordingPresentation(isRecording: Boolean, blue: Int): RailButtonPresentation =
        RailButtonPresentation(iconColor = blue, redDot = isRecording)

    fun cachePresentation(canCacheCurrentLayer: Boolean, blue: Int, disabledGrey: Int): RailButtonPresentation =
        if (canCacheCurrentLayer) {
            RailButtonPresentation(iconColor = blue)
        } else {
            RailButtonPresentation(iconColor = disabledGrey, alpha = 0.72f)
        }
}
