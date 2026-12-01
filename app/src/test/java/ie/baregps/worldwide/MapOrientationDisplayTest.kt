package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MapOrientationDisplayTest {
    @Test
    fun headsUpUsesLocationBearingWhenAvailable() {
        assertEquals(
            123.0,
            MapOrientationDisplay.cameraBearing(
                mode = MapOrientationMode.HeadsUp,
                hasLocationBearing = true,
                locationBearingDegrees = 123f,
            ),
            0.0,
        )
    }

    @Test
    fun headsUpFallsBackNorthWhenLocationBearingIsUnavailable() {
        assertEquals(
            0.0,
            MapOrientationDisplay.cameraBearing(
                mode = MapOrientationMode.HeadsUp,
                hasLocationBearing = false,
                locationBearingDegrees = 123f,
            ),
            0.0,
        )
    }

    @Test
    fun northUpAlwaysUsesNorthBearing() {
        assertEquals(
            0.0,
            MapOrientationDisplay.cameraBearing(
                mode = MapOrientationMode.NorthUp,
                hasLocationBearing = true,
                locationBearingDegrees = 123f,
            ),
            0.0,
        )
    }
}
