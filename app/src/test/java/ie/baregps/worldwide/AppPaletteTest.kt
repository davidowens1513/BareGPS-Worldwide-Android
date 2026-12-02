package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class AppPaletteTest {
    @Test
    fun defaultMarkerColorUsesAppBaseColorsForKnownGroups() {
        assertEquals(10, AppPalette.defaultMarkerColor("waypoints", blue = 10, green = 20, orange = 30))
        assertEquals(20, AppPalette.defaultMarkerColor("importedWaypoints", blue = 10, green = 20, orange = 30))
    }

}
