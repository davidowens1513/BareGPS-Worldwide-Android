package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StartPlaceFilterStateTest {
    @Test
    fun startsWithMountainViewsVisibleAndNoRouteLengthFilter() {
        val state = StartPlaceFilterState()

        assertEquals(setOf(StartPlaceProvider.MountainViews), state.visibleProviders)
        assertEquals(StartPlaceRouteLengthFilter.Off, state.routeLengthFilter)
        assertNull(state.minimumRouteLengthMeters)
    }

    @Test
    fun toggleProviderAddsAndRemovesVisibility() {
        val state = StartPlaceFilterState()

        state.toggleProvider(StartPlaceProvider.Coillte)
        assertTrue(state.isProviderVisible(StartPlaceProvider.Coillte))

        state.toggleProvider(StartPlaceProvider.Coillte)
        assertFalse(state.isProviderVisible(StartPlaceProvider.Coillte))
    }

    @Test
    fun routeLengthFilterExposesMinimumMeters() {
        val state = StartPlaceFilterState()

        state.selectRouteLengthFilter(StartPlaceRouteLengthFilter.Minimum3000)

        assertEquals(StartPlaceRouteLengthFilter.Minimum3000, state.routeLengthFilter)
        assertEquals(3_000.0, state.minimumRouteLengthMeters)
    }
}
