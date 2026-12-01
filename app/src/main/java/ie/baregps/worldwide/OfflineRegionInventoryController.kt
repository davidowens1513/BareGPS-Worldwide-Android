package ie.baregps.worldwide

import org.maplibre.android.offline.OfflineRegion

class OfflineRegionInventoryController(
    private val loader: OfflineRegionInventoryLoader,
    private val cachedOfflineAreaState: CachedOfflineAreaState,
    private val setActiveRegion: (OfflineRegion?) -> Unit,
    private val observeOfflineRegion: (OfflineRegion, String) -> Unit,
    private val refreshCachedAreaBorders: () -> Unit,
    private val updateCacheProgressOverlay: (CachedOfflineArea?) -> Unit,
    private val showCacheProgress: (String) -> Unit,
) {
    fun refresh() {
        loader.refresh(
            manualAreas = cachedOfflineAreaState.manualAreas(),
            onEmpty = {
                cachedOfflineAreaState.loadManual()
                setActiveRegion(null)
                refreshCachedAreaBorders()
                updateCacheProgressOverlay(null)
            },
            onLoaded = { inventory ->
                cachedOfflineAreaState.replaceWith(inventory.areas)
                setActiveRegion(inventory.activeRegion)
                if (inventory.activeRegion != null && inventory.activeRegionCacheId != null) {
                    observeOfflineRegion(inventory.activeRegion, inventory.activeRegionCacheId)
                }
                refreshCachedAreaBorders()
                updateCacheProgressOverlay(
                    cachedOfflineAreaState.areas.firstOrNull { it.status == CachedAreaStatus.Downloading }
                )
            },
            onError = {
                showCacheProgress("Offline inventory unavailable")
            },
        )
    }
}
