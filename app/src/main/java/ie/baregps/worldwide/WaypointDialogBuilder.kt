package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import org.maplibre.android.geometry.LatLng

class WaypointDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val panelDialogHost: PanelDialogHost,
) {
    fun buildWaypoints(
        parent: LinearLayout,
        waypoints: List<SavedWaypoint>,
        subtitle: (SavedWaypoint) -> String,
        onOpen: (SavedWaypoint) -> Unit,
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        parent.sectionText("Saved waypoints. Open them on the map, use Go To, rename, or delete.")
        if (waypoints.isEmpty()) {
            parent.sectionText("No saved waypoints yet.")
        } else {
            waypoints.forEach { waypoint ->
                parent.waypointRow(waypoint, subtitle, onOpen, onGoTo, onRename, onDelete)
            }
        }
    }

    fun buildCollections(
        parent: LinearLayout,
        collections: List<WaypointCollection>,
        showsAll: Boolean,
        onShowAll: () -> Unit,
        onOpen: (WaypointCollection) -> Unit,
    ) {
        parent.sectionText("Named waypoint collections. Open one to view, show, export, rename, or delete it.")
        parent.actionLink(if (showsAll) "Showing All Collections" else "Show All Collections", onShowAll)
        if (collections.isEmpty()) {
            parent.sectionText("No waypoint collections yet. Import one from Files.")
        } else {
            collections.forEach { collection ->
                val count = collection.waypoints.size
                parent.listRow(
                    title = collection.name,
                    subtitle = "$count ${if (count == 1) "waypoint" else "waypoints"}",
                    contentDescription = "Actions for ${collection.name}",
                    onClick = { onOpen(collection) },
                )
            }
        }
    }

    fun buildMapPointActions(
        parent: LinearLayout,
        reference: String,
        onGoTo: () -> Unit,
        onSaveWaypoint: () -> Unit,
        onCancel: () -> Unit,
    ) {
        parent.card {
            addView(TextView(context).apply {
                text = reference
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER
                includeFontPadding = false
                setPadding(0, dp(2), 0, dp(6))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = "Choose what to do with this point."
                textSize = 13f
                setTextColor(Color.rgb(92, 92, 98))
                gravity = Gravity.CENTER
                includeFontPadding = false
                setPadding(0, 0, 0, dp(8))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            actionLink("Go To", onGoTo)
            actionLink("Save Waypoint", onSaveWaypoint)
            actionLink("Cancel", onCancel)
        }
    }

    fun promptSave(coordinate: LatLng, defaultName: String, onSave: (String, LatLng) -> Unit) {
        val input = EditText(context).apply {
            setText(defaultName)
            hint = "Waypoint name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Save Waypoint",
            input = input,
            primaryTitle = "Save",
            onPrimary = { onSave(input.text.toString(), coordinate) },
        )
    }

    fun showWaypointActions(
        waypoint: SavedWaypoint,
        subtitle: String,
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        panelDialogHost.showActionDialog(
            title = waypoint.name,
            message = subtitle,
            actions = listOf(
                PanelDialogAction("Go To") { onGoTo(waypoint) },
                PanelDialogAction("Rename") { onRename(waypoint) },
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(waypoint) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun showWaypointListActions(
        waypoint: SavedWaypoint,
        subtitle: String,
        onOpen: (SavedWaypoint) -> Unit,
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        panelDialogHost.showActionDialog(
            title = waypoint.name,
            message = subtitle,
            actions = listOf(
                PanelDialogAction("Open on Map") { onOpen(waypoint) },
                PanelDialogAction("Go To") { onGoTo(waypoint) },
                PanelDialogAction("Rename") { onRename(waypoint) },
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(waypoint) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    fun promptRename(waypoint: SavedWaypoint, onRename: (SavedWaypoint, String) -> Unit) {
        val input = EditText(context).apply {
            setText(waypoint.name)
            hint = "Waypoint name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Rename Waypoint",
            input = input,
            primaryTitle = "Save",
            onPrimary = { onRename(waypoint, input.text.toString()) },
        )
    }

    private fun LinearLayout.waypointRow(
        waypoint: SavedWaypoint,
        subtitle: (SavedWaypoint) -> String,
        onOpen: (SavedWaypoint) -> Unit,
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        listRow(
            title = waypoint.name,
            subtitle = subtitle(waypoint),
            contentDescription = "Actions for ${waypoint.name}",
            onClick = {
                showWaypointListActions(waypoint, subtitle(waypoint), onOpen, onGoTo, onRename, onDelete)
            },
        )
    }

    private fun LinearLayout.listRow(
        title: String,
        subtitle: String,
        contentDescription: String,
        onClick: () -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(8), dp(10))
            minimumHeight = dp(54)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = title
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = subtitle
                textSize = 13f
                setTextColor(Color.rgb(140, 140, 145))
                setPadding(0, dp(2), 0, 0)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        row.addView(textColumn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(TextView(context).apply {
            text = "›"
            textSize = 26f
            setTextColor(Color.rgb(174, 174, 178))
            gravity = Gravity.CENTER
            includeFontPadding = false
            this.contentDescription = contentDescription
        }, LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.MATCH_PARENT))
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        addView(android.view.View(context).apply {
            setBackgroundColor(Color.rgb(229, 229, 234))
        }, LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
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

    private fun LinearLayout.sectionText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(140, 140, 145))
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(8), 0, dp(8))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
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
