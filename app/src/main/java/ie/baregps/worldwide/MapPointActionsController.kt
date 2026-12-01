package ie.baregps.worldwide

import android.app.AlertDialog
import org.maplibre.android.geometry.LatLng

class MapPointActionsController(
    private val panelDialogHost: PanelDialogHost,
    private val waypointDialogBuilder: WaypointDialogBuilder,
    private val onShown: (AlertDialog) -> Unit,
    private val onGoTo: (LatLng) -> Unit,
    private val onSaveWaypoint: (LatLng) -> Unit,
) {
    fun show(coordinate: LatLng, reference: String) {
        lateinit var dialog: AlertDialog
        dialog = panelDialogHost.showPanelDialog("Map Point") {
            waypointDialogBuilder.buildMapPointActions(
                parent = this,
                reference = reference,
                onGoTo = {
                    dialog.dismiss()
                    onGoTo(coordinate)
                },
                onSaveWaypoint = {
                    dialog.dismiss()
                    onSaveWaypoint(coordinate)
                },
                onCancel = { dialog.dismiss() },
            )
        }
        onShown(dialog)
    }
}
