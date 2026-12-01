package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class MapPointDisplayTest {
    @Test
    fun referenceTextPrefersIrishGridReference() {
        assertEquals(
            "V 80300 84400",
            MapPointDisplay.referenceText(52.0, -9.0, gridReferenceForCoordinate = { _, _ -> "V 80300 84400" }),
        )
    }

    @Test
    fun referenceTextFallsBackToDecimalCoordinates() {
        assertEquals(
            "48.85660, 2.35220",
            MapPointDisplay.referenceText(48.8566, 2.3522, gridReferenceForCoordinate = { _, _ -> null }, locale = Locale.US),
        )
    }

    @Test
    fun goToSubtitleLabelsTheSelectedPointReference() {
        assertEquals("Grid Ref: V 80300 84400", MapPointDisplay.goToSubtitle("V 80300 84400"))
    }
}
