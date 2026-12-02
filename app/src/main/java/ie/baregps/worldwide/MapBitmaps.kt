package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

object MapBitmaps {
    fun currentLocation(size: Int, blue: Int, haloFill: Int, directionDegrees: Double?): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val c = size / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = haloFill
        canvas.drawCircle(c, c, size * 0.48f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(c, c, size * 0.34f, paint)
        paint.color = blue
        canvas.drawCircle(c, c, size * 0.27f, paint)

        if (directionDegrees != null) {
            canvas.save()
            canvas.rotate(directionDegrees.toFloat(), c, c)
            paint.color = Color.WHITE
            paint.style = Paint.Style.FILL
            val arrow = Path().apply {
                moveTo(c, size * 0.21f)
                lineTo(size * 0.39f, size * 0.61f)
                lineTo(c, size * 0.50f)
                lineTo(size * 0.61f, size * 0.61f)
                close()
            }
            canvas.drawPath(arrow, paint)
            canvas.restore()
        }
        return bitmap
    }

    fun recordingAction(title: String, color: Int, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = size * 0.09f
        }
        val w = size.toFloat()
        when (title) {
            "Start", "Resume" -> {
                paint.style = Paint.Style.STROKE
                canvas.drawCircle(w / 2f, w / 2f, w * 0.43f, paint)
                paint.style = Paint.Style.FILL
                val path = Path().apply {
                    moveTo(w * 0.42f, w * 0.31f)
                    lineTo(w * 0.42f, w * 0.69f)
                    lineTo(w * 0.70f, w * 0.50f)
                    close()
                }
                canvas.drawPath(path, paint)
            }
            "Stop" -> {
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(RectF(w * 0.27f, w * 0.27f, w * 0.73f, w * 0.73f), w * 0.06f, w * 0.06f, paint)
            }
            "Save" -> {
                paint.style = Paint.Style.STROKE
                canvas.drawLine(w * 0.50f, w * 0.16f, w * 0.50f, w * 0.62f, paint)
                canvas.drawLine(w * 0.32f, w * 0.45f, w * 0.50f, w * 0.64f, paint)
                canvas.drawLine(w * 0.68f, w * 0.45f, w * 0.50f, w * 0.64f, paint)
                canvas.drawRoundRect(RectF(w * 0.24f, w * 0.72f, w * 0.76f, w * 0.86f), w * 0.04f, w * 0.04f, paint)
            }
            else -> {
                paint.style = Paint.Style.STROKE
                canvas.drawLine(w * 0.30f, w * 0.33f, w * 0.70f, w * 0.33f, paint)
                canvas.drawLine(w * 0.42f, w * 0.22f, w * 0.58f, w * 0.22f, paint)
                canvas.drawRoundRect(RectF(w * 0.34f, w * 0.36f, w * 0.66f, w * 0.80f), w * 0.04f, w * 0.04f, paint)
                canvas.drawLine(w * 0.45f, w * 0.44f, w * 0.45f, w * 0.72f, paint)
                canvas.drawLine(w * 0.55f, w * 0.44f, w * 0.55f, w * 0.72f, paint)
            }
        }
        return bitmap
    }

    fun placeBadge(size: Int, blue: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val path = Path().apply {
            moveTo(size / 2f, size * 0.94f)
            cubicTo(size * 0.20f, size * 0.58f, size * 0.14f, size * 0.38f, size * 0.22f, size * 0.22f)
            cubicTo(size * 0.34f, size * 0.02f, size * 0.66f, size * 0.02f, size * 0.78f, size * 0.22f)
            cubicTo(size * 0.86f, size * 0.38f, size * 0.80f, size * 0.58f, size / 2f, size * 0.94f)
            close()
        }
        paint.color = blue
        canvas.drawPath(path, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(size / 2f, size * 0.36f, size * 0.13f, paint)
        return bitmap
    }

    fun savedWaypoint(size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawCircle(size / 2f, size / 2f, size / 2.2f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(size / 2f, size / 2f, size / 5f, paint)
        return bitmap
    }

    fun goToTarget(size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size * 0.43f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(size / 2f, size / 2f, size * 0.25f, paint)
        return bitmap
    }

}
