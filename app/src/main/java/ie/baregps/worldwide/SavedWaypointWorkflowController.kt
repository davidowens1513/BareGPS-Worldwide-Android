package ie.baregps.worldwide

import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import java.util.UUID

class SavedWaypointWorkflowController(
    private val waypointDialogBuilder: WaypointDialogBuilder,
    private val savedWaypointStore: SavedWaypointRepository,
    private val savedWaypointActionCoordinator: SavedWaypointActionCoordinator,
    private val savedWaypointMapController: SavedWaypointMapController,
    private val map: () -> MapLibreMap?,
    private val waypointMarkerColor: () -> Int,
    private val refreshWaypointsDialog: () -> Unit,
    private val startGoTo: (SavedWaypoint) -> Unit,
) {
    fun sortedWaypoints(): List<SavedWaypoint> =
        savedWaypointStore.sortedByName()

    fun subtitle(waypoint: SavedWaypoint): String =
        savedWaypointStore.subtitle(waypoint)

    fun promptSave(coordinate: LatLng) {
        waypointDialogBuilder.promptSave(coordinate, savedWaypointStore.defaultName(coordinate), ::save)
    }

    fun showActions(waypoint: SavedWaypoint) {
        waypointDialogBuilder.showWaypointActions(
            waypoint = waypoint,
            subtitle = subtitle(waypoint),
            onGoTo = { selected -> savedWaypointActionCoordinator.goTo { startGoTo(selected) } },
            onRename = { selected -> savedWaypointActionCoordinator.edit { promptRename(selected) } },
            onDelete = { selected -> savedWaypointActionCoordinator.edit { confirmDelete(selected) } },
        )
    }

    fun promptRename(waypoint: SavedWaypoint) {
        waypointDialogBuilder.promptRename(waypoint) { selectedWaypoint, name ->
            savedWaypointStore.rename(selectedWaypoint, name)
            refresh()
        }
    }

    fun confirmDelete(waypoint: SavedWaypoint) {
        waypointDialogBuilder.confirmDelete(waypoint) { selectedWaypoint ->
            savedWaypointStore.delete(selectedWaypoint)
            refresh()
        }
    }

    fun reloadMarkers() {
        savedWaypointMapController.reload(
            map = map(),
            waypoints = savedWaypointStore.all(),
            markerColor = waypointMarkerColor(),
            subtitle = ::subtitle,
        )
    }

    private fun save(rawName: String, coordinate: LatLng) {
        savedWaypointStore.add(rawName, coordinate, System.currentTimeMillis()) { UUID.randomUUID().toString() }
        refresh()
    }

    private fun refresh() {
        reloadMarkers()
        refreshWaypointsDialog()
    }
}
