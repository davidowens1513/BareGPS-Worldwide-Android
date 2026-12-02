package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.core.widget.doAfterTextChanged
import ie.baregps.worldwide.core.GridCoordinateFormatter
import ie.baregps.worldwide.core.GridCoordinateSystem
import ie.baregps.worldwide.core.ParsedGridCoordinateInput

class GoToCoordinatesDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(parent: LinearLayout, initialSystem: GridCoordinateSystem, onGoTo: (ParsedGridCoordinateInput) -> Unit) {
        var selectedSystem = initialSystem
        val input = EditText(context).apply {
            hint = "Enter grid reference or coordinates"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            imeOptions = EditorInfo.IME_ACTION_GO
            setSingleLine(true)
            textSize = 16f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = AppDrawables.borderRect(Color.WHITE, Color.rgb(198, 198, 204), 1f, dp(8).toFloat())
        }
        val systems = GridCoordinateSystem.entries
        val formatButton = TextView(context).apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(10).toFloat())
            setPadding(dp(12), dp(11), dp(12), dp(11))
            isClickable = true
            isFocusable = true
        }
        val error = TextView(context).apply {
            textSize = 13f
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.START
            visibility = View.GONE
            setPadding(0, dp(7), 0, 0)
        }
        fun clearError() {
            error.text = ""
            error.visibility = View.GONE
        }
        fun updateFormatButton() {
            formatButton.text = "${selectedSystem.title}    ⌄"
            formatButton.contentDescription = "Grid format, ${selectedSystem.title} selected"
        }
        fun showFormatMenu() {
            PopupMenu(context, formatButton).apply {
                systems.forEachIndexed { index, system ->
                    menu.add(1, index, index, system.title).apply {
                        isCheckable = true
                        isChecked = system == selectedSystem
                    }
                }
                menu.setGroupCheckable(1, true, true)
                setOnMenuItemClickListener { item ->
                    selectedSystem = systems[item.itemId]
                    updateFormatButton()
                    clearError()
                    true
                }
                show()
            }
        }
        val submit = {
            val parsed = GridCoordinateFormatter.parse(input.text.toString(), selectedSystem)
            if (parsed == null) {
                error.text = "Enter a valid reference in ${selectedSystem.title} format."
                error.visibility = View.VISIBLE
                error.announceForAccessibility(error.text)
            } else {
                onGoTo(parsed)
            }
        }
        updateFormatButton()
        formatButton.setOnClickListener { showFormatMenu() }
        input.doAfterTextChanged { clearError() }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                submit()
                true
            } else {
                false
            }
        }

        parent.addView(
            input,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(46)),
        )
        parent.addView(TextView(context).apply {
            text = "Grid format"
            textSize = 13f
            typeface = Typeface.DEFAULT
            setTextColor(Color.rgb(99, 99, 102))
            setPadding(0, dp(12), 0, dp(6))
        })
        parent.addView(formatButton, LinearLayout.LayoutParams.MATCH_PARENT, dp(46))
        parent.addView(error, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        parent.addView(TextView(context).apply {
            text = "Go To"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(blue, dp(14).toFloat())
            setPadding(0, dp(14), 0, dp(14))
            setOnClickListener { submit() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(12)
        })
    }
}
