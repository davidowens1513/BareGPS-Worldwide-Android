package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
import java.io.File

class SavedGpxDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val panelDialogHost: PanelDialogHost,
) {
    fun build(
        parent: LinearLayout,
        items: List<SavedGpxFileListItem>,
        onOpen: (File) -> Unit,
        onShare: (File) -> Unit,
        onRename: (File) -> Unit,
        onDelete: (File) -> Unit,
    ) {
        parent.sectionHeading("Saved GPX Files")
        items.forEach { item ->
            parent.savedGpxRow(item, onOpen, onShare, onRename, onDelete)
        }
    }

    fun promptRename(file: File, onRename: (File, String) -> Unit) {
        val input = EditText(context).apply {
            setText(file.nameWithoutExtension)
            selectAll()
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Rename GPX",
            input = input,
            primaryTitle = "Rename",
            onPrimary = { onRename(file, input.text.toString()) },
        )
    }

    fun confirmDelete(file: File, onDelete: (File) -> Unit) {
        panelDialogHost.showActionDialog(
            title = "Delete GPX?",
            message = "Remove \"${file.nameWithoutExtension}\"?",
            actions = listOf(
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(file) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun LinearLayout.savedGpxRow(
        item: SavedGpxFileListItem,
        onOpen: (File) -> Unit,
        onShare: (File) -> Unit,
        onRename: (File) -> Unit,
        onDelete: (File) -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = item.title
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = item.subtitle
                textSize = 12.5f
                setTextColor(Color.rgb(104, 104, 112))
                setPadding(0, dp(4), 0, 0)
                includeFontPadding = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        row.addView(textColumn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(savedGpxIconButton(SavedGpxRowIcon.Open, "Open ${item.title}", blue) { onOpen(item.file) })
        row.addView(savedGpxIconButton(SavedGpxRowIcon.Rename, "Rename ${item.title}", blue) { onRename(item.file) })
        row.addView(savedGpxIconButton(SavedGpxRowIcon.Share, "Share ${item.title}", blue) { onShare(item.file) })
        row.addView(savedGpxIconButton(SavedGpxRowIcon.Delete, "Delete ${item.title}", Color.rgb(218, 55, 48)) { onDelete(item.file) })
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun savedGpxIconButton(
        icon: SavedGpxRowIcon,
        description: String,
        color: Int,
        onClick: () -> Unit,
    ): ImageView =
        ImageView(context).apply {
            setImageBitmap(savedGpxIconBitmap(icon, dp(18), color))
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

    private fun savedGpxIconBitmap(icon: SavedGpxRowIcon, size: Int, color: Int): Bitmap {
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
            SavedGpxRowIcon.Open -> {
                val bounds = RectF(w * 0.20f, w * 0.20f, w * 0.80f, w * 0.80f)
                canvas.drawRoundRect(bounds, w * 0.06f, w * 0.06f, paint)
                line(w * 0.35f, w * 0.50f, w * 0.64f, w * 0.50f)
                line(w * 0.54f, w * 0.40f, w * 0.64f, w * 0.50f)
                line(w * 0.54f, w * 0.60f, w * 0.64f, w * 0.50f)
            }
            SavedGpxRowIcon.Rename -> {
                line(w * 0.18f, w * 0.30f, w * 0.56f, w * 0.30f)
                line(w * 0.18f, w * 0.48f, w * 0.46f, w * 0.48f)
                line(w * 0.18f, w * 0.66f, w * 0.36f, w * 0.66f)
                line(w * 0.52f, w * 0.76f, w * 0.78f, w * 0.50f)
                line(w * 0.70f, w * 0.42f, w * 0.86f, w * 0.58f)
                line(w * 0.47f, w * 0.82f, w * 0.58f, w * 0.78f)
            }
            SavedGpxRowIcon.Share -> {
                canvas.drawCircle(w * 0.28f, w * 0.50f, w * 0.07f, paint)
                canvas.drawCircle(w * 0.70f, w * 0.28f, w * 0.07f, paint)
                canvas.drawCircle(w * 0.70f, w * 0.72f, w * 0.07f, paint)
                line(w * 0.34f, w * 0.47f, w * 0.64f, w * 0.32f)
                line(w * 0.34f, w * 0.53f, w * 0.64f, w * 0.68f)
            }
            SavedGpxRowIcon.Delete -> {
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
}

private enum class SavedGpxRowIcon {
    Open,
    Rename,
    Share,
    Delete,
}
