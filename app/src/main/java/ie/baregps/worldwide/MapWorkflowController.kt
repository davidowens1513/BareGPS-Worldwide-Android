package ie.baregps.worldwide

import org.maplibre.android.annotations.Marker
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory

class MapWorkflowController(
    private val map: () -> MapLibreMap?,
    private val resolveStyleUri: (String, (String) -> Unit) -> Unit,
    private val selectedLayerName: () -> String,
    private val showsIrishGrid: () -> Boolean,
    private val maximumUsableZoom: () -> Double,
    private val applyMapGestureLock: () -> Unit,
    private val resetAttributionLabel: () -> Unit,
    private val updateCacheRailButtonState: () -> Unit,
    private val refreshMapOverlaysAfterStyleLoad: (MapLibreMap) -> Unit,
    private val refreshOfflineRegionInventory: () -> Unit,
    private val startSnailTrailUpdatesIfAllowed: () -> Unit,
    private val updateCurrentGridRefOverlay: () -> Unit,
    private val updateZoomSliderFromMap: () -> Unit,
    private val handleMarkerClick: (Marker) -> Boolean,
    private val handleMapClick: (LatLng) -> Boolean,
    private val showMapPointActions: (LatLng) -> Unit,
    private val handleMapCameraIdle: () -> Unit,
    private val handleMapGestureStarted: () -> Unit,
    private val initialCameraTarget: () -> LatLng? = { null },
    private val initialCameraZoom: () -> Double = { 12.0 },
) {
    fun configure(mapLibreMap: MapLibreMap) {
        configureUi(mapLibreMap)
        setInitialCamera(mapLibreMap)
        loadInitialStyle(mapLibreMap)
        bindInteractions(mapLibreMap)
        updateCurrentGridRefOverlay()
        updateZoomSliderFromMap()
    }

    fun applySelectedLayer() {
        resetAttributionLabel()
        updateCacheRailButtonState()
        resolveStyleUri(selectedLayerName()) { styleUri ->
            map()?.setStyle(Style.Builder().fromUri(styleUri)) {
                map()?.let(refreshMapOverlaysAfterStyleLoad)
            }
        }
    }

    fun applyIrishGridVisibility() {
        val style = map()?.style ?: return
        val visibility = if (showsIrishGrid()) Property.VISIBLE else Property.NONE
        IRISH_GRID_LAYER_IDS.forEach { layerId ->
            style.getLayer(layerId)?.setProperties(PropertyFactory.visibility(visibility))
        }
    }

    fun applyOpenBareMapDetailVisibility(visibleDetails: Set<OpenBareMapDetail>) {
        val style = map()?.style ?: return
        OpenBareMapDetail.entries.forEach { detail ->
            val visibility = if (detail in visibleDetails) Property.VISIBLE else Property.NONE
            detail.layerIds.forEach { layerId ->
                style.getLayer(layerId)?.setProperties(PropertyFactory.visibility(visibility))
            }
            style.layers
                .filter { layer -> detail.layerPrefixes.any(layer.id::startsWith) }
                .forEach { layer -> layer.setProperties(PropertyFactory.visibility(visibility)) }
        }
    }

    private fun configureUi(mapLibreMap: MapLibreMap) {
        mapLibreMap.uiSettings.isCompassEnabled = false
        mapLibreMap.uiSettings.isLogoEnabled = false
        mapLibreMap.uiSettings.isAttributionEnabled = false
        applyMapGestureLock()
        mapLibreMap.setMinZoomPreference(2.0)
        mapLibreMap.setMaxZoomPreference(maximumUsableZoom())
        mapLibreMap.setLatLngBoundsForCameraTarget(WORLD_CAMERA_BOUNDS)
    }

    private fun setInitialCamera(mapLibreMap: MapLibreMap) {
        mapLibreMap.cameraPosition = CameraPosition.Builder()
            .target(initialCameraTarget() ?: LatLng(20.0, 0.0))
            .zoom(initialCameraZoom())
            .build()
    }

    private fun loadInitialStyle(mapLibreMap: MapLibreMap) {
        resolveStyleUri(selectedLayerName()) { styleUri ->
            mapLibreMap.setStyle(Style.Builder().fromUri(styleUri)) {
                refreshMapOverlaysAfterStyleLoad(mapLibreMap)
                refreshOfflineRegionInventory()
                startSnailTrailUpdatesIfAllowed()
            }
        }
    }

    private fun bindInteractions(mapLibreMap: MapLibreMap) {
        mapLibreMap.setOnMarkerClickListener { marker ->
            handleMarkerClick(marker)
        }
        mapLibreMap.addOnMapClickListener { coordinate ->
            handleMapClick(coordinate)
        }
        mapLibreMap.addOnMapLongClickListener { coordinate ->
            showMapPointActions(coordinate)
            true
        }
        mapLibreMap.addOnCameraIdleListener {
            handleMapCameraIdle()
        }
        mapLibreMap.addOnCameraMoveStartedListener { reason ->
            if (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                handleMapGestureStarted()
            }
        }
    }

    private companion object {
        private val IRISH_GRID_LAYER_IDS = listOf("irish-grid-1km", "irish-grid-10km", "irish-grid-labels")
        private val WORLD_CAMERA_BOUNDS: LatLngBounds = LatLngBounds.from(
            85.0,
            180.0,
            -85.0,
            -180.0,
        )
    }
}
