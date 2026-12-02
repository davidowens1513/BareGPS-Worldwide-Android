package ie.baregps.worldwide

import android.content.Context
import android.text.InputType
import android.widget.EditText
import androidx.core.view.setPadding

class CachedAreaDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val panelDialogHost: PanelDialogHost,
) {
    fun promptSaveArea(onSave: (String) -> Unit) {
        val input = EditText(context).apply {
            hint = "Snowdonia North"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Save Offline Area",
            message = "Name this cached area so it can be reloaded and shown on the map later.",
            input = input,
            primaryTitle = "Save Area",
            onPrimary = { onSave(input.text.toString()) },
        )
    }

    fun showAreaDialog(
        area: CachedOfflineArea,
        detailText: String,
        onRename: (CachedOfflineArea) -> Unit,
        onRetry: (CachedOfflineArea) -> Unit,
        onDelete: (CachedOfflineArea) -> Unit,
    ) {
        val primaryTitle = if (area.status == CachedAreaStatus.Ready) "Rename" else "Retry"
        panelDialogHost.showActionDialog(
            title = area.name,
            message = detailText,
            actions = listOf(
                PanelDialogAction(primaryTitle) {
                    if (area.status == CachedAreaStatus.Ready) onRename(area) else onRetry(area)
                },
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(area) },
                PanelDialogAction("Done", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    fun promptRename(area: CachedOfflineArea, onRename: (CachedOfflineArea, String) -> Unit) {
        val input = EditText(context).apply {
            setText(area.name)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Rename Cached Area",
            input = input,
            primaryTitle = "Rename",
            onPrimary = { onRename(area, input.text.toString()) },
        )
    }

    fun confirmDelete(area: CachedOfflineArea, onDelete: (CachedOfflineArea) -> Unit) {
        panelDialogHost.showActionDialog(
            title = "Delete Cached Area?",
            message = "Remove \"${area.name}\" from offline storage?",
            actions = listOf(
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { onDelete(area) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    fun confirmDeleteAll(onDeleteAll: () -> Unit) {
        panelDialogHost.showActionDialog(
            title = "Delete All Cached Areas?",
            message = "Remove all offline cached areas from this device?",
            actions = listOf(
                PanelDialogAction("Delete All", PanelDialogActionRole.Destructive) { onDeleteAll() },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }
}
