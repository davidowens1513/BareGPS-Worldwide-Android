package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class GoToSessionStateTest {
    @Test
    fun startsAndClearsTarget() {
        val state = GoToSessionState()
        val target = GoToTarget("Hill", "Subtitle", LatLng(53.0, -6.0))

        state.start(target)

        assertTrue(state.isActive)
        assertEquals(target, state.target)

        state.clear()

        assertFalse(state.isActive)
        assertNull(state.target)
    }
}
