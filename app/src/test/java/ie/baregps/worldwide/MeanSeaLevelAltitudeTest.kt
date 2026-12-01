package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MeanSeaLevelAltitudeTest {
    @Test
    fun egm96IrelandGeoidInterpolatesLocationDependentUndulation() {
        assertEquals(56.87, Egm96IrelandGeoid.heightMeters(53.0, -8.0)!!, 0.01)
        assertEquals(56.02, Egm96IrelandGeoid.heightMeters(53.3498, -6.2603)!!, 0.05)
        assertEquals(58.20, Egm96IrelandGeoid.heightMeters(52.0, -9.74)!!, 0.05)
        assertEquals(null, Egm96IrelandGeoid.heightMeters(48.0, -8.0))
    }
}
