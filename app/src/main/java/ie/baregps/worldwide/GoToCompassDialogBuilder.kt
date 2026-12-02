package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

data class GoToCompassViews(
    val bearingValue: TextView,
    val headingValue: TextView,
    val distanceValue: TextView,
    val compass: GoToCompassView,
)

class GoToCompassDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
) {
    fun build(
        parent: LinearLayout,
        target: GoToTarget,
        lineColor: Int,
        onLiveBoxTapped: () -> Unit,
    ): GoToCompassViews {
        parent.addView(centeredText(target.title, 20f, Typeface.DEFAULT_BOLD, Color.BLACK).apply {
            setPadding(0, dp(12), 0, dp(3))
        })
        parent.addView(centeredText(target.subtitle, 14f, Typeface.DEFAULT, Color.rgb(99, 99, 102)).apply {
            visibility = if (target.subtitle.isBlank()) View.GONE else View.VISIBLE
            setPadding(0, 0, 0, dp(10))
        })

        val bearingValue = metricValue("Waiting...", lineColor, 36f)
        val headingValue = metricValue("Waiting...", Color.rgb(52, 199, 89), 36f)
        val distanceValue = metricValue("Waiting for GPS…", Color.BLACK, 26f)
        val topMetrics = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(metricColumn("Bearing", lineColor, bearingValue), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(View(context), LinearLayout.LayoutParams(dp(12), 1))
            addView(metricColumn("Heading", Color.rgb(52, 199, 89), headingValue), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val liveBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = AppDrawables.borderRect(
                Color.argb(56, 0, 0, 0),
                Color.argb(46, 255, 255, 255),
                1f,
                dp(14).toFloat(),
            )
            setPadding(dp(14))
            isClickable = true
            isFocusable = true
            setOnClickListener { onLiveBoxTapped() }
            addView(topMetrics, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(centeredText("Distance", 13f, Typeface.DEFAULT, Color.rgb(99, 99, 102)).apply {
                setPadding(0, dp(8), 0, 0)
            })
            addView(distanceValue, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        parent.addView(liveBox, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

        val availableWidth = context.resources.displayMetrics.widthPixels - dp(96)
        val compassSize = minOf(dp(308), availableWidth).coerceAtLeast(dp(220))
        val compass = GoToCompassView(context)
        parent.addView(compass, LinearLayout.LayoutParams(compassSize, compassSize).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
            bottomMargin = dp(4)
        })

        return GoToCompassViews(bearingValue, headingValue, distanceValue, compass)
    }

    private fun metricColumn(title: String, color: Int, value: TextView): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(centeredText(title, 15f, Typeface.DEFAULT_BOLD, color))
            addView(value, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

    private fun metricValue(text: String, color: Int, size: Float = 30f): TextView =
        centeredText(text, size, Typeface.DEFAULT_BOLD, color).apply {
            setSingleLine(true)
            maxLines = 1
        }

    private fun centeredText(text: String, size: Float, typeface: Typeface, color: Int): TextView =
        TextView(context).apply {
            this.text = text
            textSize = size
            this.typeface = typeface
            setTextColor(color)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
}

internal fun TextView.setFittedSingleLineText(value: String, maximumTextSizeSp: Float, minimumTextSizeSp: Float = 10f) {
    text = value
    val fitText = fitText@{
        if (text.toString() != value) return@fitText
        setTextSize(TypedValue.COMPLEX_UNIT_SP, maximumTextSizeSp)
        val availableWidth = (width - paddingLeft - paddingRight).toFloat()
        if (availableWidth > 0f) {
            val measuredWidth = paint.measureText(value)
            if (measuredWidth > availableWidth) {
                val fittedSize = (maximumTextSizeSp * availableWidth / measuredWidth).coerceAtLeast(minimumTextSizeSp)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, fittedSize)
            }
        }
    }
    if (width > 0) fitText() else post { fitText() }
}
