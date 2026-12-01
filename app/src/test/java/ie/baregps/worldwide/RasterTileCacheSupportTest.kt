package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class RasterTileCacheSupportTest {
    @Test
    fun tileUrlsUseProviderCoordinateConventions() {
        val tile = RasterTileCoordinate(zoom = 12, column = 1234, row = 567)

        assertEquals("https://tile.opentopomap.org/12/1234/567.png", RasterTileCacheSupport.tileUrl("OpenTopo", tile))
        assertEquals("https://tile.openstreetmap.org/12/1234/567.png", RasterTileCacheSupport.tileUrl("OpenStreetMap", tile))
        assertEquals(
            "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/12/567/1234",
            RasterTileCacheSupport.tileUrl("Satellite", tile),
        )
        assertNull(RasterTileCacheSupport.tileUrl("OpenBareMap", tile))
    }

    @Test
    fun tileFileUsesLayerZoomColumnAndRowPath() {
        val file = RasterTileCacheSupport.tileFile(File("/tmp/cache"), "Satellite", RasterTileCoordinate(1, 2, 3))

        assertEquals(File("/tmp/cache/Satellite/1/2/3.png"), file)
    }
}
