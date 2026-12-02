package ie.baregps.worldwide

import android.location.Location
import org.maplibre.android.annotations.Icon
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class GoToLineController(
    private val polylineLayerController: MapPolylineLayerController,
    private val markerLayerController: MapMarkerLayerController,
    private val targetMarkerIcon: (Int) -> Icon,
) {
    fun update(map: MapLibreMap?, location: Location?, target: GoToTarget?, color: Int) {
        if (target == null) {
            clear(map)
            return
        }
        val start = location?.let { LatLng(it.latitude, it.longitude) }
        map?.let { mapLibre ->
            polylineLayerController.replaceGoToLine(
                map = mapLibre,
                start = start,
                end = target.coordinate,
                color = color,
                width = 4f,
            )
            markerLayerController.replaceGoToTargetMarker(
                map = mapLibre,
                target = target,
                icon = targetMarkerIcon(color),
            )
        }
    }

    fun clear(map: MapLibreMap?) {
        polylineLayerController.clearGoToLine(map)
        markerLayerController.clearGoToTargetMarker(map)
    }

    fun isTapOnLine(
        map: MapLibreMap?,
        coordinate: LatLng,
        location: Location?,
        target: GoToTarget?,
        thresholdPx: Float,
        endpointExclusionRadiusPx: Float,
    ): Boolean {
        val mapLibre = map ?: return false
        val currentLocation = location ?: return false
        val currentTarget = target ?: return false
        val projection = mapLibre.projection
        val tap = projection.toScreenLocation(coordinate)
        val start = projection.toScreenLocation(LatLng(currentLocation.latitude, currentLocation.longitude))
        val end = projection.toScreenLocation(currentTarget.coordinate)
        val endpointDistance = kotlin.math.hypot(tap.x - end.x, tap.y - end.y)
        if (endpointDistance <= endpointExclusionRadiusPx) return false
        return MapOverlayGeometry.distanceFromPointToSegment(tap, start, end) <= thresholdPx
    }
}
