package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class CompassDampingTest {
    @Test
    fun rangeMapsFromImmediateResponseToHeavySmoothing() {
        assertEquals(1.0, CompassDamping.smoothingFactor(CompassDamping.NONE), 0.0001)
        assertEquals(0.18, CompassDamping.smoothingFactor(CompassDamping.DEFAULT), 0.0001)
        assertEquals(0.0324, CompassDamping.smoothingFactor(CompassDamping.PREVIOUS_MAXIMUM), 0.0001)
        assertEquals(0.00104976, CompassDamping.smoothingFactor(CompassDamping.HEAVY), 0.0000001)
    }

    @Test
    fun valuesAndSliderProgressAreClampedToSupportedRange() {
        assertEquals(CompassDamping.NONE, CompassDamping.normalized(-1f))
        assertEquals(CompassDamping.HEAVY, CompassDamping.normalized(2f))
        assertEquals(CompassDamping.DEFAULT, CompassDamping.normalized(Float.NaN))
        assertEquals(0.75f, CompassDamping.fromProgress(75))
        assertEquals(75, CompassDamping.progress(0.75f))
    }

    @Test
    fun legacyValuesMoveToLowerHalfWithoutChangingTheirSmoothing() {
        val previousMaximum = 1f
        val migratedMaximum = CompassDamping.migratedLegacyValue(previousMaximum)
        val previousDefault = 0.5f
        val migratedDefault = CompassDamping.migratedLegacyValue(previousDefault)

        assertEquals(CompassDamping.PREVIOUS_MAXIMUM, migratedMaximum)
        assertEquals(CompassDamping.DEFAULT, migratedDefault)
        assertEquals(0.0324, CompassDamping.smoothingFactor(migratedMaximum), 0.0001)
        assertEquals(0.18, CompassDamping.smoothingFactor(migratedDefault), 0.0001)
    }
}
