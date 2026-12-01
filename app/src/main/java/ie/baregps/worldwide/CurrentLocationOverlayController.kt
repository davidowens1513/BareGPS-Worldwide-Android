package ie.baregps.worldwide

import android.content.Context
import android.location.Location
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class CurrentLocationOverlayController(
    private val context: Context,
    private val markerBitmapFactory: MarkerBitmapFactory,
    private val currentLocationMarkerController: CurrentLocationMarkerController,
) {
    fun refresh(map: MapLibreMap?, latestKnownLocation: Location?) {
        val location = latestKnownLocation ?: return
        update(map, location)
    }

    fun update(map: MapLibreMap?, location: Location) {
        val mapLibre = map ?: return
        val coordinate = LatLng(location.latitude, location.longitude)
        val direction = MapMarkerDisplay.currentLocationDirectionDegrees(
            locationBearingDegrees = location.bearing.toDouble().takeIf { location.hasBearing() },
            mapBearingDegrees = mapLibre.cameraPosition.bearing,
        )
        val icon = IconFactory.getInstance(context).fromBitmap(markerBitmapFactory.currentLocation(direction))
        currentLocationMarkerController.show(mapLibre, coordinate, icon)
    }
}
