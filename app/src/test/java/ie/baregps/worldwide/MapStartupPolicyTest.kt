package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.maps.WorldwideMapOpeningView
import org.junit.Assert.assertEquals
import org.junit.Test

class MapStartupPolicyTest {
    @Test
    fun rememberedLocationTakesPriorityAndUsesCurrentLocationZoom() {
        val remembered = GeoPoint(53.3498, -6.2603)
        val region = WorldwideMapOpeningView(51.0, -8.0, 7.0)

        assertEquals(MapStartupView(remembered, 14.0), MapStartupPolicy.resolve(remembered, region))
    }

    @Test
    fun activeRegionIsUsedWhenNoLocationHasBeenRemembered() {
        val region = WorldwideMapOpeningView(51.0, -8.0, 7.0)

        assertEquals(
            MapStartupView(GeoPoint(51.0, -8.0), 7.0),
            MapStartupPolicy.resolve(null, region),
        )
    }

    @Test
    fun freshInstallRetainsExistingGlobalFallback() {
        assertEquals(MapStartupView(GeoPoint(20.0, 0.0), 2.0), MapStartupPolicy.resolve(null, null))
    }

    @Test
    fun invalidRememberedLocationFallsBackSafely() {
        assertEquals(
            MapStartupPolicy.freshInstallView,
            MapStartupPolicy.resolve(GeoPoint(91.0, 0.0), null),
        )
    }
}
