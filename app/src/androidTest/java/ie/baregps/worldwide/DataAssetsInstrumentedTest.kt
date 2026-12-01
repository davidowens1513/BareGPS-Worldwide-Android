package ie.baregps.worldwide

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ie.baregps.worldwide.data.BareGpsRepository
import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataAssetsInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun repositoryLoadsCoreIrelandDatasets() {
        val data = BareGpsRepository.load(context)

        assertTrue("Expected substantial hill dataset", data.peaks.size > 1_000)
        assertTrue("Expected substantial start-place dataset", data.startPlaces.size > 1_000)
        assertTrue("Expected provider trail summaries", data.trails.size > 1_000)
        assertTrue(data.startPlaces.any { it.provider == StartPlaceProvider.MountainViews })
        assertTrue(data.startPlaces.any { it.provider == StartPlaceProvider.Coillte })
        assertTrue(data.startPlaces.any { it.provider == StartPlaceProvider.SportIreland })
        assertTrue(data.startPlaces.any { it.provider == StartPlaceProvider.Outscape })
    }

    @Test
    fun carrauntoohilRecordIsPresentAndPlausible() {
        val carrauntoohil = BareGpsRepository.load(context).peaks.firstOrNull {
            it.name.equals("Carrauntoohil", ignoreCase = true)
        }

        assertTrue("Carrauntoohil should be present", carrauntoohil != null)
        carrauntoohil!!
        assertEquals(51.999, carrauntoohil.latitude, 0.02)
        assertEquals(-9.742, carrauntoohil.longitude, 0.02)
        assertEquals(1039.0, carrauntoohil.heightM, 5.0)
        assertFalse(carrauntoohil.mvIndex.isBlank())
    }

    @Test
    fun mapSupportBundleContainsGridFontsAndSprites() {
        val maps = context.assets.list("MapSupport.bundle/maps")?.toSet().orEmpty()

        assertTrue("Missing offline grid", "grid.mbtiles" in maps)
        assertTrue("Missing map fonts", context.assets.list("MapSupport.bundle")?.contains("fonts") == true)
        assertTrue("Missing map sprites", context.assets.list("MapSupport.bundle")?.contains("sprites") == true)
        assertFalse("Worldwide must not embed a regional basemap", "basemap.mbtiles" in maps)
    }

    @Test
    fun placenameAssetsAreBundledForSearchExpansion() {
        val rootAssets = context.assets.list("")?.toSet().orEmpty()

        assertTrue("Centres of population search asset missing", "CentresOfPopulationPlacenames.csv" in rootAssets)
        assertTrue("Townlands search asset missing", "TownlandsPlacenames.csv" in rootAssets)
    }

    @Test
    fun providerTrailDetailsCanBeLoadedOnDemand() {
        val data = BareGpsRepository.load(context)
        listOf(StartPlaceProvider.Coillte, StartPlaceProvider.SportIreland, StartPlaceProvider.Outscape).forEach { provider ->
            val overview = data.trails.firstOrNull { it.provider == provider }
            assertTrue("Missing $provider trail overview", overview != null)
            val detail = BareGpsRepository.loadTrailDetail(context, overview!!)
            assertTrue(
                "$provider trail detail should expose coordinates or mapped endpoints",
                detail.coordinateSegments.isNotEmpty() ||
                    (detail.startLatitude != null && detail.startLongitude != null && detail.finishLatitude != null && detail.finishLongitude != null)
            )
        }
    }
}
