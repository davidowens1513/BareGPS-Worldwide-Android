package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider

class SettingsWorkflowController(
    private val mapSettings: MapSettingsState,
    private val appSelectionState: AppSelectionState,
    private val startPlaceFilterState: StartPlaceFilterState,
    private val appPreferences: AppPreferences,
    private val applyMapGestureLock: () -> Unit,
    private val isRecording: () -> Boolean,
    private val recenterForRecording: () -> Unit,
    private val refreshPeakMarkers: () -> Unit,
    private val refreshStartMarkers: () -> Unit,
    private val dismissActiveCallout: () -> Unit,
    private val applyIrishGridVisibility: () -> Unit,
    private val applyGridOpacity: () -> Unit,
    private val applyOpenBareMapDetailVisibility: () -> Unit,
    private val applySelectedLayer: () -> Unit,
    private val startSnailTrailUpdatesIfAllowed: () -> Unit,
    private val stopSnailTrailUpdates: () -> Unit,
    private val clearBreadcrumbTrail: () -> Unit,
    private val refreshBreadcrumbTrailOverlay: () -> Unit,
    private val applyMapOrientationMode: () -> Unit,
    private val showCachingDialog: () -> Unit,
) {
    fun selectCacheDetailLevel(level: CacheDetailLevel) {
        appSelectionState.selectCacheDetailLevel(level, appPreferences)
        showCachingDialog()
    }

    fun selectMapOrientationMode(mode: MapOrientationMode) {
        mapSettings.selectedOrientationMode = mode
        appPreferences.saveMapOrientationMode(mapSettings.selectedOrientationMode)
        applyMapOrientationMode()
    }

    fun selectStartPlaceRouteLengthFilter(filter: StartPlaceRouteLengthFilter) {
        startPlaceFilterState.selectRouteLengthFilter(filter)
        startPlaceFilterState.saveRouteLengthFilter(appPreferences)
        refreshStartMarkers()
        dismissActiveCallout()
    }

    fun selectTrackRecordingQuality(quality: TrackRecordingQuality) {
        appSelectionState.selectTrackRecordingQuality(quality, appPreferences)
    }

    fun selectGridOpacity(opacity: GridOpacity) {
        mapSettings.gridOpacity = opacity
        appPreferences.saveGridOpacity(opacity)
        applyGridOpacity()
    }

    fun toggleMapInteractionLock() {
        if (MapInteractionPolicy.shouldRecenterWhenLocking(mapSettings.isInteractionLocked, isRecording())) {
            recenterForRecording()
        }
        mapSettings.isInteractionLocked = !mapSettings.isInteractionLocked
        appPreferences.saveMapInteractionLocked(mapSettings.isInteractionLocked)
        applyMapGestureLock()
    }

    fun toggleHillMarkersVisibility() {
        mapSettings.showsHillMarkers = !mapSettings.showsHillMarkers
        appPreferences.saveShowsHillMarkers(mapSettings.showsHillMarkers)
        refreshPeakMarkers()
        dismissActiveCallout()
    }

    fun toggleIrishGridVisibility() {
        mapSettings.showsIrishGrid = !mapSettings.showsIrishGrid
        appPreferences.saveShowsIrishGrid(mapSettings.showsIrishGrid)
        applyIrishGridVisibility()
    }

    fun toggleOpenBareMapDetail(detail: OpenBareMapDetail) {
        mapSettings.visibleOpenBareMapDetails = mapSettings.visibleOpenBareMapDetails.toMutableSet().apply {
            if (!add(detail)) remove(detail)
        }
        appPreferences.saveVisibleOpenBareMapDetails(mapSettings.visibleOpenBareMapDetails)
        applyOpenBareMapDetailVisibility()
    }

    fun toggleTownlandsVisibility() {
        mapSettings.showsTownlands = !mapSettings.showsTownlands
        appPreferences.saveShowsTownlands(mapSettings.showsTownlands)
        applySelectedLayer()
    }

    fun toggleSnailTrailVisibility() {
        mapSettings.showsSnailTrail = !mapSettings.showsSnailTrail
        appPreferences.saveShowsSnailTrail(mapSettings.showsSnailTrail)
        if (mapSettings.showsSnailTrail) {
            startSnailTrailUpdatesIfAllowed()
        } else {
            clearBreadcrumbTrail()
            stopSnailTrailUpdates()
        }
        refreshBreadcrumbTrailOverlay()
    }

    fun toggleStartProviderVisibility(provider: StartPlaceProvider) {
        startPlaceFilterState.toggleProvider(provider)
        startPlaceFilterState.saveVisibleProviders(appPreferences)
        refreshStartMarkers()
        dismissActiveCallout()
    }
}
