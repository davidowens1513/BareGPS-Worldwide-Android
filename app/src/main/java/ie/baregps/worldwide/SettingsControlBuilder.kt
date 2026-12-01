package ie.baregps.worldwide

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

class SettingsControlBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    private data class ColorChoice(val color: Int, val name: String)

    fun markerColorRow(
        parent: LinearLayout,
        groupTitle: String,
        option: MarkerColorOption,
        palette: List<Int>,
        selectedColor: Int,
        swatchBackground: (Int, Boolean) -> Drawable,
        onSelected: (Int) -> Unit,
    ) {
        var currentColor = selectedColor
        lateinit var currentSwatch: View

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(6))
            isClickable = true
            setOnClickListener {
                showColorPicker(
                    title = "$groupTitle - ${option.title}",
                    palette = palette,
                    selectedColor = currentColor,
                    swatchBackground = swatchBackground,
                ) { color ->
                    currentColor = color
                    currentSwatch.background = swatchBackground(color, true)
                    onSelected(color)
                }
            }
            addView(TextView(context).apply {
                text = option.title
                textSize = 13.5f
                setTextColor(Color.BLACK)
                setSingleLine(true)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            currentSwatch = View(context).apply {
                background = swatchBackground(currentColor, true)
            }
            addView(currentSwatch, LinearLayout.LayoutParams(dp(30), dp(30)).apply { leftMargin = dp(12) })
        }
        parent.addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (row.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(1), 0, dp(1))
        }
    }

    private fun showColorPicker(
        title: String,
        palette: List<Int>,
        selectedColor: Int,
        swatchBackground: (Int, Boolean) -> Drawable,
        onSelected: (Int) -> Unit,
    ) {
        lateinit var dialog: AlertDialog
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(14))
            addView(TextView(context).apply {
                text = title
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(12))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = "Choose colour"
                textSize = 12.5f
                setTextColor(Color.rgb(110, 110, 118))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(10))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(GridLayout(context).apply {
                columnCount = 4
                gravity = Gravity.CENTER
                colorChoices(palette).forEach { choice ->
                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        background = if (choice.color == selectedColor) {
                            AppDrawables.borderRect(Color.rgb(239, 246, 255), blue, 1.2f, dp(10).toFloat())
                        } else {
                            AppDrawables.roundedRect(Color.TRANSPARENT, dp(10).toFloat())
                        }
                        setPadding(dp(4), dp(6), dp(4), dp(5))
                        addView(View(context).apply {
                            background = swatchBackground(choice.color, choice.color == selectedColor)
                        }, LinearLayout.LayoutParams(dp(34), dp(34)))
                        addView(TextView(context).apply {
                            text = choice.name
                            textSize = 10.5f
                            setTextColor(Color.rgb(70, 70, 76))
                            gravity = Gravity.CENTER
                            setSingleLine(true)
                            ellipsize = TextUtils.TruncateAt.END
                            setPadding(0, dp(4), 0, 0)
                        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                        setOnClickListener {
                            onSelected(choice.color)
                            dialog.dismiss()
                        }
                    }, GridLayout.LayoutParams().apply {
                        width = dp(70)
                        height = dp(66)
                        setMargins(dp(3), dp(3), dp(3), dp(3))
                    })
                }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = "Cancel"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(blue)
                gravity = Gravity.CENTER
                setPadding(0, dp(16), 0, 0)
                setOnClickListener { dialog.dismiss() }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        dialog = AlertDialog.Builder(context)
            .setView(content)
            .create()
        dialog.show()
    }

    private fun colorChoices(palette: List<Int>): List<ColorChoice> =
        palette.distinct().map { color -> ColorChoice(color, colorName(color)) }

    private fun colorName(color: Int): String =
        when (color) {
            Color.rgb(255, 132, 28) -> "Orange"
            Color.rgb(0, 122, 255) -> "Blue"
            Color.rgb(0, 166, 90) -> "Green"
            Color.rgb(142, 68, 173) -> "Purple"
            Color.rgb(121, 85, 72) -> "Brown"
            Color.rgb(218, 55, 48) -> "Red"
            Color.rgb(90, 200, 250) -> "Sky"
            Color.rgb(255, 204, 0) -> "Yellow"
            Color.rgb(52, 199, 89) -> "Mint"
            Color.rgb(0, 150, 136) -> "Teal"
            Color.rgb(88, 86, 214) -> "Indigo"
            Color.rgb(255, 45, 85) -> "Pink"
            Color.rgb(255, 149, 0) -> "Amber"
            Color.rgb(175, 82, 222) -> "Violet"
            Color.rgb(100, 210, 255) -> "Aqua"
            Color.rgb(48, 176, 199) -> "Cyan"
            Color.rgb(174, 174, 178) -> "Silver"
            Color.rgb(99, 99, 102) -> "Grey"
            Color.rgb(44, 44, 46) -> "Graphite"
            Color.rgb(162, 132, 94) -> "Tan"
            else -> "Custom"
        }

    fun <T> segmented(
        parent: LinearLayout,
        options: List<T>,
        selected: T,
        title: (T) -> String,
        onSelected: (T) -> Unit,
    ) {
        var current = selected
        val row = LinearLayout(context).apply rowLayout@{
            orientation = LinearLayout.HORIZONTAL
            background = AppDrawables.roundedRect(Color.rgb(232, 232, 236), dp(16).toFloat())
            options.forEach { option ->
                addView(TextView(context).apply {
                    text = title(option)
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setPadding(0, dp(8), 0, dp(8))
                    setOnClickListener {
                        current = option
                        refreshSegmentedSelection(this@rowLayout, options, current)
                        onSelected(option)
                    }
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
        }
        refreshSegmentedSelection(row, options, current)
        parent.addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun <T> refreshSegmentedSelection(row: LinearLayout, options: List<T>, selected: T) {
        options.forEachIndexed { index, option ->
            val child = row.getChildAt(index) as? TextView ?: return@forEachIndexed
            val isSelected = option == selected
            child.setTextColor(if (isSelected) Color.WHITE else blue)
            child.background = if (isSelected) AppDrawables.roundedRect(blue, dp(14).toFloat()) else null
        }
    }
}
