package ie.baregps.worldwide

import android.location.Location
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class MapOrientationController {
    fun apply(
        map: MapLibreMap?,
        mode: MapOrientationMode,
        isFollowingUser: Boolean,
        location: Location?,
        zoom: Double? = null,
    ) {
        val mapLibre = map ?: return
        if (!isFollowingUser || location == null) {
            if (mode == MapOrientationMode.NorthUp) animateBearing(mapLibre, 0.0)
            return
        }
        val builder = CameraPosition.Builder()
            .target(LatLng(location.latitude, location.longitude))
            .zoom(zoom ?: mapLibre.cameraPosition.zoom)
            .bearing(
                MapOrientationDisplay.cameraBearing(
                    mode = mode,
                    hasLocationBearing = location.hasBearing(),
                    locationBearingDegrees = location.bearing,
                )
            )
        mapLibre.animateCamera(CameraUpdateFactory.newCameraPosition(builder.build()))
    }

    private fun animateBearing(map: MapLibreMap, bearing: Double) {
        map.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder(map.cameraPosition)
                    .bearing(bearing)
                    .build()
            )
        )
    }
}
