package ie.baregps.worldwide

import android.content.Context
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.maps.MapLibreMap

class SavedWaypointMapController(
    private val context: Context,
    private val markerLayerController: MapMarkerLayerController,
    private val markerBitmapFactory: MarkerBitmapFactory,
) {
    fun reload(
        map: MapLibreMap?,
        waypoints: List<SavedWaypoint>,
        markerColor: Int,
        subtitle: (SavedWaypoint) -> String,
    ) {
        val mapLibre = map ?: return
        val icon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.savedWaypoint(markerColor))
        markerLayerController.replaceSavedWaypointMarkers(
            map = mapLibre,
            waypoints = waypoints,
            icon = icon,
            subtitle = subtitle,
        )
    }
}
