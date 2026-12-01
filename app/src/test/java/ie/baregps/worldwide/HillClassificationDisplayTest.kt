package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class HillClassificationDisplayTest {
    @Test
    fun expandedTextReturnsNullForNoCodes() {
        assertEquals(null, HillClassificationDisplay.expandedText(emptySet()))
    }

    @Test
    fun expandedTextUsesClassificationTitles() {
        assertEquals(
            "Arderin, Marilyn",
            HillClassificationDisplay.expandedText(linkedSetOf("A", "MA")),
        )
    }

    @Test
    fun expandedTextPreservesOrderedInput() {
        assertEquals(
            "Arderin, Hump, Marilyn",
            HillClassificationDisplay.expandedText(listOf("A", "HU", "MA")),
        )
    }

    @Test
    fun expandedTextDeduplicatesMappedTitles() {
        assertEquals(
            "Same, Other",
            HillClassificationDisplay.expandedText(linkedSetOf("A", "B", "C")) { code ->
                if (code == "C") "Other" else "Same"
            },
        )
    }

    @Test
    fun cardTextUsesIrishCardLabelsInIosOrder() {
        assertEquals(
            "Ard, Ard Beg, VL, HH, Carn, Bin, L100, RHP, CHP, Other",
            HillClassificationDisplay.cardText(
                listOf("OTHER", "COH", "RHP", "L100", "BIN", "4", "HH", "VL", "AB", "A"),
            ),
        )
    }

    @Test
    fun cardTextFiltersOutNonCardClassifications() {
        assertEquals(
            "Ard, Other",
            HillClassificationDisplay.cardText(
                listOf("MA", "A", "PT50_LEINSTER", "HU", "P500", "OTHER"),
            ),
        )
    }

    @Test
    fun cardTextReturnsNullWhenNoDisplayableIrishCodesMatch() {
        assertEquals(
            null,
            HillClassificationDisplay.cardText(listOf("MA", "HU", "PT50_MUNSTER")),
        )
    }
}
