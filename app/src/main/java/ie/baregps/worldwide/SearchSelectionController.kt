package ie.baregps.worldwide

import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap

class SearchSelectionController(
    private val searchChromeController: SearchChromeController,
    private val map: () -> MapLibreMap?,
    private val maximumUsableZoom: () -> Double,
) {
    fun select(suggestion: SearchSuggestion) {
        searchChromeController.toggle(expanded = false)
        map()?.animateCamera(CameraUpdateFactory.newLatLngZoom(suggestion.coordinate, 13.0.coerceAtMost(maximumUsableZoom())))
    }
}
