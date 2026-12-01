package ie.baregps.worldwide

class CachedOfflineAreaState(
    private val store: CachedOfflineAreaStore,
) {
    val areas: MutableList<CachedOfflineArea> = mutableListOf()

    fun loadManual() {
        areas.replaceWith(store.loadManualCachedAreas())
    }

    fun manualAreas(): List<CachedOfflineArea> =
        store.loadManualCachedAreas()

    fun replaceWith(updated: List<CachedOfflineArea>) {
        areas.replaceWith(updated)
    }

    fun saveDownloading(area: CachedOfflineArea) {
        areas.removeAll { it.id == area.id }
        areas.add(0, area)
        persist()
    }

    fun saveFinished(area: CachedOfflineArea) {
        areas.removeAll { it.id == area.id }
        areas += area
        persist()
    }

    fun remove(id: String, removeMetadata: Boolean = false) {
        if (removeMetadata) store.removeCacheMetadata(id)
        areas.removeAll { it.id == id }
        persist()
    }

    fun clearInMemory() {
        areas.clear()
    }

    fun clearAllPersistent() {
        store.clearAllCacheMetadata()
        store.clearManualRasterCache()
    }

    fun totalBytes(): Long =
        areas.sumOf { it.byteCount }

    private fun persist() {
        store.saveManualCachedAreas(areas)
    }

    private fun MutableList<CachedOfflineArea>.replaceWith(updated: List<CachedOfflineArea>) {
        clear()
        addAll(updated)
    }
}
