package ie.baregps.worldwide

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataAssetsInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun mapSupportBundleContainsGridFontsAndSprites() {
        val maps = context.assets.list("MapSupport.bundle/maps")?.toSet().orEmpty()

        assertTrue("Missing offline grid", "grid.mbtiles" in maps)
        assertTrue("Missing map fonts", context.assets.list("MapSupport.bundle")?.contains("fonts") == true)
        assertTrue("Missing map sprites", context.assets.list("MapSupport.bundle")?.contains("sprites") == true)
        assertFalse("Worldwide must not embed a regional basemap", "basemap.mbtiles" in maps)
    }

    @Test
    fun irelandOnlyDatasetsAreNotBundled() {
        val rootAssets = context.assets.list("")?.toSet().orEmpty()

        assertFalse("Centres of population asset should not be bundled", "CentresOfPopulationPlacenames.csv" in rootAssets)
        assertFalse("Townlands placename asset should not be bundled", "TownlandsPlacenames.csv" in rootAssets)
        assertFalse("Irish hill dataset should not be bundled", "RegionPeakDataset.json" in rootAssets)
        assertFalse("Irish trail dataset should not be bundled", "SportIrelandTrailSummaries.json" in rootAssets)
    }
}
