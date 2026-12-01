package ie.baregps.worldwide

import ie.baregps.worldwide.core.IrishGrid
import org.maplibre.android.geometry.LatLng
import java.util.Locale

object WaypointFormatter {
    fun defaultName(existingNames: Collection<String> = emptyList(), nowMillis: Long = System.currentTimeMillis()): String =
        DefaultSaveName.unique(DefaultSaveName.today(nowMillis), existingNames)

    fun subtitle(waypoint: SavedWaypoint): String =
        IrishGrid.referenceForCoordinate(waypoint.latitude, waypoint.longitude)?.let { "Grid Ref: $it" }
            ?: decimalCoordinate(waypoint.latitude, waypoint.longitude)

    private fun decimalCoordinate(latitude: Double, longitude: Double): String =
        "%.5f, %.5f".format(Locale.getDefault(), latitude, longitude)
}

object SavedWaypointEditor {
    fun adding(
        existing: List<SavedWaypoint>,
        rawName: String,
        coordinate: LatLng,
        nowMillis: Long,
        idFactory: () -> String,
    ): List<SavedWaypoint> {
        val name = rawName.trim().ifEmpty { WaypointFormatter.defaultName(existing.map { it.name }, nowMillis) }
        return existing + SavedWaypoint(
            id = idFactory(),
            name = name,
            latitude = coordinate.latitude,
            longitude = coordinate.longitude,
            createdAt = nowMillis,
        )
    }

    fun renaming(existing: List<SavedWaypoint>, waypoint: SavedWaypoint, rawName: String): List<SavedWaypoint> {
        val name = rawName.trim().ifEmpty { waypoint.name }
        val updated = waypoint.copy(name = name)
        return existing.map { if (it.id == waypoint.id) updated else it }
    }

    fun deleting(existing: List<SavedWaypoint>, waypoint: SavedWaypoint): List<SavedWaypoint> =
        existing.filter { it.id != waypoint.id }
}
