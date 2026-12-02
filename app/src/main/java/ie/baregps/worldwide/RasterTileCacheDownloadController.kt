package ie.baregps.worldwide

import org.maplibre.android.geometry.LatLngBounds

class RasterTileCacheDownloadController(
    private val cachedOfflineAreaState: CachedOfflineAreaState,
    private val rasterTileDownloadRunner: RasterTileDownloadRunner,
    private val formatByteCount: (Long) -> String,
    private val refreshCachedAreaBorders: () -> Unit,
    private val refreshCachingDialogIfOpen: () -> Unit,
    private val showCacheProgress: (String) -> Unit,
    private val showNoTilesFailure: () -> Unit,
    private val applySelectedLayer: () -> Unit,
) {
    fun start(
        id: String,
        name: String,
        layerName: String,
        bounds: LatLngBounds,
        detailLevel: CacheDetailLevel,
        zoomRange: Pair<Double, Double>,
    ) {
        val downloadingArea = CachedOfflineArea(
            id = id,
            name = name,
            detailLevel = detailLevel,
            bounds = bounds,
            status = CachedAreaStatus.Downloading,
            byteCount = 0L,
            statusMessage = layerName,
            region = null,
        )
        cachedOfflineAreaState.saveDownloading(downloadingArea)
        refreshCachedAreaBorders()
        refreshCachingDialogIfOpen()
        showCacheProgress("Downloading $name: 0%")
        rasterTileDownloadRunner.start(
            bounds = bounds,
            zoomRange = zoomRange,
            layerName = layerName,
            onNoTiles = {
                cachedOfflineAreaState.remove(id)
                refreshCachedAreaBorders()
                refreshCachingDialogIfOpen()
                showNoTilesFailure()
            },
            onProgress = { progress ->
                showCacheProgress("${progress.completed} of ${progress.total} tiles cached (${progress.percent}%) • ${formatByteCount(progress.bytes)}")
            },
            onFinished = { result ->
                cachedOfflineAreaState.saveFinished(
                    CachedOfflineArea(
                        id = id,
                        name = name,
                        detailLevel = detailLevel,
                        bounds = bounds,
                        status = when {
                            result.failed -> CachedAreaStatus.Failed
                            result.partial -> CachedAreaStatus.Partial
                            else -> CachedAreaStatus.Ready
                        },
                        byteCount = result.bytes,
                        statusMessage = result.failureMessage ?: "$layerName • ${result.successes}/${result.total} tiles",
                        region = null,
                    )
                )
                refreshCachedAreaBorders()
                refreshCachingDialogIfOpen()
                showCacheProgress(
                    when {
                        result.failed -> "Offline Download Failed"
                        result.partial -> "Offline Area Partly Saved"
                        else -> "Offline Area Saved"
                    },
                )
                applySelectedLayer()
            },
        )
    }
}
