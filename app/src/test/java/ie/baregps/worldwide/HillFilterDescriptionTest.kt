package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class HillFilterDescriptionTest {
    @Test
    fun currentReturnsAllHillsForEmptyClassificationSelection() {
        assertEquals(
            "All hills",
            HillFilterDescription.current(
                schema = FilterSchema.Classification,
                selectedClassificationCodes = emptySet(),
                selectedHeightBandIds = emptySet(),
                heightBandTitlesById = emptyMap(),
            ),
        )
    }

    @Test
    fun currentFormatsClassificationTitlesAlphabetically() {
        assertEquals(
            "Arderin, Marilyn",
            HillFilterDescription.current(
                schema = FilterSchema.Classification,
                selectedClassificationCodes = setOf("MA", "A"),
                selectedHeightBandIds = emptySet(),
                heightBandTitlesById = emptyMap(),
            ),
        )
    }

    @Test
    fun currentFormatsHeightBandTitlesAlphabetically() {
        assertEquals(
            "400-500m, 600m+",
            HillFilterDescription.current(
                schema = FilterSchema.Height,
                selectedClassificationCodes = emptySet(),
                selectedHeightBandIds = setOf("600_plus", "400_500"),
                heightBandTitlesById = mapOf("600_plus" to "600m+", "400_500" to "400-500m"),
            ),
        )
    }
}
