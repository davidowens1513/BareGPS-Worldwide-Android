package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class HillClassificationOrderingTest {
    @Test
    fun orderedCodesUsesPreferredOrderForKnownCodes() {
        assertEquals(
            listOf("A", "C"),
            HillClassificationOrdering.orderedCodes(
                codes = setOf("C", "A"),
                preferredOrder = listOf("A", "B", "C"),
            ),
        )
    }

    @Test
    fun orderedCodesPlacesUnknownCodesAfterKnownCodesAlphabetically() {
        assertEquals(
            listOf("A", "B", "X", "Z"),
            HillClassificationOrdering.orderedCodes(
                codes = setOf("Z", "B", "X", "A"),
                preferredOrder = listOf("A", "B", "C"),
            ),
        )
    }
}
