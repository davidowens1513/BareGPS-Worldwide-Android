package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

object RailIconBitmaps {
    fun bitmap(
        icon: RailIcon,
        size: Int,
        iconColor: Int,
        redDot: Boolean,
        dotColor: Int = Color.rgb(218, 55, 48),
        strokeWidth: Float,
        gearStrokeWidth: Float,
        questionTextSize: Float,
        northTextSize: Float,
        recordsDotRadius: Float,
        scopeDotRadius: Float,
        recordsCornerRadius: Float,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = iconColor
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            this.strokeWidth = strokeWidth
            style = Paint.Style.STROKE
        }
        val w = size.toFloat()
        val c = w / 2f

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = canvas.drawLine(x1, y1, x2, y2, paint)
        fun oval(left: Float, top: Float, right: Float, bottom: Float) =
            canvas.drawOval(RectF(left, top, right, bottom), paint)
        fun roundRect(left: Float, top: Float, right: Float, bottom: Float, radius: Float) =
            canvas.drawRoundRect(RectF(left, top, right, bottom), radius, radius, paint)

        when (icon) {
            RailIcon.Search -> {
                oval(w * 0.22f, w * 0.18f, w * 0.66f, w * 0.62f)
                line(w * 0.58f, w * 0.58f, w * 0.80f, w * 0.80f)
            }
            RailIcon.Pin -> {
                oval(w * 0.31f, w * 0.10f, w * 0.69f, w * 0.48f)
                line(w * 0.32f, w * 0.39f, c, w * 0.72f)
                line(w * 0.68f, w * 0.39f, c, w * 0.72f)
                oval(w * 0.44f, w * 0.23f, w * 0.56f, w * 0.35f)
                oval(w * 0.22f, w * 0.69f, w * 0.78f, w * 0.88f)
            }
            RailIcon.Question -> {
                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT_BOLD
                paint.textSize = questionTextSize
                canvas.drawText("?", c, w * 0.68f, paint)
            }
            RailIcon.Gear -> {
                val gear = Path()
                val teeth = 8
                repeat(teeth * 2) { index ->
                    val angle = -Math.PI / 2.0 + index * Math.PI / teeth
                    val radius = if (index % 2 == 0) w * 0.40f else w * 0.31f
                    val x = c + cos(angle).toFloat() * radius
                    val y = c + sin(angle).toFloat() * radius
                    if (index == 0) gear.moveTo(x, y) else gear.lineTo(x, y)
                }
                gear.close()
                paint.style = Paint.Style.FILL
                canvas.drawPath(gear, paint)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                canvas.drawCircle(c, c, w * 0.115f, paint)
                paint.xfermode = null
            }
            RailIcon.Folder -> {
                val folder = Path().apply {
                    moveTo(w * 0.16f, w * 0.30f)
                    lineTo(w * 0.42f, w * 0.30f)
                    lineTo(w * 0.50f, w * 0.40f)
                    lineTo(w * 0.84f, w * 0.40f)
                    lineTo(w * 0.84f, w * 0.76f)
                    lineTo(w * 0.16f, w * 0.76f)
                    close()
                }
                canvas.drawPath(folder, paint)
            }
            RailIcon.Filter -> {
                oval(w * 0.13f, w * 0.13f, w * 0.87f, w * 0.87f)
                line(w * 0.30f, w * 0.38f, w * 0.70f, w * 0.38f)
                line(w * 0.36f, w * 0.51f, w * 0.64f, w * 0.51f)
                line(w * 0.43f, w * 0.64f, w * 0.57f, w * 0.64f)
            }
            RailIcon.Records -> {
                roundRect(w * 0.25f, w * 0.17f, w * 0.75f, w * 0.84f, recordsCornerRadius)
                line(w * 0.38f, w * 0.27f, w * 0.62f, w * 0.27f)
                repeat(3) { row ->
                    val y = w * (0.43f + row * 0.14f)
                    canvas.drawCircle(w * 0.37f, y, recordsDotRadius, paint)
                    line(w * 0.46f, y, w * 0.64f, y)
                }
            }
            RailIcon.Drive -> {
                paint.style = Paint.Style.FILL
                roundRect(w * 0.17f, w * 0.22f, w * 0.83f, w * 0.78f, w * 0.09f)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                roundRect(w * 0.24f, w * 0.31f, w * 0.76f, w * 0.56f, w * 0.035f)
                paint.xfermode = null
                paint.color = Color.WHITE
                canvas.drawCircle(w * 0.69f, w * 0.67f, w * 0.035f, paint)
                canvas.drawCircle(w * 0.58f, w * 0.67f, w * 0.035f, paint)
                paint.color = iconColor
            }
            RailIcon.Play -> {
                paint.style = Paint.Style.FILL
                val path = Path().apply {
                    moveTo(w * 0.34f, w * 0.23f)
                    lineTo(w * 0.34f, w * 0.78f)
                    lineTo(w * 0.79f, w * 0.50f)
                    close()
                }
                canvas.drawPath(path, paint)
            }
            RailIcon.Weather -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(w * 0.63f, w * 0.35f, w * 0.12f, paint)
                paint.style = Paint.Style.STROKE
                line(w * 0.63f, w * 0.16f, w * 0.63f, w * 0.08f)
                line(w * 0.77f, w * 0.22f, w * 0.83f, w * 0.16f)
                val cloud = Path().apply {
                    moveTo(w * 0.22f, w * 0.66f)
                    cubicTo(w * 0.24f, w * 0.52f, w * 0.38f, w * 0.50f, w * 0.45f, w * 0.57f)
                    cubicTo(w * 0.50f, w * 0.44f, w * 0.70f, w * 0.48f, w * 0.72f, w * 0.64f)
                    lineTo(w * 0.78f, w * 0.64f)
                    cubicTo(w * 0.88f, w * 0.64f, w * 0.88f, w * 0.78f, w * 0.77f, w * 0.78f)
                    lineTo(w * 0.25f, w * 0.78f)
                    cubicTo(w * 0.13f, w * 0.78f, w * 0.12f, w * 0.66f, w * 0.22f, w * 0.66f)
                }
                canvas.drawPath(cloud, paint)
            }
            RailIcon.Layers -> {
                val top = Path().apply {
                    moveTo(c, w * 0.16f)
                    lineTo(w * 0.80f, w * 0.36f)
                    lineTo(c, w * 0.56f)
                    lineTo(w * 0.20f, w * 0.36f)
                    close()
                }
                paint.style = Paint.Style.FILL
                canvas.drawPath(top, paint)
                paint.style = Paint.Style.STROKE
                line(w * 0.24f, w * 0.52f, c, w * 0.70f)
                line(w * 0.76f, w * 0.52f, c, w * 0.70f)
                line(w * 0.24f, w * 0.66f, c, w * 0.84f)
                line(w * 0.76f, w * 0.66f, c, w * 0.84f)
            }
            RailIcon.Scope -> {
                oval(w * 0.23f, w * 0.23f, w * 0.77f, w * 0.77f)
                line(c, w * 0.10f, c, w * 0.30f)
                line(c, w * 0.70f, c, w * 0.90f)
                line(w * 0.10f, c, w * 0.30f, c)
                line(w * 0.70f, c, w * 0.90f, c)
                canvas.drawCircle(c, c, scopeDotRadius, paint)
            }
            RailIcon.North -> {
                val arrow = Path().apply {
                    moveTo(c, w * 0.12f)
                    lineTo(w * 0.75f, w * 0.82f)
                    lineTo(c, w * 0.66f)
                    lineTo(w * 0.25f, w * 0.82f)
                    close()
                }
                paint.style = Paint.Style.FILL
                canvas.drawPath(arrow, paint)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                val inner = Path().apply {
                    moveTo(c, w * 0.29f)
                    lineTo(w * 0.62f, w * 0.66f)
                    lineTo(c, w * 0.58f)
                    lineTo(w * 0.38f, w * 0.66f)
                    close()
                }
                canvas.drawPath(inner, paint)
                paint.xfermode = null
            }
        }
        if (redDot) {
            paint.style = Paint.Style.FILL
            paint.color = dotColor
            canvas.drawCircle(w * 0.82f, w * 0.18f, w * 0.1125f, paint)
        }
        return bitmap
    }
}
