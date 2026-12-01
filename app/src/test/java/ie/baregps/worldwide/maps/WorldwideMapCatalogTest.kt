package ie.baregps.worldwide.maps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WorldwideMapCatalogTest {
    @Test
    fun `Azores opens at Ponta Delgada like the iOS app`() {
        val region = WorldwideMapCatalog.decode(File("src/main/assets/WorldwideMapCatalog.json").readText())
            .single { it.id == "azores" }

        val opening = region.openingView()

        assertEquals(37.7423, opening.latitude, 0.000001)
        assertEquals(-25.67093, opening.longitude, 0.000001)
        assertEquals(12.0, opening.zoom, 0.0)
        assertTrue(region.contains(opening.latitude, opening.longitude))
    }

    private val azores =
        """
        [{
          "id":"azores",
          "title":"Azores",
          "version":"2.0.1",
          "url":"https://downloads.appsbyonzy.dev/OpenBareMap/azores/2.0.1/app-bundles-v1/android/OpenBareMap-Azores-Android-Bundle.zip",
          "sha256":"db23074c4e759bfd20f2a6b8e9f078d363d07416c091a34c2e4bc1ad5bc8d3b3",
          "bytes":77464608,
          "bounds":[-31.38,36.86,-24.94,39.8],
          "coveragePolygons":[[[[-26.04,37.61],[-25.06,37.61],[-25.06,37.98],[-26.04,37.98],[-26.04,37.61]]]],
          "group":{"id":"atlantic-islands","title":"Atlantic Islands","order":6}
        }]
        """.trimIndent()

    @Test
    fun decodesAndroidReleaseMetadataAndCoverage() {
        val region = WorldwideMapCatalog.decode(azores).single()

        assertEquals("Azores", region.title)
        assertEquals(77_464_608L, region.bytes)
        assertEquals("Atlantic Islands", region.group?.title)
        assertTrue(region.contains(37.74, -25.67))
        assertFalse(region.contains(38.7, -25.67))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsIosBundleUrls() {
        WorldwideMapCatalog.decode(azores.replace("/android/", "/ios/").replace("-Android-", "-iOS-"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateIds() {
        WorldwideMapCatalog.decode("[${azores.removePrefix("[").removeSuffix("]")},${azores.removePrefix("[").removeSuffix("]")}]")
    }

    @Test
    fun bundledCatalogContainsOnlyAndroidEditions() {
        val catalog = WorldwideMapCatalog.decode(File("src/main/assets/WorldwideMapCatalog.json").readText())

        assertEquals(136, catalog.size)
        assertTrue(catalog.all { "/android/" in it.url && it.url.endsWith("-Android-Bundle.zip") })
        assertEquals(77_464_608L, catalog.single { it.id == "azores" }.bytes)
        assertTrue(catalog.any { it.id == "ireland" })
        assertTrue(catalog.any { it.id == "greenland-arctic-circle-trail" })
    }

    @Test
    fun `selection follows map centre rather than last opened region`() {
        val catalog = WorldwideMapCatalog.decode(File("src/main/assets/WorldwideMapCatalog.json").readText())
        val installed = listOf(
            catalog.single { it.id == "us-big-bend" },
            catalog.single { it.id == "azores" },
        )

        assertEquals("azores", WorldwideMapSelection.regionAt(37.7423, -25.67093, installed)?.id)
        assertEquals("us-big-bend", WorldwideMapSelection.regionAt(29.35, -103.41, installed)?.id)
        assertEquals(null, WorldwideMapSelection.regionAt(51.5, -0.12, installed))
    }

    @Test
    fun `overlapping installed regions are selected deterministically by id`() {
        val region = WorldwideMapCatalog.decode(azores).single()
        val later = region.copy(id = "z-overlap", title = "Later")
        val earlier = region.copy(id = "a-overlap", title = "Earlier")

        assertEquals("a-overlap", WorldwideMapSelection.regionAt(37.74, -25.67, listOf(later, earlier))?.id)
    }
}
