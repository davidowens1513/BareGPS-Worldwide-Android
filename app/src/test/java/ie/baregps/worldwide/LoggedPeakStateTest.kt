package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoggedPeakStateTest {
    @Test
    fun emptyStateHasNoLoggedPeaks() {
        val state = LoggedPeakState()

        assertTrue(state.ids.isEmpty())
        assertFalse(state.isLogged("1"))
    }

    @Test
    fun loggedCountCountsMatchingIds() {
        val state = LoggedPeakState()
        state.replaceWith(setOf("1", "3"))

        assertEquals(2, state.loggedCount(listOf("1", "2", "3")))
    }
}
