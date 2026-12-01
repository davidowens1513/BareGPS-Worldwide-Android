package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.roundToInt

class MarkerBitmapFactory(
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val blue: Int,
    private val selectionHaloYellow: Int,
) {
    private fun markerDp(value: Int): Int =
        (dp(value) * 0.9f).roundToInt().coerceAtLeast(1)

    fun peak(markerColor: Int, selected: Boolean = false, zoom: Double = 11.0): Bitmap {
        MarkerZoomPresentation.at(zoom).dotDiameterDp?.let { return dot(markerColor, it, selected) }
        return MapBitmaps.peakMarker(
            markerColor = markerColor,
            selected = selected,
            normalSize = markerDp(26),
            selectedSize = markerDp(35),
            selectedMarkerDiameter = markerDp(26),
            haloColor = selectionHaloYellow,
            haloFill = AppDrawables.withAlpha(selectionHaloYellow, 110),
            haloStrokeWidth = dpFloat(2f),
            haloInset = dpFloat(1f),
        )

    }

    fun start(markerColor: Int, selected: Boolean = false, zoom: Double = 11.0): Bitmap {
        MarkerZoomPresentation.at(zoom).dotDiameterDp?.let { return dot(markerColor, it, selected) }
        return MapBitmaps.startMarker(
            markerColor = markerColor,
            selected = selected,
            normalSize = markerDp(21),
            selectedSize = markerDp(30),
            selectedMarkerDiameter = markerDp(21),
            haloColor = selectionHaloYellow,
            haloFill = AppDrawables.withAlpha(selectionHaloYellow, 110),
            haloStrokeWidth = dpFloat(2f),
            haloInset = dpFloat(1f),
        )

    }

    private fun dot(color: Int, diameterDp: Int, selected: Boolean): Bitmap {
        val inset = dp(if (selected) 3 else 1)
        val diameter = dp(diameterDp)
        val size = diameter + inset * 2
        return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val centre = size / 2f
            canvas.drawCircle(centre, centre, diameter / 2f, paint)
            if (selected) {
                paint.color = selectionHaloYellow
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dpFloat(2f)
                canvas.drawCircle(centre, centre, diameter / 2f, paint)
            }
        }
    }

    fun currentLocation(directionDegrees: Double?): Bitmap =
        MapBitmaps.currentLocation(
            size = dp(31),
            blue = blue,
            haloFill = AppDrawables.withAlpha(blue, 55),
            directionDegrees = directionDegrees,
        )

    fun savedWaypoint(markerColor: Int): Bitmap =
        MapBitmaps.savedWaypoint(markerDp(21), markerColor)
}
