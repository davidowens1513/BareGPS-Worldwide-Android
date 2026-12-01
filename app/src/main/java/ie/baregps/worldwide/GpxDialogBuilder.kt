package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class GpxDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val borderRect: (Int, Int, Float, Float) -> Drawable,
    private val panelDialogHost: PanelDialogHost,
) {
    private var metricLabels: Map<String, TextView> = emptyMap()
    private var statusLabel: TextView? = null
    private val controlButtons = mutableMapOf<String, LinearLayout>()
    private val controlIcons = mutableMapOf<String, ImageView>()
    private val controlLabels = mutableMapOf<String, TextView>()

    fun promptRecordingName(
        defaultName: String,
        onSave: (String) -> Unit,
    ) {
        promptGpxName("Save GPX", defaultName, "Save", onSave)
    }

    fun promptImportedName(
        defaultName: String,
        onSave: (String) -> Unit,
    ) {
        promptGpxName("Save Imported GPX", defaultName, "Save", onSave)
    }

    private fun promptGpxName(
        title: String,
        defaultName: String,
        primaryTitle: String,
        onSave: (String) -> Unit,
    ) {
        val input = EditText(context).apply {
            setText(defaultName)
            selectAll()
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        panelDialogHost.showInputDialog(
            title = title,
            input = input,
            primaryTitle = primaryTitle,
            onPrimary = { onSave(input.text.toString()) },
        )
    }

    fun addStatus(parent: LinearLayout, presentation: RecordingStatusPresentation) {
        statusLabel = TextView(context).apply {
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(8), 0, dp(4))
            applyStatusPresentation(presentation)
        }
        parent.addView(statusLabel, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    fun addMetricsGrid(parent: LinearLayout, metrics: List<RecordingMetricRow>) {
        val labels = mutableMapOf<String, TextView>()
        metrics.chunked(2).forEach { chunk ->
            parent.addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                chunk.forEach { metric ->
                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        background = borderRect(Color.WHITE, Color.rgb(220, 220, 226), 1f, dp(6).toFloat())
                        setPadding(dp(6), dp(4), dp(6), dp(4))
                        addView(TextView(context).apply {
                            text = metric.title
                            textSize = 11f
                            setTextColor(Color.rgb(125, 125, 132))
                            gravity = Gravity.CENTER
                            includeFontPadding = false
                        })
                        addView(TextView(context).apply {
                            text = metric.value
                            textSize = 15f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(Color.BLACK)
                            gravity = Gravity.CENTER
                            includeFontPadding = false
                            labels[metric.title] = this
                        })
                    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    })
                }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        metricLabels = labels
    }

    fun addRecordingControls(parent: LinearLayout, actions: List<RecordingAction>) {
        controlButtons.clear()
        controlIcons.clear()
        controlLabels.clear()
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            actions.forEach { action ->
                val iconView = ImageView(context).apply {
                    setImageBitmap(MapBitmaps.recordingAction(action.title, action.color, dp(24)))
                }
                val labelView = TextView(context).apply {
                    text = action.title
                    textSize = 10.5f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(action.color)
                    gravity = Gravity.CENTER
                    includeFontPadding = false
                }
                val button = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = AppDrawables.roundedRect(AppDrawables.withAlpha(action.color, 30), dp(10).toFloat())
                    setPadding(dp(4), dp(7), dp(4), dp(6))
                    addView(iconView, LinearLayout.LayoutParams(dp(28), dp(28)))
                    addView(labelView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    setOnClickListener { if (isEnabled) action.onClick() }
                }
                controlButtons[action.title] = button
                controlIcons[action.title] = iconView
                controlLabels[action.title] = labelView
                addView(button, LinearLayout.LayoutParams(0, dp(64), 1f).apply {
                    setMargins(dp(3), dp(8), dp(3), dp(4))
                })
            }
        }
        parent.addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    fun updateControls(states: List<RecordingControlState>) {
        if (controlButtons.isEmpty()) return
        states.forEach { state ->
            val button = controlButtons[state.key] ?: return@forEach
            val label = controlLabels[state.key]
            val icon = controlIcons[state.key]
            val color = when (state.key) {
                "Stop", "Discard" -> Color.rgb(218, 55, 48)
                else -> blue
            }
            button.isEnabled = state.enabled
            button.alpha = if (state.enabled) 1f else 0.28f
            if (state.key == "Start") {
                label?.text = state.displayTitle
                icon?.setImageBitmap(MapBitmaps.recordingAction(state.displayTitle, color, dp(24)))
            }
            label?.setTextColor(color)
        }
    }

    fun updateMetrics(metrics: List<RecordingMetricRow>) {
        if (metricLabels.isEmpty()) return
        metrics.forEach { metric ->
            metricLabels[metric.title]?.text = metric.value
        }
    }

    fun updateStatus(presentation: RecordingStatusPresentation) {
        statusLabel?.applyStatusPresentation(presentation)
    }

    private fun TextView.applyStatusPresentation(presentation: RecordingStatusPresentation) {
        text = presentation.text
        textSize = if (presentation.isWarning) 14.4f else 18f
        setTextColor(if (presentation.isWarning) Color.rgb(218, 55, 48) else Color.BLACK)
    }
}
