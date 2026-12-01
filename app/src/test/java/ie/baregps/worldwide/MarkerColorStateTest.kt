package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkerColorStateTest {
    @Test
    fun colorFallsBackToDefaultWhenOptionHasNotBeenLoaded() {
        val state = MarkerColorState(defaultColor = { optionId -> optionId.length })

        assertEquals(5, state.color("hills"))
    }

    @Test
    fun paletteComesFromConfiguredProvider() {
        val state = MarkerColorState(
            defaultColor = { 0 },
            paletteProvider = { listOf(10, 20, 30) },
        )

        assertEquals(listOf(10, 20, 30), state.palette())
    }
}
