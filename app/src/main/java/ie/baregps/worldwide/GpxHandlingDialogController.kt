package ie.baregps.worldwide

import android.app.AlertDialog
import ie.baregps.worldwide.core.RecordingState

class GpxHandlingDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val gpxDialogBuilder: GpxDialogBuilder,
    private val gpxHandlingDialogBuilder: GpxHandlingDialogBuilder,
    private val recordingStatusPresentation: () -> RecordingStatusPresentation,
    private val recordingMetricRows: () -> List<RecordingMetricRow>,
    private val recordingActions: () -> List<RecordingAction>,
    private val showRecordingMetrics: () -> Boolean,
    private val recordingState: () -> RecordingState,
    private val hasTrackPoints: () -> Boolean,
    private val isMapGestureLockEnabled: () -> Boolean,
    private val onGestureLock: () -> Unit,
    private val onAbortRecording: () -> Unit,
) {
    private var dialog: AlertDialog? = null

    fun show(onShown: (AlertDialog) -> Unit, onVisible: () -> Unit, onDismiss: () -> Unit = {}) {
        dialog = panelDialogHost.showPanelDialog(
            title = "GPS Handling",
            bottomActions = listOf(
                PanelDialogAction(
                    title = "Abort",
                    role = PanelDialogActionRole.Destructive,
                    dismissesDialog = false,
                    onClick = onAbortRecording,
                ),
            ),
        ) {
            gpxHandlingDialogBuilder.build(
                parent = this,
                recordingStatusPresentation = recordingStatusPresentation(),
                recordingMetricRows = recordingMetricRows(),
                recordingActions = recordingActions(),
                showRecordingMetrics = showRecordingMetrics(),
                isMapGestureLockEnabled = isMapGestureLockEnabled(),
                onGestureLock = onGestureLock,
            )
        }.also { shownDialog ->
            onShown(shownDialog)
            shownDialog.setOnDismissListener {
                if (dialog === shownDialog) dialog = null
                onDismiss()
            }
        }
        onVisible()
    }

    fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }

    fun refreshIfOpen(onVisible: () -> Unit) {
        if (dialog?.isShowing == true) {
            updateRecordingUi()
            onVisible()
        }
    }

    fun updateControls() {
        gpxDialogBuilder.updateControls(
            RecordingDisplay.controlStates(
                state = recordingState(),
                hasTrackPoints = hasTrackPoints(),
            )
        )
    }

    fun updateRecordingUi() {
        gpxDialogBuilder.updateMetrics(recordingMetricRows())
        gpxDialogBuilder.updateStatus(recordingStatusPresentation())
        updateControls()
        gpxHandlingDialogBuilder.updateMetricsVisibility(showRecordingMetrics())
    }
}
