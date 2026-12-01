package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

class FilesDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(
        parent: LinearLayout,
        hasImportedGpx: Boolean,
        onImportGpx: () -> Unit,
        onSavedGpxFiles: () -> Unit,
        onSaveImportedGpx: () -> Unit,
        onClearImportedGpx: () -> Unit,
        onWaypointCollections: () -> Unit,
        onWaypoints: () -> Unit,
    ) {
        parent.card {
            heading("GPX Files")
            actionLink("Import GPX Track", onImportGpx)
            actionLink("Saved GPX Files", onSavedGpxFiles)
        }
        parent.card {
            heading("Displayed GPX")
            actionLink("Save Imported GPX", onSaveImportedGpx, enabled = hasImportedGpx)
            actionLink("Clear Imported GPX", onClearImportedGpx, enabled = hasImportedGpx)
        }
        parent.card {
            heading("Waypoints")
            actionLink("Waypoint Collections", onWaypointCollections)
            actionLink("My Waypoints", onWaypoints)
        }
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
            build()
        }
        addView(card, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        (card.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(8), 0, dp(8))
    }

    private fun LinearLayout.heading(title: String) = addView(TextView(context).apply {
        text = title
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.BLACK)
        setPadding(0, dp(4), 0, dp(6))
    })

    private fun LinearLayout.actionLink(title: String, onClick: () -> Unit, enabled: Boolean = true): TextView {
        val link = TextView(context).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.4f
        }
        addView(link)
        return link
    }
}
