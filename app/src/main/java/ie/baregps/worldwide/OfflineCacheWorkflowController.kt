package ie.baregps.worldwide

import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.offline.OfflineRegion
import java.util.UUID

class OfflineCacheWorkflowController(
    private val appPreferences: AppPreferences,
    private val cachedOfflineAreaState: CachedOfflineAreaState,
    private val cachedAreaDialogBuilder: CachedAreaDialogBuilder,
    private val cachedOfflineAreaRenameController: CachedOfflineAreaRenameController,
    private val cachedOfflineAreaDeleteController: CachedOfflineAreaDeleteController,
    private val rasterTileCacheDownloadController: RasterTileCacheDownloadController,
    private val map: () -> MapLibreMap?,
    private val selectedLayerName: () -> String,
    private val selectedDetailLevel: () -> CacheDetailLevel,
    private val maximumUsableZoom: () -> Double,
    private val setActiveRegion: (OfflineRegion?) -> Unit,
    private val observeOfflineRegion: (OfflineRegion, String) -> Unit,
    private val showCacheProgress: (String) -> Unit,
    private val refreshOfflineRegionInventory: () -> Unit,
    private val refreshCachingDialogIfOpen: () -> Unit,
    private val showAppDialog: (String, String, List<String>) -> Unit,
    private val dp: (Int) -> Int,
) {
    fun promptToSaveArea(activeOfflineRegion: OfflineRegion?) {
        val layerName = selectedLayerName()
        if (!CacheDisplay.canCacheLayer(layerName)) {
            showAppDialog(
                "Caching Not Available",
                "Only OpenTopo and Satellite layers can be cached. OpenBareMap is already bundled for offline use, and OpenStreetMap cannot be cached in this app.",
                emptyList(),
            )
            return
        }
        if (activeOfflineRegion != null || cachedOfflineAreaState.areas.any { it.status == CachedAreaStatus.Downloading }) {
            showAppDialog(
                "Download In Progress",
                "Wait for the current offline area to finish downloading before saving another one.",
                emptyList(),
            )
            return
        }
        cachedAreaDialogBuilder.promptSaveArea { proposedName ->
            startDownload(proposedName, selectedDetailLevel())
        }
    }

    fun renameOrRetry(area: CachedOfflineArea) {
        if (area.status == CachedAreaStatus.Ready) {
            promptRename(area)
        } else {
            retry(area)
        }
    }

    fun focus(area: CachedOfflineArea) {
        map()?.animateCamera(CameraUpdateFactory.newLatLngBounds(area.bounds, dp(48), dp(72), dp(48), dp(96)))
    }

    fun confirmDelete(area: CachedOfflineArea) {
        cachedAreaDialogBuilder.confirmDelete(area, cachedOfflineAreaDeleteController::delete)
    }

    fun confirmDeleteAll() {
        cachedAreaDialogBuilder.confirmDeleteAll(cachedOfflineAreaDeleteController::deleteAll)
    }

    private fun startDownload(proposedName: String, detailLevel: CacheDetailLevel) {
        val mapLibre = map() ?: return
        val bounds = mapLibre.projection.visibleRegion.latLngBounds
        val layerName = selectedLayerName()
        val areaName = OfflineCacheMetadata.resolvedAreaName(proposedName, cachedOfflineAreaState.areas)
        val id = UUID.randomUUID().toString()
        appPreferences.clearTransientCacheMetadata(id)
        val zoomRange = effectiveZoomRange(bounds, layerName, detailLevel) ?: run {
            showAppDialog(
                "Area Too Large",
                "Zoom in further or choose Light caching. The current visible area would require too many tiles to save reliably.",
                emptyList(),
            )
            return
        }
        rasterTileCacheDownloadController.start(
            id = id,
            name = areaName,
            layerName = layerName,
            bounds = bounds,
            detailLevel = detailLevel,
            zoomRange = zoomRange,
        )
    }

    private fun effectiveZoomRange(
        bounds: LatLngBounds,
        layerName: String,
        detailLevel: CacheDetailLevel,
    ): Pair<Double, Double>? =
        RasterTileCacheSupport.effectiveZoomRange(
            bounds = bounds,
            detailLevel = detailLevel,
            layerName = layerName,
            maximumUsableZoom = maximumUsableZoom(),
        )

    private fun promptRename(area: CachedOfflineArea) {
        cachedAreaDialogBuilder.promptRename(area, cachedOfflineAreaRenameController::rename)
    }

    private fun retry(area: CachedOfflineArea) {
        val region = area.region
        if (region == null) {
            val layerName = listOf("OpenTopo", "Satellite").firstOrNull { candidate ->
                area.statusMessage?.contains(candidate, ignoreCase = true) == true
            } ?: selectedLayerName().takeIf(CacheDisplay::canCacheLayer) ?: "OpenTopo"
            val zoomRange = effectiveZoomRange(area.bounds, layerName, area.detailLevel) ?: run {
                showAppDialog(
                    "Area Too Large",
                    "Zoom in further or choose Light caching. The current visible area would require too many tiles to save reliably.",
                    emptyList(),
                )
                return
            }
            appPreferences.clearTransientCacheMetadata(area.id)
            rasterTileCacheDownloadController.start(
                id = area.id,
                name = area.name,
                layerName = layerName,
                bounds = area.bounds,
                detailLevel = area.detailLevel,
                zoomRange = zoomRange,
            )
            return
        }
        appPreferences.clearTransientCacheMetadata(area.id)
        setActiveRegion(region)
        observeOfflineRegion(region, area.id)
        region.setDownloadState(OfflineRegion.STATE_ACTIVE)
        showCacheProgress("Downloading ${area.name}...")
        refreshOfflineRegionInventory()
        refreshCachingDialogIfOpen()
    }
}
