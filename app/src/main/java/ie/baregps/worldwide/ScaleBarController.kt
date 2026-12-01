package ie.baregps.worldwide

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import org.maplibre.android.maps.MapLibreMap

class ScaleBarController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val distanceMeters: (Double, Double, Double, Double) -> Double,
) {
    private lateinit var label: TextView
    private lateinit var line: View
    private val scaleGrey = Color.rgb(88, 88, 94)

    fun createView(): LinearLayout {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(1), dp(8), dp(2))
            background = null
        }
        label = TextView(context).apply {
            textSize = 9.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(scaleGrey)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        line = ScaleBarLineView(context, dpFloat, scaleGrey)
        container.addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        container.addView(line, LinearLayout.LayoutParams(dp(BASE_WIDTH_DP), dp(6)).apply { topMargin = dp(1) })
        return container
    }

    fun update(map: MapLibreMap?, width: Int, height: Int) {
        if (!::label.isInitialized || !::line.isInitialized) return
        val mapLibre = map ?: return
        val centerY = (height / 2f).coerceAtLeast(1f)
        val baseWidthPx = dp(BASE_WIDTH_DP).toFloat()
        val left = mapLibre.projection.fromScreenLocation(PointF(width / 2f - baseWidthPx / 2f, centerY))
        val right = mapLibre.projection.fromScreenLocation(PointF(width / 2f + baseWidthPx / 2f, centerY))
        val metersAcross = distanceMeters(left.latitude, left.longitude, right.latitude, right.longitude)
        val niceMeters = ScaleBarMath.niceScaleDistance(metersAcross)
        val lineWidth = MapOverlayDisplay.scaleBarWidthPx(
            baseWidthPx = baseWidthPx,
            niceMeters = niceMeters,
            metersAcrossBaseWidth = metersAcross,
            minimumWidthPx = dp(58),
            maximumWidthPx = dp(BASE_WIDTH_DP),
        )
        label.text = AppFormatters.scaleDistance(niceMeters)
        val params = line.layoutParams as LinearLayout.LayoutParams
        params.width = lineWidth
        line.layoutParams = params
        line.requestLayout()
        line.invalidate()
    }

    private class ScaleBarLineView(
        context: Context,
        private val dpFloat: (Float) -> Float,
        private val scaleGrey: Int,
    ) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val half = width / 2f
            paint.style = Paint.Style.FILL
            paint.color = scaleGrey
            canvas.drawRect(0f, 0f, half, height.toFloat(), paint)
            paint.color = Color.WHITE
            canvas.drawRect(half, 0f, width.toFloat(), height.toFloat(), paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dpFloat(1f)
            paint.color = scaleGrey
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        }
    }

    private companion object {
        private const val BASE_WIDTH_DP = 147
    }
}
