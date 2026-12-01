package ie.baregps.worldwide

import org.maplibre.android.maps.MapLibreMap

class MapOverlayRefreshController(
    private val map: () -> MapLibreMap?,
    private val applyIrishGridVisibility: () -> Unit,
    private val applyOpenBareMapDetailVisibility: () -> Unit,
    private val addPeakMarkers: (MapLibreMap) -> Unit,
    private val addStartMarkers: (MapLibreMap) -> Unit,
    private val reloadSavedWaypointMarkers: () -> Unit,
    private val refreshCachedAreaBorders: () -> Unit,
    private val refreshBreadcrumbTrailOverlay: () -> Unit,
    private val refreshRecordingTrailOverlay: () -> Unit,
    private val refreshCurrentLocationMarker: () -> Unit,
    private val redrawSelectedTrail: () -> Unit,
    private val redrawImportedGpx: (MapLibreMap) -> Unit,
    private val updateGoToOverlay: () -> Unit,
    private val dismissActiveCallout: () -> Unit,
    private val redrawImportedGpxWithCurrentColors: () -> Unit,
) {
    fun refreshAfterStyleLoad(mapLibreMap: MapLibreMap) {
        applyIrishGridVisibility()
        applyOpenBareMapDetailVisibility()
        addPeakMarkers(mapLibreMap)
        addStartMarkers(mapLibreMap)
        reloadSavedWaypointMarkers()
        refreshCachedAreaBorders()
        refreshBreadcrumbTrailOverlay()
        refreshRecordingTrailOverlay()
        refreshCurrentLocationMarker()
        redrawSelectedTrail()
        redrawImportedGpx(mapLibreMap)
        updateGoToOverlay()
    }

    fun refreshPeakMarkers() {
        map()?.let(addPeakMarkers)
    }

    fun refreshStartMarkers() {
        map()?.let(addStartMarkers)
    }

    fun refreshMarkerColors() {
        refreshPeakMarkers()
        refreshStartMarkers()
        reloadSavedWaypointMarkers()
        redrawSelectedTrail()
        dismissActiveCallout()
    }

    fun refreshTrackColors() {
        refreshBreadcrumbTrailOverlay()
        updateGoToOverlay()
        redrawImportedGpxWithCurrentColors()
    }
}
