package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.widget.EditText
import android.widget.ImageView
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
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        parent.sectionHeading("Saved Waypoints")
        if (waypoints.isEmpty()) {
            parent.sectionText("No saved waypoints yet.")
        } else {
            waypoints.forEach { waypoint ->
                parent.waypointRow(waypoint, subtitle, onGoTo, onRename, onDelete)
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

    fun promptRename(waypoint: SavedWaypoint, onRename: (SavedWaypoint, String) -> Unit) {
        val input = EditText(context).apply {
            setText(waypoint.name)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Rename Waypoint",
            input = input,
            primaryTitle = "Rename",
            onPrimary = { onRename(waypoint, input.text.toString()) },
        )
    }

    fun confirmDelete(waypoint: SavedWaypoint, onDelete: (SavedWaypoint) -> Unit) {
        panelDialogHost.showActionDialog(
            title = "Delete Waypoint?",
            message = "Remove \"${waypoint.name}\"?",
            actions = listOf(
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(waypoint) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun LinearLayout.waypointRow(
        waypoint: SavedWaypoint,
        subtitle: (SavedWaypoint) -> String,
        onGoTo: (SavedWaypoint) -> Unit,
        onRename: (SavedWaypoint) -> Unit,
        onDelete: (SavedWaypoint) -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = waypoint.name
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = subtitle(waypoint)
                textSize = 13f
                setTextColor(Color.rgb(140, 140, 145))
                setPadding(0, dp(2), 0, 0)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        row.addView(textColumn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(waypointIconButton(WaypointRowIcon.GoTo, "Go To ${waypoint.name}", blue) { onGoTo(waypoint) })
        row.addView(waypointIconButton(WaypointRowIcon.Rename, "Rename ${waypoint.name}", blue) { onRename(waypoint) })
        row.addView(waypointIconButton(WaypointRowIcon.Delete, "Delete ${waypoint.name}", Color.rgb(218, 55, 48)) { onDelete(waypoint) })
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun waypointIconButton(
        icon: WaypointRowIcon,
        description: String,
        color: Int,
        onClick: () -> Unit,
    ): ImageView =
        ImageView(context).apply {
            setImageBitmap(waypointIconBitmap(icon, dp(18), color))
            contentDescription = description
            background = AppDrawables.ovalButtonBackground(dp(1))
            setPadding(dp(5))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(dp(29), dp(29)).apply {
                leftMargin = dp(4)
            }
        }

    private fun waypointIconBitmap(icon: WaypointRowIcon, size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = size * 0.095f
            style = Paint.Style.STROKE
        }
        val w = size.toFloat()

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = canvas.drawLine(x1, y1, x2, y2, paint)

        when (icon) {
            WaypointRowIcon.GoTo -> {
                paint.style = Paint.Style.FILL
                val arrow = Path().apply {
                    moveTo(w * 0.50f, w * 0.10f)
                    lineTo(w * 0.78f, w * 0.86f)
                    lineTo(w * 0.50f, w * 0.72f)
                    lineTo(w * 0.22f, w * 0.86f)
                    close()
                }
                canvas.drawPath(arrow, paint)
            }
            WaypointRowIcon.Rename -> {
                line(w * 0.18f, w * 0.30f, w * 0.56f, w * 0.30f)
                line(w * 0.18f, w * 0.48f, w * 0.46f, w * 0.48f)
                line(w * 0.18f, w * 0.66f, w * 0.36f, w * 0.66f)
                line(w * 0.52f, w * 0.76f, w * 0.78f, w * 0.50f)
                line(w * 0.70f, w * 0.42f, w * 0.86f, w * 0.58f)
                line(w * 0.47f, w * 0.82f, w * 0.58f, w * 0.78f)
            }
            WaypointRowIcon.Delete -> {
                val body = RectF(w * 0.28f, w * 0.34f, w * 0.72f, w * 0.82f)
                canvas.drawRoundRect(body, w * 0.05f, w * 0.05f, paint)
                line(w * 0.22f, w * 0.28f, w * 0.78f, w * 0.28f)
                line(w * 0.40f, w * 0.20f, w * 0.60f, w * 0.20f)
                line(w * 0.42f, w * 0.44f, w * 0.42f, w * 0.72f)
                line(w * 0.58f, w * 0.44f, w * 0.58f, w * 0.72f)
            }
        }
        return bitmap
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

    private fun LinearLayout.sectionHeading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(92, 92, 98))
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

private enum class WaypointRowIcon {
    GoTo,
    Rename,
    Delete,
}
