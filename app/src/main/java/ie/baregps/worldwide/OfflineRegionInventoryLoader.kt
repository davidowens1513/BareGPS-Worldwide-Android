package ie.baregps.worldwide

import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import java.util.Locale

data class OfflineRegionInventory(
    val areas: List<CachedOfflineArea>,
    val activeRegion: OfflineRegion?,
    val activeRegionCacheId: String?,
)

class OfflineRegionInventoryLoader(
    private val offlineManager: OfflineManager,
    private val areaFactory: CachedOfflineAreaFactory,
) {
    fun refresh(
        manualAreas: List<CachedOfflineArea>,
        onEmpty: () -> Unit,
        onLoaded: (OfflineRegionInventory) -> Unit,
        onError: (String) -> Unit,
    ) {
        offlineManager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                val regions = offlineRegions.orEmpty()
                if (regions.isEmpty()) {
                    onEmpty()
                    return
                }
                val rebuilt = manualAreas.toMutableList()
                var remaining = regions.size
                var activeRegion: OfflineRegion? = null
                var activeRegionCacheId: String? = null
                fun finishOne() {
                    remaining -= 1
                    if (remaining == 0) {
                        onLoaded(
                            OfflineRegionInventory(
                                areas = rebuilt.sortedWith(
                                    compareBy<CachedOfflineArea> { CacheDisplay.statusSortOrder(it.status) }
                                        .thenBy { it.name.lowercase(Locale.getDefault()) }
                                ),
                                activeRegion = activeRegion,
                                activeRegionCacheId = activeRegionCacheId,
                            )
                        )
                    }
                }
                regions.forEach { region ->
                    val context = OfflineCacheMetadata.decodeContext(region.metadata)
                    val definition = region.definition as? OfflineTilePyramidRegionDefinition
                    if (context == null || definition == null) {
                        finishOne()
                    } else {
                        region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                            override fun onStatus(status: OfflineRegionStatus?) {
                                val area = areaFactory.build(region, definition, context, status)
                                rebuilt += area
                                if (area.status == CachedAreaStatus.Downloading) {
                                    activeRegion = region
                                    activeRegionCacheId = area.id
                                }
                                finishOne()
                            }

                            override fun onError(error: String?) {
                                rebuilt += areaFactory.build(region, definition, context, null, error)
                                finishOne()
                            }
                        })
                    }
                }
            }

            override fun onError(error: String) {
                onError(error)
            }
        })
    }
}
