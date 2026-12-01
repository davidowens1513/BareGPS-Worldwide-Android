package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedGpxFileActionCoordinatorTest {
    @Test
    fun runDismissesDialogsBeforeAction() {
        val calls = mutableListOf<String>()
        val coordinator = SavedGpxFileActionCoordinator(
            dismissLatestPanel = { calls += "panel" },
            dismissGpxHandlingDialog = { calls += "gpx" },
        )

        coordinator.run { calls += "action" }

        assertEquals(listOf("panel", "gpx", "action"), calls)
    }
}
