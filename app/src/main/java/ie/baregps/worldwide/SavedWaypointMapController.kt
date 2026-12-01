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
        personalWaypoints: List<SavedWaypoint>,
        importedWaypoints: List<SavedWaypoint>,
        personalMarkerColor: Int,
        importedMarkerColor: Int,
        subtitle: (SavedWaypoint) -> String,
    ) {
        val mapLibre = map ?: return
        val personalIcon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.savedWaypoint(personalMarkerColor))
        val importedIcon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.savedWaypoint(importedMarkerColor))
        markerLayerController.replaceSavedWaypointMarkers(
            map = mapLibre,
            personalWaypoints = personalWaypoints,
            importedWaypoints = importedWaypoints,
            personalIcon = personalIcon,
            importedIcon = importedIcon,
            subtitle = subtitle,
        )
    }
}
