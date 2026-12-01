package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.maplibre.android.geometry.LatLngBounds

class OfflineCacheMetadataTest {
    @Test
    fun contextRoundTripsThroughJsonMetadata() {
        val context = OfflinePackContext("abc", "Wicklow", CacheDetailLevel.Deep)

        val decoded = OfflineCacheMetadata.decodeContext(OfflineCacheMetadata.encodeContext(context))

        assertEquals(context, decoded)
    }

    @Test
    fun decodeContextFallsBackToNameWhenIdIsMissing() {
        val metadata = """{"name":"Mournes","detailLevel":"light"}""".toByteArray(Charsets.UTF_8)

        assertEquals(
            OfflinePackContext("Mournes", "Mournes", CacheDetailLevel.Light),
            OfflineCacheMetadata.decodeContext(metadata),
        )
    }

    @Test
    fun decodeContextRejectsMissingName() {
        val metadata = """{"id":"abc","detailLevel":"standard"}""".toByteArray(Charsets.UTF_8)

        assertNull(OfflineCacheMetadata.decodeContext(metadata))
    }

    @Test
    fun resolvedAreaNameDefaultsAndAvoidsCollisions() {
        val existing = listOf(
            area("1", "Offline Area"),
            area("2", "Offline Area 2"),
        )

        assertEquals("Offline Area 3", OfflineCacheMetadata.resolvedAreaName(" ", existing))
    }

    @Test
    fun resolvedAreaNameIgnoresExcludedAreaWhenRenaming() {
        val existing = listOf(
            area("1", "Wicklow"),
            area("2", "Mournes"),
        )

        assertEquals("Wicklow", OfflineCacheMetadata.resolvedAreaName("Wicklow", existing, excludeId = "1"))
    }

    private fun area(id: String, name: String): CachedOfflineArea =
        CachedOfflineArea(
            id = id,
            name = name,
            detailLevel = CacheDetailLevel.Standard,
            bounds = LatLngBounds.from(54.0, -6.0, 53.0, -7.0),
            status = CachedAreaStatus.Ready,
            byteCount = 0L,
            statusMessage = null,
            region = null,
        )
}
