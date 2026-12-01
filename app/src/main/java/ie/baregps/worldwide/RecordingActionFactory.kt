package ie.baregps.worldwide

class RecordingActionFactory(
    private val primaryColor: Int,
    private val destructiveColor: Int,
    private val onStart: () -> Unit,
    private val onStop: () -> Unit,
    private val onSave: () -> Unit,
    private val onDiscard: () -> Unit,
    private val onRecordingUiChanged: () -> Unit,
) {
    fun actions(): List<RecordingAction> = listOf(
        RecordingAction("Start", true, primaryColor) {
            onStart()
            onRecordingUiChanged()
        },
        RecordingAction("Stop", false, destructiveColor) {
            onStop()
            onRecordingUiChanged()
        },
        RecordingAction("Save", false, primaryColor) {
            onSave()
            onRecordingUiChanged()
        },
        RecordingAction("Discard", false, destructiveColor) {
            onDiscard()
        },
    )
}
