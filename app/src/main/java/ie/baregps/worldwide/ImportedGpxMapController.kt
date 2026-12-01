package ie.baregps.worldwide

import android.content.Context
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap

class ImportedGpxMapController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val markerLayerController: MapMarkerLayerController,
    private val polylineLayerController: MapPolylineLayerController,
    private val markerBitmapFactory: MarkerBitmapFactory,
) {
    var currentName: String? = null
        private set

    var currentImport: GpxImport? = null
        private set

    fun hasImportedGpx(): Boolean =
        markerLayerController.hasImportedGpxMarkers() || polylineLayerController.hasImportedGpxPolylines()

    fun clear(map: MapLibreMap?) {
        val mapLibre = map ?: return
        markerLayerController.clearImportedGpxMarkers(mapLibre)
        polylineLayerController.clearImportedGpxPolylines(mapLibre)
        currentName = null
        currentImport = null
    }

    fun show(
        map: MapLibreMap?,
        imported: GpxImport,
        fileName: String,
        waypointMarkerColor: Int,
        importedTrackColor: Int,
    ): Boolean {
        val mapLibre = map ?: return false
        clear(mapLibre)
        val waypointIcon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.savedWaypoint(waypointMarkerColor))
        markerLayerController.replaceImportedGpxMarkers(mapLibre, imported.waypoints, fileName, waypointIcon)
        polylineLayerController.replaceImportedGpxPolylines(
            map = mapLibre,
            trackSegments = imported.trackSegments,
            color = importedTrackColor,
            width = 4f,
        )
        currentName = fileName
        currentImport = imported
        fitMapToGpx(mapLibre, imported)
        return true
    }

    fun redraw(map: MapLibreMap?, waypointMarkerColor: Int, importedTrackColor: Int) {
        val imported = currentImport ?: return
        val fileName = currentName ?: GpxFileSupport.IMPORTED_GPX_FALLBACK_NAME
        val mapLibre = map ?: return
        val waypointIcon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.savedWaypoint(waypointMarkerColor))
        markerLayerController.replaceImportedGpxMarkers(mapLibre, imported.waypoints, fileName, waypointIcon)
        polylineLayerController.replaceImportedGpxPolylines(
            map = mapLibre,
            trackSegments = imported.trackSegments,
            color = importedTrackColor,
            width = 4f,
        )
    }

    private fun fitMapToGpx(map: MapLibreMap, imported: GpxImport) {
        val coordinates = imported.waypoints.map { it.coordinate } + imported.trackSegments.flatten()
        val bounds = MapOverlayGeometry.boundsForCoordinates(coordinates) ?: return
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, dp(80), dp(80), dp(120), dp(80)))
    }
}
