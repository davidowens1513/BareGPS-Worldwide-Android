package ie.baregps.worldwide

import kotlin.math.abs

data class RailButtonPresentation(
    val iconColor: Int,
    val redDot: Boolean = false,
    val dotColor: Int? = null,
    val alpha: Float = 1.0f,
    val enabled: Boolean = true,
)

object RailStateDisplay {
    fun northPresentation(mapBearingDegrees: Double, blue: Int): RailButtonPresentation =
        RailButtonPresentation(
            iconColor = blue,
            redDot = abs(((mapBearingDegrees + 540.0) % 360.0) - 180.0) > 1.0,
        )

    fun recordingPresentation(
        isRecording: Boolean,
        hasTrackPoints: Boolean,
        blue: Int,
        red: Int,
    ): RailButtonPresentation =
        RailButtonPresentation(
            iconColor = blue,
            redDot = isRecording || hasTrackPoints,
            dotColor = when {
                isRecording -> red
                hasTrackPoints -> blue
                else -> null
            },
        )

    fun cachePresentation(
        canCacheCurrentLayer: Boolean,
        visibleAreaCovered: Boolean,
        blue: Int,
        disabledGrey: Int,
        green: Int,
    ): RailButtonPresentation =
        if (canCacheCurrentLayer) {
            RailButtonPresentation(
                iconColor = blue,
                redDot = visibleAreaCovered,
                dotColor = green.takeIf { visibleAreaCovered },
            )
        } else {
            RailButtonPresentation(iconColor = disabledGrey, alpha = 0.72f, enabled = false)
        }
}
