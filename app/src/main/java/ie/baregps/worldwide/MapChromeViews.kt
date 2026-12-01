package ie.baregps.worldwide

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.TextView

class FocusCrosshairView(
    context: Context,
    private val dp: (Float) -> Float,
) : View(context) {
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = dp(1.2f)
        color = Color.argb(205, 0, 0, 0)
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = dp(3f)
        color = Color.argb(185, 255, 255, 255)
    }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cX = width / 2f
        val cY = height / 2f
        val inner = dp(4f)
        val outer = dp(13f)
        listOf(haloPaint, strokePaint).forEach { paint ->
            canvas.drawLine(cX, cY - outer, cX, cY - inner, paint)
            canvas.drawLine(cX, cY + inner, cX, cY + outer, paint)
            canvas.drawLine(cX - outer, cY, cX - inner, cY, paint)
            canvas.drawLine(cX + inner, cY, cX + outer, cY, paint)
            canvas.drawCircle(cX, cY, dp(2.3f), paint)
        }
    }
}

class RecordingStatusDotView(
    context: Context,
    dp: (Float) -> Float,
) : TextView(context) {
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = dp(2.4f)
    }

    init {
        textSize = 1f
        gravity = Gravity.CENTER
        includeFontPadding = false
        setPadding(0, 0, 0, 0)
    }

    override fun onDraw(canvas: Canvas) {
        val active = text.toString() == "●"
        val radius = minOf(width, height) * 0.34f
        dotPaint.style = if (active) Paint.Style.FILL else Paint.Style.STROKE
        dotPaint.color = if (active) Color.rgb(218, 55, 48) else Color.BLACK
        canvas.drawCircle(width / 2f, height / 2f, radius, dotPaint)
    }
}
