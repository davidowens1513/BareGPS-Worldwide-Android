package ie.baregps.worldwide

import android.app.AlertDialog

class WaypointsDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val waypointDialogBuilder: WaypointDialogBuilder,
    private val waypoints: () -> List<SavedWaypoint>,
    private val subtitle: (SavedWaypoint) -> String,
    private val onOpen: (SavedWaypoint) -> Unit,
    private val onGoTo: (SavedWaypoint) -> Unit,
    private val onRename: (SavedWaypoint) -> Unit,
    private val onDelete: (SavedWaypoint) -> Unit,
) {
    private var dialog: AlertDialog? = null

    fun show(onShown: (AlertDialog) -> Unit) {
        dialog = panelDialogHost.showPanelDialog(title = "My Waypoints") {
            waypointDialogBuilder.buildWaypoints(
                parent = this,
                waypoints = waypoints(),
                subtitle = subtitle,
                onOpen = onOpen,
                onGoTo = onGoTo,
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

    fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }

    fun refresh(onShown: (AlertDialog) -> Unit) {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
            show(onShown)
        }
    }
}
