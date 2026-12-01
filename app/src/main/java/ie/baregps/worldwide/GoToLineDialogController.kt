package ie.baregps.worldwide

import android.app.AlertDialog
import android.location.Location
import ie.baregps.worldwide.core.GeoPoint

class GoToLineDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val goToDialogBuilder: GoToDialogBuilder,
    private val target: () -> GoToTarget?,
    private val latestLocation: () -> Location?,
    private val distanceText: (Double) -> String,
    private val bearingText: (Double, Double, Double, Double) -> String,
    private val clearTarget: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    fun show() {
        val currentTarget = target() ?: return
        val detail = GoToDisplay.lineDetail(
            current = latestLocation()?.let { GeoPoint(it.latitude, it.longitude) },
            target = currentTarget,
            distanceText = distanceText,
            bearingText = bearingText,
        )
        var dialog: AlertDialog? = null
        dialog = panelDialogHost.showPanelDialog("Go To") {
            goToDialogBuilder.buildLineActions(
                parent = this,
                title = GoToDisplay.lineTitle(currentTarget),
                detail = detail,
                onKeep = {
                    dialog?.dismiss()
                },
                onCancel = {
                    clearTarget()
                    dialog?.dismiss()
                },
            )
        }
        onShown(dialog)
    }
}
