package ie.baregps.ireland

class SavedWaypointActionCoordinator(
    private val dismissWaypointsDialog: () -> Unit,
    private val dismissGpxHandlingDialog: () -> Unit,
) {
    fun goTo(action: () -> Unit) {
        dismissWaypointsDialog()
        dismissGpxHandlingDialog()
        action()
    }

    fun edit(action: () -> Unit) {
        dismissWaypointsDialog()
        action()
    }
}
