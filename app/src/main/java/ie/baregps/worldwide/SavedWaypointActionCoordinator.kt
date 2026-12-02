package ie.baregps.worldwide

class SavedWaypointActionCoordinator(
    private val dismissWaypointsDialog: () -> Unit,
    private val dismissGpxHandlingDialog: () -> Unit,
) {
    fun goTo(action: () -> Unit) {
        dismissWaypointsDialog()
        dismissGpxHandlingDialog()
        action()
    }

    fun open(action: () -> Unit) {
        dismissWaypointsDialog()
        action()
    }

    fun edit(action: () -> Unit) {
        dismissWaypointsDialog()
        action()
    }
}
