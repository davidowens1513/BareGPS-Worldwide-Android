package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarkerZoomPresentationTest {
    @Test fun matchesIosAtEveryBoundary() {
        assertEquals(6, MarkerZoomPresentation.at(6.99).dotDiameterDp)
        assertEquals(9, MarkerZoomPresentation.at(7.0).dotDiameterDp)
        assertEquals(9, MarkerZoomPresentation.at(8.99).dotDiameterDp)
        assertEquals(12, MarkerZoomPresentation.at(9.0).dotDiameterDp)
        assertEquals(12, MarkerZoomPresentation.at(10.99).dotDiameterDp)
        assertNull(MarkerZoomPresentation.at(11.0).dotDiameterDp)
        assertNull(MarkerZoomPresentation.at(16.0).dotDiameterDp)
    }
    @Test fun movementWithinBandKeepsSamePresentation() {
        assertEquals(MarkerZoomPresentation.at(9.01), MarkerZoomPresentation.at(10.99))
        assertEquals(MarkerZoomPresentation.at(11.0), MarkerZoomPresentation.at(18.0))
    }
}
