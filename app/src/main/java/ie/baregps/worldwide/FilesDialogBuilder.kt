package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class FilesDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(
        parent: LinearLayout,
        onImportGpx: () -> Unit,
        onSavedGpxFiles: () -> Unit,
        onSaveImportedGpx: () -> Unit,
        onClearImportedGpx: () -> Unit,
        onImportWaypointCollections: () -> Unit,
        onWaypointCollections: () -> Unit,
        onWaypoints: () -> Unit,
    ) {
        parent.heading("GPX Files")
        parent.actionButton("Import GPX Track", onImportGpx)
        parent.actionButton("Saved GPX Files", onSavedGpxFiles)
        parent.heading("Displayed GPX")
        parent.actionButton("Save Imported GPX", onSaveImportedGpx)
        parent.actionButton("Clear Imported GPX", onClearImportedGpx)
        parent.heading("Waypoints")
        parent.actionButton("Import Waypoint Collections", onImportWaypointCollections)
        parent.actionButton("Waypoint Collections", onWaypointCollections)
        parent.actionButton("My Waypoints", onWaypoints)
    }

    private fun LinearLayout.heading(title: String) = addView(TextView(context).apply {
        text = title
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.rgb(92, 92, 98))
        gravity = Gravity.START
        setPadding(0, dp(10), 0, dp(4))
    }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

    private fun LinearLayout.actionButton(title: String, onClick: () -> Unit) {
        val button = TextView(context).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        addView(button, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (button.layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(10)
        }
    }
}
