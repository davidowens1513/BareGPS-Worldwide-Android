package ie.baregps.worldwide

import android.app.AlertDialog
import android.location.Location
import android.util.TypedValue
import android.view.Gravity
import ie.baregps.worldwide.core.GeoPoint

class GoToCompassDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val builder: GoToCompassDialogBuilder,
    private val headingController: GoToHeadingController,
    private val target: () -> GoToTarget?,
    private val latestLocation: () -> Location?,
    private val lineColor: () -> Int,
    private val distanceFormatter: (Double) -> String,
    private val cancelGoTo: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    private var dialog: AlertDialog? = null
    private var views: GoToCompassViews? = null

    fun show() {
        val currentTarget = target() ?: return
        dialog?.dismiss()
        val shownDialog = panelDialogHost.showPanelDialog(title = "Go To") {
            views = builder.build(
                parent = this,
                target = currentTarget,
                lineColor = lineColor(),
                onLiveBoxTapped = { showActions(currentTarget) },
            )
        }
        dialog = shownDialog
        onShown(shownDialog)
        shownDialog.setOnDismissListener {
            headingController.stop()
            views = null
            if (dialog === shownDialog) dialog = null
        }
        headingController.start()
        update()
    }

    fun update() {
        val currentTarget = target() ?: return
        val currentViews = views ?: return
        val presentation = GoToNavigation.presentation(
            current = latestLocation()?.let { GeoPoint(it.latitude, it.longitude) },
            target = currentTarget,
            headingDegrees = headingController.headingDegrees,
            compassAvailable = headingController.compassAvailable,
            distanceFormatter = distanceFormatter,
        )
        currentViews.bearingValue.setFittedSingleLineText(presentation.bearingText, 36f)
        currentViews.bearingValue.setTextColor(lineColor())
        if (headingController.compassAvailable) {
            currentViews.headingValue.setSingleLine(true)
            currentViews.headingValue.maxLines = 1
            currentViews.headingValue.setFittedSingleLineText(presentation.headingText, 36f)
        } else {
            currentViews.headingValue.setSingleLine(false)
            currentViews.headingValue.maxLines = 2
            currentViews.headingValue.gravity = Gravity.CENTER
            currentViews.headingValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            currentViews.headingValue.text = "No Compass\nDetected"
        }
        currentViews.distanceValue.setFittedSingleLineText(presentation.distanceText, 26f)
        currentViews.compass.update(
            targetRotationDegrees = presentation.targetRotationDegrees,
            northRotationDegrees = presentation.northRotationDegrees,
            targetColor = lineColor(),
        )
    }

    fun dismiss() {
        dialog?.dismiss()
    }

    fun pause() {
        headingController.stop()
    }

    fun resume() {
        if (dialog?.isShowing == true) headingController.start()
    }

    private fun showActions(currentTarget: GoToTarget) {
        panelDialogHost.showActionDialog(
            title = currentTarget.title,
            actions = listOf(
                PanelDialogAction("Cancel Go To", PanelDialogActionRole.Destructive) {
                    dialog?.dismiss()
                    cancelGoTo()
                },
                PanelDialogAction("Close", PanelDialogActionRole.Cancel) {},
            ),
        )
    }
}
