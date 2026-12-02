package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class GridOpacityTest {
    @Test
    fun missingOrUnknownPreferenceUsesSemiTransparentDefault() {
        assertEquals(GridOpacity.SemiTransparent, GridOpacity.fromRaw(null))
        assertEquals(GridOpacity.SemiTransparent, GridOpacity.fromRaw("unknown"))
    }

    @Test
    fun statesProvideTransparentSemiTransparentAndOpaqueBackgrounds() {
        assertEquals(0, GridOpacity.Transparent.backgroundAlpha)
        assertEquals(130, GridOpacity.SemiTransparent.backgroundAlpha)
        assertEquals(255, GridOpacity.Opaque.backgroundAlpha)
    }

    @Test
    fun semiTransparentTitleWrapsAtHyphen() {
        assertEquals("Semi-\ntransparent", GridOpacity.SemiTransparent.title)
    }
}
