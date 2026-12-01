package ie.baregps.worldwide

import android.app.AlertDialog
import android.widget.LinearLayout
import android.widget.TextView
import ie.baregps.worldwide.data.StartPlaceProvider

class SettingsDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val settingsDialogBuilder: SettingsDialogBuilder,
    private val mapSettings: MapSettingsState,
    private val nearestHundredState: NearestHundredState,
    private val appSelectionState: AppSelectionState,
    private val startPlaceFilterState: StartPlaceFilterState,
    private val startProviders: List<StartPlaceProvider>,
    private val nearestHundredStatusText: () -> String,
    private val visibleStartPlaceCount: (StartPlaceProvider) -> Int,
    private val recordingStatusText: () -> String,
    private val onMapOrientationDescriptionView: (TextView) -> Unit,
    private val onNearestHundredStatusView: (TextView) -> Unit,
    private val onNearestHundredUnsetView: (TextView) -> Unit,
    private val addMapOrientationSegmented: LinearLayout.() -> Unit,
    private val addMarkerColorRow: LinearLayout.(String, MarkerColorOption) -> Unit,
    private val addStartPlaceRouteLengthSegmented: LinearLayout.() -> Unit,
    private val addTrackRecordingQualitySegmented: LinearLayout.() -> Unit,
    private val onTrackRecordingDescriptionView: (TextView) -> Unit,
    private val onMapInteractionLock: () -> Unit,
    private val onShowHillMarkers: () -> Unit,
    private val onShowIrishGrid: () -> Unit,
    private val onShowTownlands: () -> Unit,
    private val onSetNearestFromCurrent: () -> Unit,
    private val onSetNearestFromMapCentre: () -> Unit,
    private val onSetNearestFromGridReference: () -> Unit,
    private val onClearNearestHundred: () -> Unit,
    private val onShowSnailTrail: () -> Unit,
    private val onToggleStartProvider: (StartPlaceProvider) -> Unit,
    private val onOpenBareMapDownloads: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    fun show() {
        val dialog = panelDialogHost.showPanelDialog("Settings") {
            settingsDialogBuilder.build(
                parent = this,
                selectedMapOrientationDescription = mapSettings.selectedOrientationMode.description,
                isMapInteractionLocked = mapSettings.isInteractionLocked,
                showsHillMarkers = mapSettings.showsHillMarkers,
                showsIrishGrid = mapSettings.showsIrishGrid,
                showsTownlands = mapSettings.showsTownlands,
                onMapOrientationDescriptionView = onMapOrientationDescriptionView,
                nearestHundredStatusText = nearestHundredStatusText(),
                hasNearestHundredConfiguration = nearestHundredState.isConfigured,
                onNearestHundredStatusView = onNearestHundredStatusView,
                onNearestHundredUnsetView = onNearestHundredUnsetView,
                markerOptions = AppPalette.markerColorOptions(),
                trackOptions = AppPalette.trackColorOptions(),
                showsSnailTrail = mapSettings.showsSnailTrail,
                startProviders = startProviders,
                visibleStartProviders = startPlaceFilterState.visibleProviders,
                visibleStartPlaceCount = visibleStartPlaceCount,
                recordingStatusText = recordingStatusText(),
                selectedTrackRecordingDescription = appSelectionState.trackRecordingQuality.description,
                onTrackRecordingDescriptionView = onTrackRecordingDescriptionView,
                addMapOrientationSegmented = addMapOrientationSegmented,
                addMarkerColorRow = addMarkerColorRow,
                addStartPlaceRouteLengthSegmented = addStartPlaceRouteLengthSegmented,
                addTrackRecordingQualitySegmented = addTrackRecordingQualitySegmented,
                onMapInteractionLock = onMapInteractionLock,
                onShowHillMarkers = onShowHillMarkers,
                onShowIrishGrid = onShowIrishGrid,
                onShowTownlands = onShowTownlands,
                onSetNearestFromCurrent = onSetNearestFromCurrent,
                onSetNearestFromMapCentre = onSetNearestFromMapCentre,
                onSetNearestFromGridReference = onSetNearestFromGridReference,
                onClearNearestHundred = onClearNearestHundred,
                onShowSnailTrail = onShowSnailTrail,
                onToggleStartProvider = onToggleStartProvider,
                onOpenBareMapDownloads = onOpenBareMapDownloads,
            )
        }
        onShown(dialog)
    }
}
