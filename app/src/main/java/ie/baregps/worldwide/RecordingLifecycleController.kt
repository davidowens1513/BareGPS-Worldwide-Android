package ie.baregps.worldwide

class RecordingLifecycleController(
    private val permissionCoordinator: PermissionPromptCoordinator,
    private val recordingSession: RecordingSession,
    private val recordingServiceController: RecordingServiceController,
    private val recordingUiTicker: RecordingUiTicker,
    private val selectedQuality: () -> TrackRecordingQuality,
    private val hasEnabledLocationProvider: () -> Boolean,
    private val syncActiveRecordingFromServiceFile: () -> Unit,
    private val applyMapGestureLock: () -> Unit,
    private val stopSnailTrailUpdates: () -> Unit,
    private val startSnailTrailUpdatesIfAllowed: () -> Unit,
    private val updateRecordingUi: () -> Unit,
    private val showNoLocationProvider: () -> Unit,
    private val continueAfterBatteryWarning: (() -> Unit) -> Unit,
) {
    fun begin() {
        if (!permissionCoordinator.hasFineLocationPermission()) {
            permissionCoordinator.requestLocation(
                title = "Allow GPX Recording?",
                message = "BareGPS needs location permission to record your GPX track.",
                onGranted = ::begin,
            )
            return
        }
        if (!permissionCoordinator.hasRecordingNotificationPermission()) {
            permissionCoordinator.requestRecordingNotification(
                title = "Allow Recording Notification?",
                message = "Android requires a persistent notification while BareGPS records GPX in the background.",
                onGranted = ::begin,
            )
            return
        }
        continueAfterBatteryWarning(::startWithPermission)
    }

    fun restoreActiveState() {
        syncActiveRecordingFromServiceFile()
        val isServiceRecordingActive = recordingServiceController.isActive()
        if (!isServiceRecordingActive) {
            recordingSession.clearInactive()
            recordingUiTicker.stop()
            return
        }
        if (!permissionCoordinator.hasFineLocationPermission()) {
            recordingServiceController.interrupt("Location permission was removed while GPX recording was active.")
            syncActiveRecordingFromServiceFile()
            recordingSession.clearInactive()
            recordingUiTicker.stop()
            updateRecordingUi()
            return
        }
        recordingSession.restoreActive()
        recordingServiceController.start(selectedQuality(), reset = false)
        applyMapGestureLock()
        stopSnailTrailUpdates()
        recordingUiTicker.start()
        updateRecordingUi()
    }

    fun startWithPermission() {
        if (recordingSession.isRecording) return
        if (!hasEnabledLocationProvider()) {
            showNoLocationProvider()
            return
        }
        recordingSession.prepareForStart()
        applyMapGestureLock()
        stopSnailTrailUpdates()
        recordingServiceController.start(selectedQuality(), reset = recordingSession.locations.isEmpty())
        updateRecordingUi()
        recordingUiTicker.start()
    }

    fun stop() {
        if (!recordingSession.isRecording) return
        recordingSession.stop()
        applyMapGestureLock()
        recordingUiTicker.stop()
        recordingServiceController.stop()
        syncActiveRecordingFromServiceFile()
        startSnailTrailUpdatesIfAllowed()
        updateRecordingUi()
    }
}
