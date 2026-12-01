package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class WaypointFormatterTest {
    @Test
    fun defaultNameUsesDate() {
        assertEquals(
            "1970-01-01",
            WaypointFormatter.defaultName(nowMillis = 0L),
        )
    }

    @Test
    fun defaultNameAppendsNumberWhenDateAlreadyExists() {
        assertEquals(
            "1970-01-01 3",
            WaypointFormatter.defaultName(
                existingNames = listOf("1970-01-01", "1970-01-01 2"),
                nowMillis = 0L,
            ),
        )
    }

    @Test
    fun subtitleUsesGridReferenceWhenAvailable() {
        val waypoint = SavedWaypoint("1", "Dublin", 53.3498, -6.2603, 0L)

        assertEquals(
            "Grid Ref: O 15901 34671",
            WaypointFormatter.subtitle(waypoint),
        )
    }

    @Test
    fun subtitleFallsBackToDecimalCoordinateOutsideIrishGrid() {
        val waypoint = SavedWaypoint("1", "Paris", 48.8566, 2.3522, 0L)

        assertEquals(
            "48.85660, 2.35220",
            WaypointFormatter.subtitle(waypoint),
        )
    }

    @Test
    fun addingWaypointTrimsNameAndAppendsNewWaypoint() {
        val existing = listOf(SavedWaypoint("old", "Old", 52.0, -7.0, 1L))
        val updated = SavedWaypointEditor.adding(
            existing = existing,
            rawName = "  New point  ",
            coordinate = LatLng(53.0, -8.0),
            nowMillis = 2L,
            idFactory = { "new" },
        )

        assertEquals(2, updated.size)
        assertEquals(existing.first(), updated.first())
        assertEquals(SavedWaypoint("new", "New point", 53.0, -8.0, 2L), updated.last())
    }

    @Test
    fun addingWaypointUsesDefaultNameWhenBlank() {
        val updated = SavedWaypointEditor.adding(
            existing = emptyList(),
            rawName = "   ",
            coordinate = LatLng(53.3498, -6.2603),
            nowMillis = 2L,
            idFactory = { "new" },
        )

        assertEquals("1970-01-01", updated.single().name)
    }

    @Test
    fun renamingWaypointKeepsOldNameWhenBlank() {
        val waypoint = SavedWaypoint("1", "Old", 53.0, -8.0, 1L)

        assertEquals(
            listOf(waypoint),
            SavedWaypointEditor.renaming(listOf(waypoint), waypoint, " "),
        )
    }

    @Test
    fun renamingWaypointUpdatesOnlyMatchingWaypoint() {
        val first = SavedWaypoint("1", "Old", 53.0, -8.0, 1L)
        val second = SavedWaypoint("2", "Other", 54.0, -9.0, 2L)

        assertEquals(
            listOf(first.copy(name = "New"), second),
            SavedWaypointEditor.renaming(listOf(first, second), first, "New"),
        )
    }

    @Test
    fun deletingWaypointRemovesOnlyMatchingWaypoint() {
        val first = SavedWaypoint("1", "Old", 53.0, -8.0, 1L)
        val second = SavedWaypoint("2", "Other", 54.0, -9.0, 2L)

        assertEquals(
            listOf(second),
            SavedWaypointEditor.deleting(listOf(first, second), first),
        )
    }
}
