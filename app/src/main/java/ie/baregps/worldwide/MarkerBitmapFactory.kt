package ie.baregps.worldwide

import android.graphics.Bitmap
import kotlin.math.roundToInt

class MarkerBitmapFactory(
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    private fun markerDp(value: Int): Int =
        (dp(value) * 0.9f).roundToInt().coerceAtLeast(1)

    fun currentLocation(directionDegrees: Double?): Bitmap =
        MapBitmaps.currentLocation(
            size = dp(31),
            blue = blue,
            haloFill = AppDrawables.withAlpha(blue, 55),
            directionDegrees = directionDegrees,
        )

    fun savedWaypoint(markerColor: Int): Bitmap =
        MapBitmaps.savedWaypoint(markerDp(21), markerColor)

    fun goToTarget(markerColor: Int): Bitmap =
        MapBitmaps.goToTarget(dp(28), markerColor)
}
