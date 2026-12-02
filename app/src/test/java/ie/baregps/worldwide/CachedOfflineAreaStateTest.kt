package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.maplibre.android.geometry.LatLngBounds

class CachedOfflineAreaStateTest {
    @Test
    fun saveDownloadingMovesAreaToFrontAndPersists() {
        val store = FakeCachedOfflineAreaStore(listOf(area("old", "Old", bytes = 25)))
        val state = CachedOfflineAreaState(store)
        state.loadManual()

        state.saveDownloading(area("new", "New", status = CachedAreaStatus.Downloading, bytes = 100))

        assertEquals(listOf("new", "old"), state.areas.map { it.id })
        assertEquals(state.areas, store.savedAreas)
    }

    @Test
    fun removeCanAlsoClearMetadata() {
        val store = FakeCachedOfflineAreaStore(listOf(area("old", "Old")))
        val state = CachedOfflineAreaState(store)
        state.loadManual()

        state.remove("old", removeMetadata = true)

        assertTrue(state.areas.isEmpty())
        assertEquals(listOf("old"), store.removedMetadataIds)
        assertTrue(store.savedAreas.isEmpty())
    }

    @Test
    fun clearAllPersistentClearsMetadataAndRasterCache() {
        val store = FakeCachedOfflineAreaStore()
        val state = CachedOfflineAreaState(store)

        state.clearAllPersistent()

        assertTrue(store.clearedAllMetadata)
        assertTrue(store.clearedRasterCache)
    }

    @Test
    fun totalBytesSumsCachedAreas() {
        val state = CachedOfflineAreaState(
            FakeCachedOfflineAreaStore(
                listOf(
                    area("one", "One", bytes = 10),
                    area("two", "Two", bytes = 15),
                )
            )
        )

        state.loadManual()

        assertEquals(25L, state.totalBytes())
    }

    @Test
    fun coverageRequiresVisibleBoundsInsideReadyArea() {
        val readyState = CachedOfflineAreaState(FakeCachedOfflineAreaStore(listOf(area("ready", "Ready"))))
        readyState.loadManual()
        val inside = LatLngBounds.from(53.8, -6.2, 53.2, -6.8)
        val outside = LatLngBounds.from(55.0, -6.2, 53.2, -6.8)

        assertTrue(readyState.coversVisibleBounds(inside))
        assertTrue(!readyState.coversVisibleBounds(outside))

        val partialState = CachedOfflineAreaState(
            FakeCachedOfflineAreaStore(listOf(area("partial", "Partial", status = CachedAreaStatus.Partial))),
        )
        partialState.loadManual()
        assertTrue(!partialState.coversVisibleBounds(inside))
    }

    private fun area(
        id: String,
        name: String,
        status: CachedAreaStatus = CachedAreaStatus.Ready,
        bytes: Long = 0L,
    ): CachedOfflineArea =
        CachedOfflineArea(
            id = id,
            name = name,
            detailLevel = CacheDetailLevel.Standard,
            bounds = LatLngBounds.from(54.0, -6.0, 53.0, -7.0),
            status = status,
            byteCount = bytes,
            statusMessage = null,
            region = null,
        )

    private class FakeCachedOfflineAreaStore(
        initialAreas: List<CachedOfflineArea> = emptyList(),
    ) : CachedOfflineAreaStore {
        var savedAreas: List<CachedOfflineArea> = initialAreas
            private set
        val removedMetadataIds = mutableListOf<String>()
        var clearedAllMetadata = false
            private set
        var clearedRasterCache = false
            private set

        override fun saveManualCachedAreas(areas: List<CachedOfflineArea>) {
            savedAreas = areas.toList()
        }

        override fun loadManualCachedAreas(): List<CachedOfflineArea> =
            savedAreas

        override fun clearManualRasterCache() {
            clearedRasterCache = true
            savedAreas = emptyList()
        }

        override fun removeCacheMetadata(id: String) {
            removedMetadataIds += id
        }

        override fun clearAllCacheMetadata() {
            clearedAllMetadata = true
        }
    }
}
