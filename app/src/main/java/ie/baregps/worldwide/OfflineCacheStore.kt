package ie.baregps.worldwide

import java.io.File

interface CachedOfflineAreaStore {
    fun saveManualCachedAreas(areas: List<CachedOfflineArea>)
    fun loadManualCachedAreas(): List<CachedOfflineArea>
    fun clearManualRasterCache()
    fun removeCacheMetadata(id: String)
    fun clearAllCacheMetadata()
}

class OfflineCacheStore(
    private val filesDir: File,
    private val appPreferences: AppPreferences,
) : CachedOfflineAreaStore {
    fun rasterTileCacheDirectory(): File =
        File(filesDir, "rasterTileCache").apply { mkdirs() }

    fun rasterTileFile(layerName: String, tile: RasterTileCoordinate): File =
        RasterTileCacheSupport.tileFile(rasterTileCacheDirectory(), layerName, tile)

    override fun saveManualCachedAreas(areas: List<CachedOfflineArea>) {
        appPreferences.saveManualCachedAreas(areas)
    }

    override fun loadManualCachedAreas(): List<CachedOfflineArea> =
        appPreferences.loadManualCachedAreas()

    override fun clearManualRasterCache() {
        rasterTileCacheDirectory().deleteRecursively()
        appPreferences.clearManualCachedAreas()
    }

    override fun removeCacheMetadata(id: String) {
        appPreferences.removeCacheMetadata(id)
    }

    override fun clearAllCacheMetadata() {
        appPreferences.clearAllCacheMetadata()
    }

    fun markCacheCompleted(id: String, byteCount: Long) {
        appPreferences.markCacheCompleted(id, byteCount)
    }

    fun markCacheFailed(id: String, message: String) {
        appPreferences.markCacheFailed(id, message)
    }
}
