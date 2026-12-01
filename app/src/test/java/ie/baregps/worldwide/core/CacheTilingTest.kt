package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CacheTilingTest {
    @Test
    fun tileEnumerationIncludesAllZoomLevels() {
        val bounds = GeoBounds(south = 53.0, west = -8.1, north = 53.1, east = -8.0)

        val tiles = CacheTiling.tilesForBounds(bounds, minZoom = 8, maxZoom = 9)

        assertTrue(tiles.isNotEmpty())
        assertTrue(tiles.any { it.zoom == 8 })
        assertTrue(tiles.any { it.zoom == 9 })
        assertEquals(tiles.size, tiles.distinct().size)
    }

    @Test
    fun effectiveZoomRangeShrinksToRespectLimit() {
        val bounds = GeoBounds(south = 51.0, west = -11.0, north = 56.0, east = -5.0)

        val range = CacheTiling.effectiveZoomRange(bounds, minZoom = 6, requestedMaxZoom = 16, sourceMaxZoom = 19, appMaxZoom = 16, tileLimit = 5_500)

        assertNotNull(range)
        assertTrue(range!!.last < 16)
        assertTrue(CacheTiling.tilesForBounds(bounds, range.first, range.last).size <= 5_500)
    }

    @Test
    fun effectiveZoomRangeReturnsNullWhenMinimumStillTooLarge() {
        val world = GeoBounds(south = -80.0, west = -170.0, north = 80.0, east = 170.0)

        assertNull(CacheTiling.effectiveZoomRange(world, minZoom = 8, requestedMaxZoom = 8, sourceMaxZoom = 19, appMaxZoom = 19, tileLimit = 1))
    }
}
