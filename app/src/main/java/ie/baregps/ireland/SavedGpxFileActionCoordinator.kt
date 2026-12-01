package ie.baregps.ireland

class SavedGpxFileActionCoordinator(
    private val dismissLatestPanel: () -> Unit,
    private val dismissGpxHandlingDialog: () -> Unit,
) {
    fun run(action: () -> Unit) {
        dismissLatestPanel()
        dismissGpxHandlingDialog()
        action()
    }
}
