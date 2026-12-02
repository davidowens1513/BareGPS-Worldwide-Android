package ie.baregps.worldwide

import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class MapMarkerLayerController {
    private val savedWaypointMarkers = mutableListOf<Pair<SavedWaypoint, Marker>>()
    private val importedGpxMarkers = mutableListOf<Marker>()
    private var goToTargetMarker: Marker? = null
    private var goToTargetMarkerKey: String? = null

    fun waypointFor(marker: Marker): SavedWaypoint? =
        savedWaypointMarkers.firstOrNull { it.second == marker }?.first

    fun isGoToTargetMarker(marker: Marker): Boolean =
        goToTargetMarker == marker

    fun hasImportedGpxMarkers(): Boolean = importedGpxMarkers.isNotEmpty()

    fun replaceGoToTargetMarker(map: MapLibreMap, target: GoToTarget?, icon: Icon) {
        if (target == null) {
            clearGoToTargetMarker(map)
            return
        }
        val key = listOf(target.title, target.subtitle, target.coordinate.latitude, target.coordinate.longitude).joinToString("|")
        if (goToTargetMarker != null && goToTargetMarkerKey == key) return
        clearGoToTargetMarker(map)
        goToTargetMarker = map.addMarker(
            MarkerOptions()
                .position(target.coordinate)
                .title(target.title)
                .snippet(target.subtitle)
                .icon(icon)
        )
        goToTargetMarkerKey = key
    }

    fun clearGoToTargetMarker(map: MapLibreMap?) {
        val marker = goToTargetMarker ?: return
        map?.removeMarker(marker)
        goToTargetMarker = null
        goToTargetMarkerKey = null
    }

    fun clearImportedGpxMarkers(map: MapLibreMap) {
        importedGpxMarkers.forEach { map.removeMarker(it) }
        importedGpxMarkers.clear()
    }

    fun replaceSavedWaypointMarkers(
        map: MapLibreMap,
        personalWaypoints: List<SavedWaypoint>,
        importedWaypoints: List<SavedWaypoint>,
        personalIcon: Icon,
        importedIcon: Icon,
        subtitle: (SavedWaypoint) -> String,
    ) {
        savedWaypointMarkers.forEach { (_, marker) -> map.removeMarker(marker) }
        savedWaypointMarkers.clear()
        (personalWaypoints.map { it to personalIcon } + importedWaypoints.map { it to importedIcon }).forEach { (waypoint, icon) ->
            val marker = map.addMarker(
                MarkerOptions()
                    .position(waypoint.coordinate)
                    .title(waypoint.name)
                    .snippet(subtitle(waypoint))
                    .icon(icon)
            )
            savedWaypointMarkers += waypoint to marker
        }
    }

    fun replaceImportedGpxMarkers(
        map: MapLibreMap,
        waypoints: List<GpxWaypoint>,
        fileName: String,
        icon: Icon,
    ) {
        clearImportedGpxMarkers(map)
        waypoints.forEach { waypoint ->
            importedGpxMarkers += map.addMarker(
                MarkerOptions()
                    .position(waypoint.coordinate)
                    .title(waypoint.name)
                    .snippet(fileName)
                    .icon(icon)
            )
        }
    }
}
