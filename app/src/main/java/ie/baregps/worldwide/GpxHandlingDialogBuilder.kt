package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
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
        showRecordingMetrics: Boolean,
        isMapGestureLockEnabled: Boolean,
        onGestureLock: () -> Unit,
    ) {
        metricsCard = null
        parent.card {
            heading("Recording Status")
            gpxDialogBuilder.addStatus(this, recordingStatusPresentation)
        }
        metricsCard = parent.card {
            gpxDialogBuilder.addMetricsGrid(this, recordingMetricRows)
        }.apply {
            visibility = if (showRecordingMetrics) View.VISIBLE else View.GONE
        }
        parent.card {
            heading("Recording Controls")
            gpxDialogBuilder.addRecordingControls(
                parent = this,
                actions = recordingActions,
            )
            lockGestureRow(
                text = "Lock map gestures",
                checked = isMapGestureLockEnabled,
                onClick = onGestureLock,
            )
        }
    }

    fun updateMetricsVisibility(visible: Boolean) {
        metricsCard?.visibility = if (visible) View.VISIBLE else View.GONE
    }


    private fun LinearLayout.card(build: LinearLayout.() -> Unit): LinearLayout {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(12).toFloat())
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


    private fun LinearLayout.lockGestureRow(text: String, checked: Boolean, onClick: () -> Unit) {
        var checkedState = checked
        lateinit var selector: RadioButton
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, 0)
            isClickable = true
            setOnClickListener {
                onClick()
                checkedState = !checkedState
                selector.isChecked = checkedState
            }
            addView(TextView(context).apply {
                this.text = text
                textSize = 13.5f
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER_VERTICAL
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            selector = RadioButton(context).apply {
                isChecked = checked
                isClickable = false
                isFocusable = false
            }
            addView(selector, LinearLayout.LayoutParams(dp(38), dp(38)))
        }
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

}
