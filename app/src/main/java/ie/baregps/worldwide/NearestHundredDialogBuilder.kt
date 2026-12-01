package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import org.maplibre.android.geometry.LatLng

class NearestHundredDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val panelDialogHost: PanelDialogHost,
) {
    fun buildSetup(
        parent: LinearLayout,
        statusText: String,
        onSetFromCurrentPosition: () -> Unit,
        onSetFromMapCentre: () -> Unit,
        onSetFromGridReference: () -> Unit,
    ) {
        parent.card {
            heading("Nearest 100")
            sectionText(statusText)
            blueButton("Set from Current Position", onSetFromCurrentPosition)
            blueButton("Set from Map Centre", onSetFromMapCentre)
            actionLink("Set from Grid Reference", onSetFromGridReference)
        }
    }

    fun promptGridReference(
        coordinateForIrishGridReference: (String) -> LatLng?,
        onInvalidReference: () -> Unit,
        onSetReference: (LatLng) -> Unit,
    ) {
        val input = EditText(context).apply {
            hint = "Example: V 80300 84400"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Nearest 100 Grid Reference",
            input = input,
            primaryTitle = "Set",
            onPrimary = {
                val coordinate = coordinateForIrishGridReference(input.text.toString())
                if (coordinate == null) {
                    onInvalidReference()
                } else {
                    onSetReference(coordinate)
                }
            },
        )
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, dp(12))
        }
    }

    private fun LinearLayout.heading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setPadding(0, dp(10), 0, dp(6))
        })
    }

    private fun LinearLayout.sectionText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(140, 140, 145))
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(8), 0, dp(8))
        })
    }

    private fun LinearLayout.actionLink(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
        })
    }

    private fun LinearLayout.blueButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(blue, dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }
}
