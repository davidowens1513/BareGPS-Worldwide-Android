package ie.baregps.worldwide

import android.app.AlertDialog
import android.widget.LinearLayout
import android.widget.TextView

class SettingsDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val settingsDialogBuilder: SettingsDialogBuilder,
    private val mapSettings: MapSettingsState,
    private val appSelectionState: AppSelectionState,
    private val selectedCoordinateSystemTitle: () -> String,
    private val onMapOrientationDescriptionView: (TextView) -> Unit,
    private val addMapOrientationSegmented: LinearLayout.() -> Unit,
    private val addMarkerColorRow: LinearLayout.(String, MarkerColorOption) -> Unit,
    private val addTrackRecordingQualitySegmented: LinearLayout.() -> Unit,
    private val onTrackRecordingDescriptionView: (TextView) -> Unit,
    private val onMapInteractionLock: () -> Unit,
    private val onShowIrishGrid: () -> Unit,
    private val onOpenBareMapDetail: (OpenBareMapDetail) -> Unit,
    private val onShowSnailTrail: () -> Unit,
    private val onOpenBareMapDownloads: () -> Unit,
    private val onChooseCoordinateSystem: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    fun show() {
        val dialog = panelDialogHost.showPanelDialog("Settings") {
            settingsDialogBuilder.build(
                parent = this,
                selectedCoordinateSystemTitle = selectedCoordinateSystemTitle(),
                selectedMapOrientationDescription = mapSettings.selectedOrientationMode.description,
                isMapInteractionLocked = mapSettings.isInteractionLocked,
                showsIrishGrid = mapSettings.showsIrishGrid,
                visibleOpenBareMapDetails = mapSettings.visibleOpenBareMapDetails,
                onMapOrientationDescriptionView = onMapOrientationDescriptionView,
                markerOptions = AppPalette.markerColorOptions().filter { it.id in setOf("waypoints", "importedWaypoints") },
                trackOptions = AppPalette.trackColorOptions(),
                showsSnailTrail = mapSettings.showsSnailTrail,
                selectedTrackRecordingDescription = appSelectionState.trackRecordingQuality.description,
                onTrackRecordingDescriptionView = onTrackRecordingDescriptionView,
                addMapOrientationSegmented = addMapOrientationSegmented,
                addMarkerColorRow = addMarkerColorRow,
                addTrackRecordingQualitySegmented = addTrackRecordingQualitySegmented,
                onMapInteractionLock = onMapInteractionLock,
                onShowIrishGrid = onShowIrishGrid,
                onOpenBareMapDetail = onOpenBareMapDetail,
                onShowSnailTrail = onShowSnailTrail,
                onOpenBareMapDownloads = onOpenBareMapDownloads,
                onChooseCoordinateSystem = onChooseCoordinateSystem,
            )
        }
        onShown(dialog)
    }
}
