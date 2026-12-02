package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedGpxFileActionCoordinatorTest {
    @Test
    fun openDismissesDialogsBeforeAction() {
        val calls = mutableListOf<String>()
        val coordinator = SavedGpxFileActionCoordinator(
            dismissLatestPanel = { calls += "panel" },
            dismissGpxHandlingDialog = { calls += "gpx" },
        )

        coordinator.open { calls += "action" }

        assertEquals(listOf("panel", "gpx", "action"), calls)
    }
}
