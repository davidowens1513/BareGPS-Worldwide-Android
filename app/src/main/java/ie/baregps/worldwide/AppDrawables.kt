package ie.baregps.worldwide

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import kotlin.math.roundToInt

object AppDrawables {
    fun roundedRect(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
    }

    fun borderRect(color: Int, border: Int, width: Float, radius: Float) = GradientDrawable().apply {
        setColor(color)
        setStroke(width.roundToInt(), border)
        cornerRadius = radius
    }

    fun swatchBackground(color: Int, selected: Boolean, selectedStrokePx: Int, normalStrokePx: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(if (selected) selectedStrokePx else normalStrokePx, if (selected) Color.BLACK else Color.rgb(210, 210, 214))
    }

    fun ovalButtonBackground(strokePx: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.argb(238, 255, 255, 255))
        setStroke(strokePx, Color.rgb(184, 184, 188))
    }

    fun attributionButtonBackground(strokePx: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.argb(238, 255, 255, 255))
        setStroke(strokePx, Color.rgb(128, 128, 134))
    }

    fun ovalColor(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
