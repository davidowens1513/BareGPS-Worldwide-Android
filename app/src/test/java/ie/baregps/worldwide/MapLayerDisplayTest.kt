package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MapLayerDisplayTest {
    @Test
    fun `downloaded region status matches build 136`() {
        assertEquals(
            "Showing: OpenBareMap — Azores\nDownloaded regions switch automatically as you pan.",
            MapLayerDisplay.currentDescription("OpenBareMap", "Azores"),
        )
        assertEquals(
            "OpenBareMap — Azores",
            MapLayerDisplay.openBareMapTitle(true, "OpenBareMap", "Azores"),
        )
    }

    @Test
    fun `fallback status names OpenTopoMap`() {
        assertEquals(
            "Showing: OpenTopoMap (fallback)\nNo downloaded OpenBareMap covers this area. OpenTopoMap availability varies by area and zoom.",
            MapLayerDisplay.currentDescription("OpenBareMap", null),
        )
        assertEquals(
            "OpenBareMap — using OpenTopoMap fallback",
            MapLayerDisplay.openBareMapTitle(true, "OpenBareMap", null),
        )
        assertEquals("OpenTopoMap", MapLayerDisplay.title("OpenTopo"))
    }
}
