package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MapLayerDisplayTest {
    @Test
    fun choicesKeepTheExpectedMapLayerOrder() {
        assertEquals(
            listOf("OpenTopo", "OpenBareMap", "OpenStreetMap", "Satellite"),
            MapLayerDisplay.choices,
        )
    }
}
