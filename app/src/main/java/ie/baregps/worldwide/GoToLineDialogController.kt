package ie.baregps.worldwide

import android.app.AlertDialog

class GoToLineDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val target: () -> GoToTarget?,
    private val openCompass: () -> Unit,
    private val clearTarget: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    fun show() {
        val currentTarget = target() ?: return
        val dialog = panelDialogHost.showActionDialog(
            title = "GoTo ${currentTarget.title}",
            actions = listOf(
                PanelDialogAction("Keep GoTo") {},
                PanelDialogAction("Open Compass") { openCompass() },
                PanelDialogAction("Cancel GoTo", PanelDialogActionRole.Destructive) { clearTarget() },
            ),
        )
        onShown(dialog)
    }
}
