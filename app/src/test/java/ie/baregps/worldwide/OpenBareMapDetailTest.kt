package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenBareMapDetailTest {
    @Test
    fun `defaults match Worldwide build 136`() {
        assertEquals(
            setOf("hillshade", "landCover", "boundaries", "minorRoads", "railwaysAndStations", "hikingRoutes"),
            OpenBareMapDetail.defaultVisible.map(OpenBareMapDetail::rawValue).toSet(),
        )
    }

    @Test
    fun `minor road and railway variants use prefixes`() {
        assertTrue("roads-minor--ground--6".matches(OpenBareMapDetail.MinorRoads))
        assertTrue("railways--bridge--4".matches(OpenBareMapDetail.RailwaysAndStations))
    }

    private fun String.matches(detail: OpenBareMapDetail): Boolean =
        this in detail.layerIds || detail.layerPrefixes.any(::startsWith)
}
