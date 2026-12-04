package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Test

class MapSettingsStateTest {
    @Test
    fun snailTrailIsOffByDefault() {
        assertFalse(MapSettingsState().showsSnailTrail)
    }
}
