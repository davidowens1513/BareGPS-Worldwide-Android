package ie.baregps.worldwide.maps

import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class OpenBareMapIntegrationBundleTest {
    @Test
    fun installsRealBundleWhenProvided() {
        val bundle = File(System.getProperty("openbaremap.bundle", "").orEmpty())
        assumeTrue("Run with -PmapBundle=/absolute/path/to/Android-Bundle.zip", bundle.isFile)
        val region = WorldwideMapCatalog.decode(File("src/main/assets/WorldwideMapCatalog.json").readText())
            .single { it.id == "azores" }
        val storage = Files.createTempDirectory("azores-install-test").toFile()
        try {
            val installed = OpenBareMapIntegrationBundle.install(bundle, region, storage)
            OpenBareMapResources.verify(installed)
            assertTrue(File(installed, "maps/basemap.mbtiles").length() > 0)
            assertTrue(OpenBareMapResources.prepareStyle(installed).contains("mbtiles://"))
        } finally {
            storage.deleteRecursively()
        }
    }
}
