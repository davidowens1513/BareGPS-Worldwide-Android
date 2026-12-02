package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.text.TextUtils
import android.text.format.Formatter
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import java.io.File

class SavedGpxDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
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
        parent.sectionText("Open, share, rename, or delete previously saved GPX files.")
        parent.sectionText("Total saved: ${Formatter.formatFileSize(context, items.sumOf { it.file.length() })}")
        if (items.isEmpty()) {
            parent.sectionText("No saved GPX files yet.")
        } else {
            items.forEach { item ->
                parent.savedGpxRow(item, onOpen, onShare, onRename, onDelete)
            }
        }
    }

    fun promptRename(file: File, onRename: (File, String) -> Unit) {
        val input = EditText(context).apply {
            setText(file.nameWithoutExtension)
            selectAll()
            hint = "Recording name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Rename GPX File",
            message = "Enter a new name for this GPX file.",
            input = input,
            primaryTitle = "Rename",
            onPrimary = { onRename(file, input.text.toString()) },
        )
    }

    fun confirmDelete(file: File, onDelete: (File) -> Unit) {
        panelDialogHost.showActionDialog(
            title = "Confirm Delete?",
            message = "Delete ${file.nameWithoutExtension}?",
            actions = listOf(
                PanelDialogAction("Yes", PanelDialogActionRole.Destructive) { onDelete(file) },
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
            setPadding(dp(12), dp(10), dp(8), dp(10))
            minimumHeight = dp(54)
            isClickable = true
            isFocusable = true
            setOnClickListener { showActions(item, onOpen, onShare, onRename, onDelete) }
        }
        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = item.title
                textSize = 15f
                typeface = Typeface.DEFAULT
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
                maxLines = 2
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
            contentDescription = "Actions for ${item.title}"
        }, LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.MATCH_PARENT))
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        addView(android.view.View(context).apply {
            setBackgroundColor(Color.rgb(229, 229, 234))
        }, LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
    }

    private fun showActions(
        item: SavedGpxFileListItem,
        onOpen: (File) -> Unit,
        onShare: (File) -> Unit,
        onRename: (File) -> Unit,
        onDelete: (File) -> Unit,
    ) {
        panelDialogHost.showActionDialog(
            title = item.title,
            actions = listOf(
                PanelDialogAction("Open") { onOpen(item.file) },
                PanelDialogAction("Share") { onShare(item.file) },
                PanelDialogAction("Rename") { onRename(item.file) },
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(item.file) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun LinearLayout.sectionText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(140, 140, 145))
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(6), 0, dp(6))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }
}
