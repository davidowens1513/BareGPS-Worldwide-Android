package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class IrishGridTest {
    @Test
    fun coordinateRoundTripsThroughGridReference() {
        val carrauntoohil = GeoPoint(51.9995, -9.7426)

        val reference = IrishGrid.referenceForCoordinate(carrauntoohil.latitude, carrauntoohil.longitude)
        val roundTrip = IrishGrid.coordinateForReference(reference.orEmpty())

        assertNotNull(reference)
        assertNotNull(roundTrip)
        assertEquals(carrauntoohil.latitude, roundTrip!!.latitude, 0.00025)
        assertEquals(carrauntoohil.longitude, roundTrip.longitude, 0.00025)
    }

    @Test
    fun rejectsCoordinatesOutsideIreland() {
        assertNull(IrishGrid.referenceForCoordinate(48.8566, 2.3522))
        assertNull(IrishGrid.referenceForCoordinate(57.0, -8.0))
    }

    @Test
    fun parsesSpacedAndCompactReferences() {
        val spaced = IrishGrid.coordinateForReference("V 80300 84400")
        val compact = IrishGrid.coordinateForReference("V8030084400")

        assertNotNull(spaced)
        assertNotNull(compact)
        assertEquals(spaced!!.latitude, compact!!.latitude, 0.000001)
        assertEquals(spaced.longitude, compact.longitude, 0.000001)
    }

    @Test
    fun rejectsMalformedReferences() {
        assertNull(IrishGrid.coordinateForReference(""))
        assertNull(IrishGrid.coordinateForReference("I 123 456"))
        assertNull(IrishGrid.coordinateForReference("V 123 4567"))
        assertNull(IrishGrid.coordinateForReference("V ABCDE"))
    }
}
