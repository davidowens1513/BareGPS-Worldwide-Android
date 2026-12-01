package ie.baregps.worldwide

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
