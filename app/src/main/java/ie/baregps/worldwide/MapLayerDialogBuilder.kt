package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MapLayerDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(
        parent: LinearLayout,
        selectedLayerName: () -> String,
        currentDescription: String,
        openBareMapTitle: String,
        onSelected: (String) -> Unit,
    ) {
        parent.addView(TextView(context).apply {
            text = currentDescription
            textSize = 13.5f
            setTextColor(Color.rgb(80, 80, 86))
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(4))
        })
        parent.card {
            var currentSelection = selectedLayerName()
            val rows = mutableMapOf<String, LinearLayout>()
            val checkLabels = mutableMapOf<String, TextView>()
            val titleLabels = mutableMapOf<String, TextView>()
            fun refreshRows() {
                MapLayerDisplay.choices.forEach { option ->
                    val selected = option == currentSelection
                    rows[option]?.background = if (selected) {
                        AppDrawables.roundedRect(Color.rgb(229, 241, 255), dp(10).toFloat())
                    } else {
                        null
                    }
                    checkLabels[option]?.apply {
                        text = if (selected) "✓" else ""
                        visibility = if (selected) View.VISIBLE else View.INVISIBLE
                    }
                    titleLabels[option]?.apply {
                        text = MapLayerDisplay.title(option, openBareMapTitle)
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(blue)
                    }
                }
            }
            MapLayerDisplay.choices.forEach { option ->
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(0, dp(12), 0, dp(12))
                    val rowContent = FrameLayout(context)
                    val checkLabel = TextView(context).apply {
                        textSize = 18f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(blue)
                        gravity = Gravity.CENTER
                    }
                    checkLabels[option] = checkLabel
                    val titleLabel = TextView(context).apply {
                        text = MapLayerDisplay.title(option, openBareMapTitle)
                        textSize = 16f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(blue)
                        gravity = Gravity.CENTER
                    }
                    titleLabels[option] = titleLabel
                    rowContent.addView(titleLabel, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER,
                    ))
                    rowContent.addView(checkLabel, FrameLayout.LayoutParams(
                        dp(26),
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER_VERTICAL or Gravity.END,
                    ).apply {
                        rightMargin = dp(12)
                    })
                    addView(rowContent, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    setOnClickListener {
                        currentSelection = option
                        onSelected(option)
                        refreshRows()
                    }
                }
                rows[option] = row
                addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            refreshRows()
        }
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, dp(12))
        }
    }
}
