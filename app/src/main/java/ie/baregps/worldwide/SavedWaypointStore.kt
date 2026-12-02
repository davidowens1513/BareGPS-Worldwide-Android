package ie.baregps.worldwide

import org.maplibre.android.geometry.LatLng
import java.util.Locale

interface SavedWaypointRepository {
    fun all(): List<SavedWaypoint>
    fun sortedByName(): List<SavedWaypoint>
    fun add(rawName: String, coordinate: LatLng, nowMillis: Long, idFactory: () -> String)
    fun rename(waypoint: SavedWaypoint, rawName: String)
    fun delete(waypoint: SavedWaypoint)
    fun defaultName(coordinate: LatLng): String
    fun subtitle(waypoint: SavedWaypoint): String
}

class SavedWaypointStore(
    private val appPreferences: AppPreferences,
) : SavedWaypointRepository {
    override fun all(): List<SavedWaypoint> =
        appPreferences.loadSavedWaypoints()

    override fun sortedByName(): List<SavedWaypoint> =
        all().sortedBy { it.name.lowercase(Locale.getDefault()) }

    override fun add(rawName: String, coordinate: LatLng, nowMillis: Long, idFactory: () -> String) {
        save(
            SavedWaypointEditor.adding(
                existing = all(),
                rawName = rawName,
                coordinate = coordinate,
                nowMillis = nowMillis,
                idFactory = idFactory,
            )
        )
    }

    override fun rename(waypoint: SavedWaypoint, rawName: String) {
        save(SavedWaypointEditor.renaming(all(), waypoint, rawName))
    }

    override fun delete(waypoint: SavedWaypoint) {
        save(SavedWaypointEditor.deleting(all(), waypoint))
    }

    override fun defaultName(coordinate: LatLng): String =
        WorldwideCoordinates.reference(coordinate.latitude, coordinate.longitude, appPreferences)
            ?.let { "Waypoint $it" }
            ?: "Waypoint"

    override fun subtitle(waypoint: SavedWaypoint): String =
        WorldwideCoordinates.reference(waypoint.latitude, waypoint.longitude, appPreferences)?.let { "Grid Ref: $it" }
            ?: WaypointFormatter.subtitle(waypoint)

    private fun save(waypoints: List<SavedWaypoint>) {
        appPreferences.saveSavedWaypoints(waypoints)
    }
}
