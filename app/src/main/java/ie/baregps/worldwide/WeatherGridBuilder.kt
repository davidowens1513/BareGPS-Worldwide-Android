package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import ie.baregps.worldwide.core.WeatherPoint

class WeatherGridBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val borderRect: (Int, Int, Float, Float) -> Drawable,
) {
    fun build(intervals: List<WeatherPoint>): View? {
        if (intervals.isEmpty()) return null
        val rows = WeatherDisplay.gridRows(intervals)
        val table = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val labels = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            rows.forEach { row ->
                addView(weatherCell(row.title, widthDp = 64, leftAligned = row.title != "Hour", bold = true), LinearLayout.LayoutParams(dp(64), dp(22)))
            }
        }
        table.addView(labels)
        val scroller = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                rows.forEachIndexed { rowIndex, row ->
                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        row.values.take(24).forEach { value ->
                            addView(weatherCell(value, widthDp = 48, leftAligned = false, bold = rowIndex <= 1), LinearLayout.LayoutParams(dp(48), dp(22)))
                        }
                    }, LinearLayout.LayoutParams.WRAP_CONTENT, dp(22))
                }
            })
        }
        table.addView(scroller, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return table
    }

    private fun weatherCell(text: String, widthDp: Int, leftAligned: Boolean, bold: Boolean): TextView =
        TextView(context).apply {
            this.text = text
            textSize = 10.5f
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(if (bold) Color.BLACK else Color.rgb(70, 70, 76))
            gravity = when {
                leftAligned -> Gravity.CENTER_VERTICAL or Gravity.START
                text == "Hour" -> Gravity.CENTER_VERTICAL or Gravity.END
                else -> Gravity.CENTER
            }
            includeFontPadding = false
            setPadding(if (leftAligned) dp(2) else 0, 0, if (leftAligned) dp(6) else 0, 0)
            background = borderRect(Color.TRANSPARENT, Color.rgb(225, 225, 230), 0.5f, 0f)
            minWidth = dp(widthDp)
        }
}
