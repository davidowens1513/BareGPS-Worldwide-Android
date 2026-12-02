package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MapMarkerDisplayTest {
    @Test
    fun currentLocationDirectionIsHiddenWhenLocationBearingIsUnavailable() {
        assertEquals(
            null,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = null, mapBearingDegrees = 120.0),
        )
    }

    @Test
    fun currentLocationDirectionOffsetsByMapBearingAndWrapsPositive() {
        assertEquals(
            330.0,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = 10.0, mapBearingDegrees = 40.0)!!,
            0.0,
        )
        assertEquals(
            20.0,
            MapMarkerDisplay.currentLocationDirectionDegrees(locationBearingDegrees = 400.0, mapBearingDegrees = 20.0)!!,
            0.0,
        )
    }
}
