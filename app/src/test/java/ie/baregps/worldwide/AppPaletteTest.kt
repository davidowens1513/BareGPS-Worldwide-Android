package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppPaletteTest {
    @Test
    fun markerOptionIdForProviderMatchesSettingsIds() {
        assertEquals("mvStartPoints", AppPalette.markerOptionIdForProvider(StartPlaceProvider.MountainViews))
        assertEquals("sportIrelandStartPoints", AppPalette.markerOptionIdForProvider(StartPlaceProvider.SportIreland))
        assertEquals("coillteStartPoints", AppPalette.markerOptionIdForProvider(StartPlaceProvider.Coillte))
        assertEquals("outscapeStartPoints", AppPalette.markerOptionIdForProvider(StartPlaceProvider.Outscape))
        assertNull(AppPalette.markerOptionIdForProvider(StartPlaceProvider.Unknown))
    }

    @Test
    fun defaultMarkerColorUsesAppBaseColorsForKnownGroups() {
        assertEquals(30, AppPalette.defaultMarkerColor("hills", blue = 10, green = 20, orange = 30))
        assertEquals(10, AppPalette.defaultMarkerColor("logged", blue = 10, green = 20, orange = 30))
        assertEquals(20, AppPalette.defaultMarkerColor("mvStartPoints", blue = 10, green = 20, orange = 30))
    }

}
