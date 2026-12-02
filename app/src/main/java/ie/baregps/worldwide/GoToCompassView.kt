package ie.baregps.worldwide

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class GoToCompassView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var targetRotationDegrees = 0.0
    private var northRotationDegrees: Double? = null
    private var targetColor = Color.rgb(0, 150, 136)

    fun update(targetRotationDegrees: Double, northRotationDegrees: Double?, targetColor: Int) {
        this.targetRotationDegrees = targetRotationDegrees
        this.northRotationDegrees = northRotationDegrees
        this.targetColor = targetColor
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 4f
        if (radius <= 0f) return

        drawDial(canvas, cx, cy, radius)
        drawNeedle(canvas, cx, cy, radius * 0.74f, 0.0, Color.rgb(52, 199, 89), 4f, arrowScale = 0.07f)
        drawNeedle(
            canvas,
            cx,
            cy,
            radius * 0.22f,
            northRotationDegrees ?: 0.0,
            Color.rgb(255, 59, 48),
            4f,
            arrowScale = 0.028f,
        )
        drawNeedle(canvas, cx, cy, radius * 0.59f, targetRotationDegrees, targetColor, 6f, arrowScale = 0.08f)

        paint.style = Paint.Style.FILL
        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, radius * 0.06f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, radius * 0.06f, paint)
    }

    private fun drawDial(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        canvas.save()
        northRotationDegrees?.let { canvas.rotate(it.toFloat(), cx, cy) }
        paint.style = Paint.Style.FILL
        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, radius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, radius, paint)
        paint.strokeWidth = 1f
        paint.color = Color.argb(55, 255, 255, 255)
        canvas.drawCircle(cx, cy, radius - 4f, paint)
        canvas.drawCircle(cx, cy, radius - 10f, paint)

        for (tick in 0 until 360 step 30) {
            val major = tick % 90 == 0
            val angle = Math.toRadians(tick.toDouble() - 90.0)
            val outer = radius - 10f
            val inner = outer - if (major) radius * 0.12f else radius * 0.07f
            paint.strokeWidth = if (major) 2.5f else 1.25f
            paint.color = if (major) Color.WHITE else Color.argb(140, 255, 255, 255)
            canvas.drawLine(
                cx + cos(angle).toFloat() * outer,
                cy + sin(angle).toFloat() * outer,
                cx + cos(angle).toFloat() * inner,
                cy + sin(angle).toFloat() * inner,
                paint,
            )
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = radius * 0.13f
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        val labelRadius = radius - radius * 0.20f
        val baselineOffset = -(paint.ascent() + paint.descent()) / 2f
        listOf("N" to -90.0, "E" to 0.0, "S" to 90.0, "W" to 180.0).forEach { (label, degrees) ->
            val angle = Math.toRadians(degrees)
            canvas.drawText(
                label,
                cx + cos(angle).toFloat() * labelRadius,
                cy + sin(angle).toFloat() * labelRadius + baselineOffset,
                paint,
            )
        }
        paint.isFakeBoldText = false
        canvas.restore()
    }

    private fun drawNeedle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        halfLength: Float,
        rotationDegrees: Double,
        color: Int,
        strokeWidth: Float,
        arrowScale: Float,
    ) {
        canvas.save()
        canvas.rotate(rotationDegrees.toFloat(), cx, cy)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = strokeWidth
        paint.color = color
        canvas.drawLine(cx, cy + halfLength * 0.55f, cx, cy - halfLength, paint)
        paint.style = Paint.Style.FILL
        val arrowWidth = min(width, height) * arrowScale
        val arrowHeight = arrowWidth * 1.25f
        val path = Path().apply {
            moveTo(cx, cy - halfLength - arrowHeight * 0.35f)
            lineTo(cx + arrowWidth, cy - halfLength + arrowHeight)
            lineTo(cx - arrowWidth, cy - halfLength + arrowHeight)
            close()
        }
        canvas.drawPath(path, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = AppDrawables.withAlpha(color, 150)
        canvas.drawPath(path, paint)
        canvas.restore()
    }
}
