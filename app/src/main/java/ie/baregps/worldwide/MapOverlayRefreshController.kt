package ie.baregps.worldwide

import org.maplibre.android.maps.MapLibreMap

class MapOverlayRefreshController(
    private val applyIrishGridVisibility: () -> Unit,
    private val applyOpenBareMapDetailVisibility: () -> Unit,
    private val reloadSavedWaypointMarkers: () -> Unit,
    private val refreshCachedAreaBorders: () -> Unit,
    private val refreshBreadcrumbTrailOverlay: () -> Unit,
    private val refreshRecordingTrailOverlay: () -> Unit,
    private val refreshCurrentLocationMarker: () -> Unit,
    private val redrawImportedGpx: (MapLibreMap) -> Unit,
    private val updateGoToOverlay: () -> Unit,
    private val redrawImportedGpxWithCurrentColors: () -> Unit,
) {
    fun refreshAfterStyleLoad(mapLibreMap: MapLibreMap) {
        applyIrishGridVisibility()
        applyOpenBareMapDetailVisibility()
        reloadSavedWaypointMarkers()
        refreshCachedAreaBorders()
        refreshBreadcrumbTrailOverlay()
        refreshRecordingTrailOverlay()
        refreshCurrentLocationMarker()
        redrawImportedGpx(mapLibreMap)
        updateGoToOverlay()
    }

    fun refreshMarkerColors() {
        reloadSavedWaypointMarkers()
    }

    fun refreshTrackColors() {
        refreshBreadcrumbTrailOverlay()
        updateGoToOverlay()
        redrawImportedGpxWithCurrentColors()
    }
}
