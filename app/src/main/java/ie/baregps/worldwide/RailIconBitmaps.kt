package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF

object RailIconBitmaps {
    fun bitmap(
        icon: RailIcon,
        size: Int,
        iconColor: Int,
        redDot: Boolean,
        dotColor: Int = Color.rgb(218, 55, 48),
        strokeWidth: Float,
        recordsDotRadius: Float,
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
                paint.style = Paint.Style.FILL
                canvas.drawCircle(c, w * 0.25f, w * 0.18f, paint)
                canvas.drawRoundRect(
                    RectF(w * 0.455f, w * 0.35f, w * 0.545f, w * 0.72f),
                    w * 0.04f,
                    w * 0.04f,
                    paint,
                )
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                canvas.drawCircle(c, w * 0.25f, w * 0.065f, paint)
                paint.xfermode = null
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = strokeWidth
                oval(w * 0.18f, w * 0.64f, w * 0.82f, w * 0.88f)
            }
            RailIcon.Question -> {
                paint.style = Paint.Style.FILL
                val hook = Path().apply {
                    moveTo(w * 0.23f, w * 0.27f)
                    cubicTo(w * 0.27f, w * 0.12f, w * 0.42f, w * 0.07f, w * 0.57f, w * 0.07f)
                    cubicTo(w * 0.76f, w * 0.07f, w * 0.87f, w * 0.18f, w * 0.87f, w * 0.34f)
                    cubicTo(w * 0.87f, w * 0.48f, w * 0.78f, w * 0.55f, w * 0.65f, w * 0.62f)
                    cubicTo(w * 0.56f, w * 0.67f, w * 0.54f, w * 0.70f, w * 0.54f, w * 0.75f)
                    lineTo(w * 0.36f, w * 0.75f)
                    cubicTo(w * 0.36f, w * 0.61f, w * 0.42f, w * 0.55f, w * 0.54f, w * 0.49f)
                    cubicTo(w * 0.65f, w * 0.44f, w * 0.69f, w * 0.40f, w * 0.69f, w * 0.34f)
                    cubicTo(w * 0.69f, w * 0.26f, w * 0.64f, w * 0.22f, w * 0.56f, w * 0.22f)
                    cubicTo(w * 0.48f, w * 0.22f, w * 0.42f, w * 0.26f, w * 0.39f, w * 0.34f)
                    close()
                }
                canvas.drawPath(hook, paint)
                canvas.drawCircle(w * 0.45f, w * 0.89f, w * 0.085f, paint)
            }
            RailIcon.Gear -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(c, c, w * 0.31f, paint)
                repeat(8) { index ->
                    canvas.save()
                    canvas.rotate(index * 45f, c, c)
                    canvas.drawRoundRect(
                        RectF(w * 0.405f, w * 0.055f, w * 0.595f, w * 0.36f),
                        w * 0.055f,
                        w * 0.055f,
                        paint,
                    )
                    canvas.restore()
                }
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                canvas.drawCircle(c, c, w * 0.12f, paint)
                paint.xfermode = null
            }
            RailIcon.Folder -> {
                val folder = Path().apply {
                    moveTo(w * 0.18f, w * 0.28f)
                    quadTo(w * 0.18f, w * 0.18f, w * 0.28f, w * 0.18f)
                    lineTo(w * 0.42f, w * 0.18f)
                    quadTo(w * 0.46f, w * 0.18f, w * 0.50f, w * 0.23f)
                    quadTo(w * 0.54f, w * 0.28f, w * 0.61f, w * 0.28f)
                    lineTo(w * 0.76f, w * 0.28f)
                    quadTo(w * 0.84f, w * 0.28f, w * 0.84f, w * 0.37f)
                    lineTo(w * 0.84f, w * 0.76f)
                    quadTo(w * 0.84f, w * 0.84f, w * 0.76f, w * 0.84f)
                    lineTo(w * 0.26f, w * 0.84f)
                    quadTo(w * 0.18f, w * 0.84f, w * 0.18f, w * 0.76f)
                    close()
                }
                paint.strokeWidth = strokeWidth * 1.15f
                canvas.drawPath(folder, paint)
                line(w * 0.29f, w * 0.40f, w * 0.73f, w * 0.40f)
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
                val upperDrive = Path().apply {
                    moveTo(w * 0.26f, w * 0.17f)
                    quadTo(w * 0.21f, w * 0.17f, w * 0.19f, w * 0.24f)
                    lineTo(w * 0.14f, w * 0.48f)
                    lineTo(w * 0.86f, w * 0.48f)
                    lineTo(w * 0.81f, w * 0.24f)
                    quadTo(w * 0.79f, w * 0.17f, w * 0.74f, w * 0.17f)
                    close()
                }
                canvas.drawPath(upperDrive, paint)
                roundRect(w * 0.13f, w * 0.51f, w * 0.87f, w * 0.84f, w * 0.11f)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                repeat(5) { tick ->
                    val x = w * (0.38f + tick * 0.08f)
                    roundRect(x, w * 0.62f, x + w * 0.035f, w * 0.76f, w * 0.018f)
                }
                paint.xfermode = null
            }
            RailIcon.Play -> {
                paint.style = Paint.Style.FILL
                val path = Path().apply {
                    moveTo(w * 0.29f, w * 0.19f)
                    quadTo(w * 0.27f, w * 0.17f, w * 0.27f, w * 0.24f)
                    lineTo(w * 0.27f, w * 0.76f)
                    quadTo(w * 0.27f, w * 0.84f, w * 0.35f, w * 0.79f)
                    lineTo(w * 0.80f, w * 0.55f)
                    quadTo(w * 0.88f, c, w * 0.80f, w * 0.45f)
                    lineTo(w * 0.35f, w * 0.20f)
                    quadTo(w * 0.31f, w * 0.18f, w * 0.29f, w * 0.19f)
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
                paint.style = Paint.Style.STROKE
                val lower = Path().apply {
                    moveTo(c, w * 0.42f)
                    lineTo(w * 0.80f, w * 0.62f)
                    lineTo(c, w * 0.83f)
                    lineTo(w * 0.20f, w * 0.62f)
                    close()
                }
                canvas.drawPath(lower, paint)
                val top = Path().apply {
                    moveTo(c, w * 0.16f)
                    lineTo(w * 0.82f, w * 0.36f)
                    lineTo(c, w * 0.58f)
                    lineTo(w * 0.18f, w * 0.36f)
                    close()
                }
                paint.style = Paint.Style.FILL
                canvas.drawPath(top, paint)
            }
            RailIcon.Scope -> {
                oval(w * 0.23f, w * 0.23f, w * 0.77f, w * 0.77f)
                line(c, w * 0.10f, c, w * 0.30f)
                line(c, w * 0.70f, c, w * 0.90f)
                line(w * 0.10f, c, w * 0.30f, c)
                line(w * 0.70f, c, w * 0.90f, c)
            }
            RailIcon.North -> {
                paint.style = Paint.Style.FILL
                roundRect(w * 0.455f, w * 0.08f, w * 0.545f, w * 0.27f, w * 0.035f)
                val arrow = Path().apply {
                    moveTo(c, w * 0.28f)
                    lineTo(w * 0.82f, w * 0.79f)
                    quadTo(w * 0.87f, w * 0.88f, w * 0.77f, w * 0.87f)
                    lineTo(c, w * 0.67f)
                    lineTo(w * 0.23f, w * 0.87f)
                    quadTo(w * 0.13f, w * 0.88f, w * 0.18f, w * 0.79f)
                    close()
                }
                canvas.drawPath(arrow, paint)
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
