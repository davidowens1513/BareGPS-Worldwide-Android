package ie.baregps.worldwide

import android.app.AlertDialog
import java.io.File

class SavedGpxFilesDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val savedGpxDialogBuilder: SavedGpxDialogBuilder,
    private val items: () -> List<SavedGpxFileListItem>,
    private val onEmpty: () -> Unit,
    private val onOpen: (File) -> Unit,
    private val onShare: (File) -> Unit,
    private val onRename: (File) -> Unit,
    private val onDelete: (File) -> Unit,
) {
    private var dialog: AlertDialog? = null

    fun show(onShown: (AlertDialog) -> Unit) {
        val currentItems = items()
        if (currentItems.isEmpty()) {
            onEmpty()
            return
        }
        dialog = panelDialogHost.showPanelDialog(title = "Saved GPX Files") {
            savedGpxDialogBuilder.build(
                parent = this,
                items = currentItems,
                onOpen = onOpen,
                onShare = onShare,
                onRename = onRename,
                onDelete = onDelete,
            )
        }.also { shownDialog ->
            onShown(shownDialog)
            shownDialog.setOnDismissListener {
                if (dialog === shownDialog) dialog = null
            }
        }
    }

    fun refresh(onShown: (AlertDialog) -> Unit) {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
        }
        show(onShown)
    }
}
