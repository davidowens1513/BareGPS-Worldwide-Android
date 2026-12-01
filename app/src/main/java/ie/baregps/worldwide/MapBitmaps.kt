package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface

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

    fun triangle(color: Int, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val path = Path().apply {
            moveTo(size / 2f, size * 0.15f)
            lineTo(size * 0.85f, size * 0.78f)
            lineTo(size * 0.15f, size * 0.78f)
            close()
        }
        canvas.drawPath(path, paint)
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

    fun mountainViews(size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), size * 0.22f, size * 0.22f, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = size * 0.42f
        val baseline = size / 2f - (paint.descent() + paint.ascent()) / 2f
        canvas.drawText("MV", size / 2f, baseline, paint)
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

    fun peakMarker(
        markerColor: Int,
        selected: Boolean,
        normalSize: Int,
        selectedSize: Int,
        selectedMarkerDiameter: Int,
        haloColor: Int,
        haloFill: Int,
        haloStrokeWidth: Float,
        haloInset: Float,
    ): Bitmap {
        val size = if (selected) selectedSize else normalSize
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (selected) {
            paint.color = haloFill
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
            paint.color = haloColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = haloStrokeWidth
            canvas.drawCircle(size / 2f, size / 2f, size / 2f - haloInset, paint)
            paint.style = Paint.Style.FILL
        }
        val markerDiameter = if (selected) selectedMarkerDiameter else size
        val markerRadius = markerDiameter / 2f
        paint.color = Color.WHITE
        canvas.drawCircle(size / 2f, size / 2f, markerRadius, paint)
        paint.color = markerColor
        canvas.drawCircle(size / 2f, size / 2f, markerDiameter / 2.45f, paint)
        paint.color = Color.WHITE
        val path = Path().apply {
            val left = (size - markerDiameter) / 2f
            val top = (size - markerDiameter) / 2f
            moveTo(size / 2f, top + markerDiameter * 0.25f)
            lineTo(left + markerDiameter * 0.74f, top + markerDiameter * 0.68f)
            lineTo(left + markerDiameter * 0.26f, top + markerDiameter * 0.68f)
            close()
        }
        canvas.drawPath(path, paint)
        return bitmap
    }

    fun startMarker(
        markerColor: Int,
        selected: Boolean,
        normalSize: Int,
        selectedSize: Int,
        selectedMarkerDiameter: Int,
        haloColor: Int,
        haloFill: Int,
        haloStrokeWidth: Float,
        haloInset: Float,
    ): Bitmap {
        val size = if (selected) selectedSize else normalSize
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (selected) {
            paint.color = haloFill
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
            paint.color = haloColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = haloStrokeWidth
            canvas.drawCircle(size / 2f, size / 2f, size / 2f - haloInset, paint)
            paint.style = Paint.Style.FILL
        }
        val markerDiameter = if (selected) selectedMarkerDiameter else size
        paint.color = markerColor
        canvas.drawCircle(size / 2f, size / 2f, markerDiameter / 2f, paint)
        drawWalkingFigure(canvas, size / 2f, size / 2f, markerDiameter * 0.42f)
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

    fun walkingCircle(color: Int, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        canvas.drawCircle(size / 2f, size / 2f, size * 0.48f, paint)
        drawWalkingFigure(canvas, size / 2f, size / 2f, size * 0.42f)
        return bitmap
    }

    private fun drawWalkingFigure(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = r * 0.17f
        }
        canvas.drawCircle(cx + r * 0.02f, cy - r * 0.50f, r * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        })
        canvas.drawLine(cx - r * 0.02f, cy - r * 0.30f, cx - r * 0.14f, cy + r * 0.02f, paint)
        canvas.drawLine(cx - r * 0.10f, cy - r * 0.18f, cx - r * 0.43f, cy - r * 0.02f, paint)
        canvas.drawLine(cx - r * 0.08f, cy - r * 0.16f, cx + r * 0.33f, cy - r * 0.03f, paint)
        canvas.drawLine(cx - r * 0.14f, cy + r * 0.02f, cx - r * 0.42f, cy + r * 0.45f, paint)
        canvas.drawLine(cx - r * 0.13f, cy + r * 0.02f, cx + r * 0.34f, cy + r * 0.40f, paint)
    }
}
