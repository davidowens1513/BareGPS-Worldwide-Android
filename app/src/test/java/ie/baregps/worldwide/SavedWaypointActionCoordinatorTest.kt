package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedWaypointActionCoordinatorTest {
    @Test
    fun goToDismissesWaypointsAndGpxDialogsBeforeAction() {
        val calls = mutableListOf<String>()
        val coordinator = SavedWaypointActionCoordinator(
            dismissWaypointsDialog = { calls += "waypoints" },
            dismissGpxHandlingDialog = { calls += "gpx" },
        )

        coordinator.goTo { calls += "action" }

        assertEquals(listOf("waypoints", "gpx", "action"), calls)
    }

    @Test
    fun editDismissesOnlyWaypointsDialogBeforeAction() {
        val calls = mutableListOf<String>()
        val coordinator = SavedWaypointActionCoordinator(
            dismissWaypointsDialog = { calls += "waypoints" },
            dismissGpxHandlingDialog = { calls += "gpx" },
        )

        coordinator.edit { calls += "action" }

        assertEquals(listOf("waypoints", "action"), calls)
    }
}
