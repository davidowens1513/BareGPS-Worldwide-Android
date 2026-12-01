package ie.baregps.worldwide

import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import kotlin.math.max

class OfflineRegionDownloadObserver(
    private val store: OfflineCacheStore,
    private val formatByteCount: (Long) -> String,
    private val showCacheProgress: (String) -> Unit,
    private val onRegionFinished: (OfflineRegion) -> Unit,
    private val refreshInventory: () -> Unit,
) {
    fun observe(region: OfflineRegion, id: String) {
        region.setObserver(object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: OfflineRegionStatus) {
                val completed = status.completedResourceCount
                val expected = status.requiredResourceCount
                val bytes = max(status.completedResourceSize, status.completedTileSize)
                if (status.isComplete) {
                    store.markCacheCompleted(id, bytes)
                    region.setDownloadState(OfflineRegion.STATE_INACTIVE)
                    onRegionFinished(region)
                    showCacheProgress("Offline Area Saved")
                    refreshInventory()
                } else {
                    showCacheProgress(CacheDisplay.progressText(completed, expected, bytes, formatByteCount))
                }
            }

            override fun onError(error: OfflineRegionError) {
                markFailed(region, id, error.message)
            }

            override fun mapboxTileCountLimitExceeded(limit: Long) {
                markFailed(region, id, "Tile count limit exceeded ($limit).")
            }
        })
    }

    private fun markFailed(region: OfflineRegion, id: String, message: String) {
        store.markCacheFailed(id, message)
        onRegionFinished(region)
        showCacheProgress("Offline Download Failed")
        refreshInventory()
    }
}
