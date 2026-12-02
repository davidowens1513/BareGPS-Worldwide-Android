package ie.baregps.worldwide

class SavedGpxFileActionCoordinator(
    private val dismissLatestPanel: () -> Unit,
    private val dismissGpxHandlingDialog: () -> Unit,
) {
    fun open(action: () -> Unit) {
        dismissLatestPanel()
        dismissGpxHandlingDialog()
        action()
    }
}
