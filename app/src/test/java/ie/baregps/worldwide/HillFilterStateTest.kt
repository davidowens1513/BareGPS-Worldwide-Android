package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HillFilterStateTest {
    @Test
    fun selectingClassificationClearsHeightBandsAndUsesClassificationSchema() {
        val state = HillFilterState()
        state.toggleHeightBand("600")

        state.toggleClassification("Simms")

        assertEquals(FilterSchema.Classification, state.selectedSchema)
        assertEquals(setOf("Simms"), state.selectedClassificationCodes)
        assertTrue(state.selectedHeightBandIds.isEmpty())
    }

    @Test
    fun selectingHeightBandClearsClassificationsAndUsesHeightSchema() {
        val state = HillFilterState()
        state.toggleClassification("Arderin")

        state.toggleHeightBand("900")

        assertEquals(FilterSchema.Height, state.selectedSchema)
        assertTrue(state.selectedClassificationCodes.isEmpty())
        assertEquals(setOf("900"), state.selectedHeightBandIds)
    }

    @Test
    fun togglingExistingSelectionsRemovesThem() {
        val state = HillFilterState()

        state.toggleClassification("Vandeleur")
        state.toggleClassification("Vandeleur")
        state.toggleHeightBand("700")
        state.toggleHeightBand("700")

        assertFalse("Vandeleur" in state.selectedClassificationCodes)
        assertFalse("700" in state.selectedHeightBandIds)
    }

    @Test
    fun schemaCanChangeWithoutChangingSelections() {
        val state = HillFilterState()
        state.toggleClassification("Binnion")

        state.selectSchema(FilterSchema.Height)

        assertEquals(FilterSchema.Height, state.selectedSchema)
        assertEquals(setOf("Binnion"), state.selectedClassificationCodes)
    }

    @Test
    fun activeFilterOnlyReflectsSelectedSchema() {
        val state = HillFilterState()
        state.toggleClassification("Binnion")

        assertTrue(state.hasActiveFilter)

        state.selectSchema(FilterSchema.Height)

        assertFalse(state.hasActiveFilter)

        state.toggleHeightBand("600")

        assertTrue(state.hasActiveFilter)
    }
}
