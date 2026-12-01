package ie.baregps.worldwide

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.roundToInt

class IosSwitchView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    var isOn: Boolean = false
        set(value) {
            field = value
            contentDescription = if (value) "On" else "Off"
            invalidate()
        }

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((51f * density).roundToInt(), (31f * density).roundToInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val inset = density
        val trackRadius = height / 2f
        paint.color = if (isOn) Color.rgb(52, 199, 89) else Color.rgb(229, 229, 234)
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(inset, inset, width - inset, height - inset, trackRadius, trackRadius, paint)

        paint.color = Color.argb(28, 0, 0, 0)
        val thumbRadius = 13.5f * density
        val thumbX = if (isOn) width - 15.5f * density else 15.5f * density
        val thumbY = height / 2f
        canvas.drawCircle(thumbX, thumbY + density, thumbRadius, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(thumbX, thumbY, thumbRadius, paint)
    }
}
