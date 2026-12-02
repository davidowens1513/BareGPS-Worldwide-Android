package ie.baregps.worldwide

import org.maplibre.android.offline.OfflineRegion

class CachedOfflineAreaRenameController(
    private val appPreferences: AppPreferences,
    private val cachedAreas: () -> List<CachedOfflineArea>,
    private val refreshOfflineRegionInventory: () -> Unit,
    private val refreshCachingDialogIfOpen: () -> Unit,
) {
    fun rename(area: CachedOfflineArea, proposedName: String) {
        val resolved = OfflineCacheMetadata.resolvedAreaName(
            proposedName.trim().ifEmpty { area.name },
            cachedAreas(),
            excludeId = area.id,
        )
        if (area.region == null) {
            appPreferences.saveManualCachedAreas(
                cachedAreas().map { existing ->
                    if (existing.id == area.id) existing.copy(name = resolved) else existing
                }
            )
            finish()
            return
        }
        val overrides = appPreferences.loadCacheNameOverrides().toMutableMap()
        overrides[area.id] = resolved
        appPreferences.saveCacheNameOverrides(overrides)
        area.region.updateMetadata(
            OfflineCacheMetadata.encodeContext(OfflinePackContext(area.id, resolved, area.detailLevel)),
            object : OfflineRegion.OfflineRegionUpdateMetadataCallback {
                override fun onUpdate(metadata: ByteArray) = finish()
                override fun onError(error: String) = finish()
            },
        )
    }

    private fun finish() {
        refreshOfflineRegionInventory()
        refreshCachingDialogIfOpen()
    }
}
