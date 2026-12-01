package ie.baregps.worldwide

import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class CurrentLocationMarkerController {
    private var marker: Marker? = null

    fun show(map: MapLibreMap, coordinate: LatLng, icon: Icon) {
        val existing = marker
        if (existing != null) {
            existing.position = coordinate
            existing.icon = icon
        } else {
            marker = map.addMarker(
                MarkerOptions()
                    .position(coordinate)
                    .title("Current Position")
                    .icon(icon)
            )
        }
    }
}
