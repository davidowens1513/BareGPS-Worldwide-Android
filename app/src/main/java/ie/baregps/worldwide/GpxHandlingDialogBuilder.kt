package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

class GpxHandlingDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val gpxDialogBuilder: GpxDialogBuilder,
) {
    private val dialogTextBuilder = DialogTextBuilder(context, dp)
    private var metricsCard: LinearLayout? = null

    fun build(
        parent: LinearLayout,
        recordingStatusPresentation: RecordingStatusPresentation,
        recordingMetricRows: List<RecordingMetricRow>,
        recordingActions: List<RecordingAction>,
        isMapInteractionLocked: Boolean,
        onMapInteractionLock: () -> Unit,
    ) {
        metricsCard = null
        parent.addView(TextView(context).apply {
            text = "Record your walk, review its metrics and save the finished track."
            textSize = 13f
            setTextColor(Color.rgb(99, 99, 105))
            gravity = Gravity.CENTER
            setPadding(dp(6), 0, dp(6), dp(8))
        })
        parent.card {
            supportingHeading("Recording Status")
            gpxDialogBuilder.addStatus(this, recordingStatusPresentation)
        }
        parent.card {
            lockGestureRow(
                text = "Lock map gestures",
                checked = isMapInteractionLocked,
                onClick = onMapInteractionLock,
            )
            dialogTextBuilder.sectionText(this, "When enabled, the map ignores pan, pinch, and rotate gestures while recording.")
        }
        metricsCard = parent.card {
            heading("Recording")
            gpxDialogBuilder.addMetricsGrid(this, recordingMetricRows)
            gpxDialogBuilder.addRecordingControls(
                parent = this,
                actions = recordingActions,
            )
        }
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit): LinearLayout {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(6), 0, dp(6))
        }
        return cardView
    }

    private fun LinearLayout.heading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setPadding(0, dp(4), 0, dp(4))
        })
    }

    private fun LinearLayout.supportingHeading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.rgb(99, 99, 105))
            setPadding(0, dp(2), 0, 0)
        })
    }


    private fun LinearLayout.lockGestureRow(text: String, checked: Boolean, onClick: () -> Unit) {
        var checkedState = checked
        lateinit var selector: IosSwitchView
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(2), 0, dp(2))
            isClickable = true
            setOnClickListener {
                onClick()
                checkedState = !checkedState
                selector.isOn = checkedState
            }
            addView(TextView(context).apply {
                this.text = text
                textSize = 13.5f
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER_VERTICAL
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            selector = IosSwitchView(context).apply { isOn = checked }
            addView(selector, LinearLayout.LayoutParams(dp(51), dp(31)))
        }
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

}
