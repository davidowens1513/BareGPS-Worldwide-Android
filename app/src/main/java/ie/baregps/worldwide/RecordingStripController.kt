package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

class RecordingStripController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val borderRect: (Int, Int, Float, Float) -> Drawable,
    private val gridBackgroundAlpha: () -> Int,
    private val showRecordingDialog: () -> Unit,
) {
    var stripView: LinearLayout? = null
        private set

    private lateinit var timeLabel: TextView
    private lateinit var distanceLabel: TextView
    private lateinit var ascentLabel: TextView
    private lateinit var elevationLabel: TextView
    private lateinit var controlLabel: TextView

    fun createView(): LinearLayout {
        val strip = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = recordingGridBackground()
            setOnLongClickListener {
                showRecordingDialog()
                true
            }
        }
        stripView = strip
        timeLabel = compactRecordingValueLabel()
        distanceLabel = compactRecordingValueLabel()
        ascentLabel = compactRecordingValueLabel()
        elevationLabel = compactRecordingValueLabel()
        controlLabel = RecordingStatusDotView(context, dpFloat)
        val cells = listOf(
            compactRecordingCell("Time", timeLabel),
            compactRecordingCell("Dist", distanceLabel),
            compactRecordingCell("Asc", ascentLabel),
            compactRecordingCell("Elev", elevationLabel),
            compactRecordingCircleCell(controlLabel),
        )
        cells.forEachIndexed { index, cell ->
            if (index > 0) {
                strip.addView(View(context).apply {
                    setBackgroundColor(Color.argb(210, 0, 0, 0))
                }, LinearLayout.LayoutParams(dp(1), LinearLayout.LayoutParams.MATCH_PARENT))
            }
            val widths = RecordingStripLayout.metricsAndStatusWidths(
                stripWidthDp = stripWidthDp(context.resources.displayMetrics.widthPixels / context.resources.displayMetrics.density),
                metricCount = 4,
                statusWidthDp = 42,
            )
            val cellParams = if (index == cells.lastIndex) {
                LinearLayout.LayoutParams(dp(widths.statusWidthDp), dp(38))
            } else {
                LinearLayout.LayoutParams(dp(widths.metricWidthDp), dp(38))
            }
            strip.addView(cell, cellParams)
        }
        return strip
    }

    fun update(time: String, distance: String, ascent: String, elevation: String, isRecording: Boolean) {
        if (!::timeLabel.isInitialized) return
        timeLabel.text = time
        distanceLabel.text = distance
        ascentLabel.text = ascent
        elevationLabel.text = elevation
        controlLabel.text = if (isRecording) "●" else "○"
        controlLabel.setTextColor(if (isRecording) Color.rgb(218, 55, 48) else Color.BLACK)
    }

    fun applyGridOpacity() {
        stripView?.background = recordingGridBackground()
    }

    fun stripWidthDp(screenWidthDp: Float): Int =
        (screenWidthDp - 124f).roundToInt().coerceIn(226, 286)

    private fun recordingGridBackground(): Drawable =
        borderRect(Color.argb(gridBackgroundAlpha(), 255, 255, 255), Color.argb(230, 0, 0, 0), 1.4f, 0f)

    private fun compactRecordingValueLabel(): TextView =
        TextView(context).apply {
            textSize = 13.2f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            includeFontPadding = false
            setSingleLine(true)
        }

    private fun compactRecordingCell(title: String, valueLabel: TextView): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(1), dp(3), dp(1), dp(3))
            addView(TextView(context).apply {
                text = title
                textSize = 9.5f
                setTextColor(Color.rgb(92, 92, 98))
                gravity = Gravity.CENTER
                includeFontPadding = false
                setSingleLine(true)
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(valueLabel, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

    private fun compactRecordingCircleCell(label: TextView): FrameLayout =
        FrameLayout(context).apply {
            addView(label, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER))
        }
}
