package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.core.GridCoordinateFormatter
import ie.baregps.worldwide.core.GridCoordinateSystem
import ie.baregps.worldwide.core.ParsedGridCoordinateInput

class GoToCoordinatesDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(parent: LinearLayout, initialSystem: GridCoordinateSystem, onGoTo: (ParsedGridCoordinateInput) -> Unit) {
        val input = EditText(context).apply {
            hint = example(initialSystem)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setSingleLine(true)
            textSize = 16f
            setPadding(dp(10))
            background = AppDrawables.borderRect(Color.WHITE, Color.rgb(198, 198, 204), 1f, dp(8).toFloat())
        }
        val systems = GridCoordinateSystem.entries
        val spinner = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, systems.map { it.title })
            setSelection(systems.indexOf(initialSystem))
        }
        val error = TextView(context).apply {
            textSize = 13f
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.CENTER
        }
        spinner.onItemSelectedListener = SimpleItemSelectedListener { position -> input.hint = example(systems[position]) }
        parent.addView(TextView(context).apply {
            text = "Enter a coordinate or grid reference, then choose its format."
            textSize = 13.5f
            setTextColor(Color.rgb(88, 88, 94))
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(12))
        })
        parent.addView(input, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        parent.addView(spinner, LinearLayout.LayoutParams.MATCH_PARENT, dp(52))
        parent.addView(error, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        parent.addView(TextView(context).apply {
            text = "Go To"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(14))
            setOnClickListener {
                val system = systems[spinner.selectedItemPosition]
                val parsed = GridCoordinateFormatter.parse(input.text.toString(), system)
                if (parsed == null) error.text = "Enter a valid ${system.title} reference." else onGoTo(parsed)
            }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun example(system: GridCoordinateSystem): String = when (system) {
        GridCoordinateSystem.IrishGrid -> "V 80300 84400"
        GridCoordinateSystem.BritishNationalGrid -> "TQ 30000 80000"
        GridCoordinateSystem.Itm -> "ITM 715830 734697"
        GridCoordinateSystem.LatitudeLongitude -> "53.34980, -6.26030"
        GridCoordinateSystem.Utm -> "29U 682900 5912000"
        GridCoordinateSystem.Mgrs -> "29U PV 82900 12000"
    }
}
