package ie.baregps.worldwide

import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import kotlin.math.max

class CachedOfflineAreaFactory(
    private val appPreferences: AppPreferences,
) {
    fun build(
        region: OfflineRegion,
        definition: OfflineTilePyramidRegionDefinition,
        context: OfflinePackContext,
        status: OfflineRegionStatus?,
        statusError: String? = null,
    ): CachedOfflineArea {
        val failures = appPreferences.loadCacheFailures()
        val completedIds = appPreferences.loadCompletedCacheIds()
        val byteCounts = appPreferences.loadCacheByteCounts()
        val id = context.id
        val name = appPreferences.loadCacheNameOverrides()[id] ?: context.name
        val liveBytes = status?.let { max(it.completedResourceSize, it.completedTileSize) } ?: 0L
        val byteCount = max(liveBytes, byteCounts[id] ?: 0L)
        val failedMessage = failures[id] ?: statusError
        val derivedStatus = when {
            status?.isComplete == true || id in completedIds -> CachedAreaStatus.Ready
            failedMessage != null -> CachedAreaStatus.Failed
            status?.downloadState == OfflineRegion.STATE_ACTIVE -> CachedAreaStatus.Downloading
            else -> CachedAreaStatus.Partial
        }
        val bounds = definition.bounds ?: return CachedOfflineArea(
            id = id,
            name = name,
            detailLevel = context.detailLevel,
            bounds = LatLngBounds.from(0.0, 0.0, 0.0, 0.0),
            status = CachedAreaStatus.Failed,
            byteCount = byteCount,
            statusMessage = "Offline region bounds unavailable.",
            region = region,
        )
        return CachedOfflineArea(
            id = id,
            name = name,
            detailLevel = context.detailLevel,
            bounds = bounds,
            status = derivedStatus,
            byteCount = byteCount,
            statusMessage = failedMessage?.let(CacheDisplay::normalizedFailureMessage),
            region = region,
        )
    }
}
