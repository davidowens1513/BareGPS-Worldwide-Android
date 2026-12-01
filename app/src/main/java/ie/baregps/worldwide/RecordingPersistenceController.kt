package ie.baregps.worldwide

import android.location.Location
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordingPersistenceController(
    private val panelDialogHost: PanelDialogHost,
    private val recordingSession: RecordingSession,
    private val recordingServiceController: RecordingServiceController,
    private val breadcrumbTrailState: BreadcrumbTrailState,
    private val gpxDialogBuilder: GpxDialogBuilder,
    private val gpxStorage: GpxFileStore,
    private val stopTrailRecording: () -> Unit,
    private val setLatestLocation: (Location) -> Unit,
    private val updateCurrentLocationMarker: (Location) -> Unit,
    private val refreshBreadcrumbTrailOverlay: () -> Unit,
    private val refreshRecordingTrailOverlay: () -> Unit,
    private val updateRecordingUi: () -> Unit,
    private val updateCurrentGridRefOverlay: () -> Unit,
    private val updateGoToOverlay: () -> Unit,
    private val showAppDialog: (String, String, List<String>) -> Unit,
) {
    fun discard() {
        stopTrailRecording()
        recordingServiceController.discard()
        recordingSession.discard()
        breadcrumbTrailState.clear()
        refreshBreadcrumbTrailOverlay()
        refreshRecordingTrailOverlay()
        updateRecordingUi()
    }

    fun confirmDiscard() {
        panelDialogHost.showActionDialog(
            title = "Discard GPX?",
            message = "Throw away the current recording?",
            actions = listOf(
                PanelDialogAction("Discard", PanelDialogActionRole.Destructive) {
                    discard()
                    updateRecordingUi()
                },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    fun saveCurrentRecording() {
        stopTrailRecording()
        syncActiveRecordingFromServiceFile()
        if (recordingSession.locations.size < 2) {
            showAppDialog("Save GPX", "Not enough points to save yet.", listOf("Record at least two GPS points before saving."))
            return
        }
        promptForRecordingNameAndSave()
    }

    fun syncActiveRecordingFromServiceFile() {
        val serviceSegments = recordingServiceController.readRecordedSegments()
        if (!recordingSession.syncFromService(serviceSegments)) return
        refreshRecordingTrailOverlay()
        recordingSession.locations.lastOrNull()?.let { latest ->
            val latestLocation = Location(latest)
            setLatestLocation(latestLocation)
            updateCurrentLocationMarker(latestLocation)
        }
        updateRecordingUi()
        updateCurrentGridRefOverlay()
        updateGoToOverlay()
    }

    private fun promptForRecordingNameAndSave() {
        val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val defaultName = GpxFileSupport.defaultRecordingName(
            timestamp = timestamp,
            existingNames = gpxStorage.savedFiles().map { it.nameWithoutExtension },
        )
        gpxDialogBuilder.promptRecordingName(
            defaultName = defaultName,
            onSave = { proposedName ->
                val trackName = GpxFileSupport.resolvedRecordingName(proposedName, defaultName)
                saveRecordingWithName(trackName)
            },
        )
    }

    private fun saveRecordingWithName(trackName: String) {
        recordingSession.beginSaving()
        updateRecordingUi()
        runCatching {
            val file = gpxStorage.saveRecordingSegments(trackName, recordingSession.segments)
            gpxStorage.saveRecordingDiagnostics(trackName, recordingServiceController.readDiagnostics())
            file
        }.onSuccess { file ->
            recordingSession.markSaved()
            showAppDialog("GPX Saved", file.name, listOf("Saved to GPX Recordings."))
            discard()
        }.onFailure { error ->
            recordingSession.markError()
            updateRecordingUi()
            showAppDialog("Save GPX", error.localizedMessage ?: "Could not save the current recording.", emptyList())
        }
    }
}
