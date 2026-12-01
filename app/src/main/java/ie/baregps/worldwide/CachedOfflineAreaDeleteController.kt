package ie.baregps.worldwide

import org.maplibre.android.offline.OfflineRegion

class CachedOfflineAreaDeleteController(
    private val cachedOfflineAreaState: CachedOfflineAreaState,
    private val clearActiveRegionIfMatches: (OfflineRegion) -> Unit,
    private val clearActiveRegion: () -> Unit,
    private val refreshCachedAreaBorders: () -> Unit,
    private val showCachingDialog: () -> Unit,
    private val refreshOfflineRegionInventory: () -> Unit,
    private val showCacheProgress: (String) -> Unit,
) {
    fun delete(area: CachedOfflineArea) {
        val region = area.region ?: run {
            cachedOfflineAreaState.remove(area.id, removeMetadata = true)
            refreshCachedAreaBorders()
            showCachingDialog()
            refreshOfflineRegionInventory()
            return
        }
        clearActiveRegionIfMatches(region)
        cachedOfflineAreaState.remove(area.id)
        refreshCachedAreaBorders()
        showCachingDialog()
        region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                cachedOfflineAreaState.remove(area.id, removeMetadata = true)
                refreshOfflineRegionInventory()
            }

            override fun onError(error: String) {
                cachedOfflineAreaState.remove(area.id, removeMetadata = true)
                refreshOfflineRegionInventory()
                showCacheProgress("Cached area removed from list")
            }
        })
    }

    fun deleteAll() {
        val regions = cachedOfflineAreaState.areas.mapNotNull { it.region }
        cachedOfflineAreaState.clearInMemory()
        refreshCachedAreaBorders()
        showCachingDialog()
        if (regions.isEmpty()) {
            cachedOfflineAreaState.clearAllPersistent()
            refreshOfflineRegionInventory()
            return
        }
        var remaining = regions.size
        fun finishOne() {
            remaining -= 1
            if (remaining == 0) {
                cachedOfflineAreaState.clearAllPersistent()
                clearActiveRegion()
                refreshOfflineRegionInventory()
            }
        }
        regions.forEach { region ->
            region.setDownloadState(OfflineRegion.STATE_INACTIVE)
            region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
                override fun onDelete() = finishOne()
                override fun onError(error: String) = finishOne()
            })
        }
    }
}
