package ie.baregps.worldwide

import android.view.View
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap

class SearchSelectionController(
    private val searchChromeController: SearchChromeController,
    private val map: () -> MapLibreMap?,
    private val mapView: () -> View,
    private val maximumUsableZoom: () -> Double,
    private val showPeakCallout: (Peak) -> Unit,
    private val showStartCallout: (StartPlace) -> Unit,
    private val dismissActiveCallout: () -> Unit,
) {
    fun select(suggestion: SearchSuggestion) {
        searchChromeController.toggle(expanded = false)
        val presentation = SearchSelectionDisplay.presentation(suggestion.kind, maximumUsableZoom())
        when (suggestion.kind) {
            SearchKind.Hill -> suggestion.peak?.let {
                animateTo(suggestion, presentation)
                if (presentation.opensCallout) mapView().postDelayed({ showPeakCallout(it) }, 260)
            }
            SearchKind.Start -> suggestion.start?.let {
                animateTo(suggestion, presentation)
                if (presentation.opensCallout) mapView().postDelayed({ showStartCallout(it) }, 260)
            }
            SearchKind.Place -> {
                if (presentation.clearsActiveCallout) dismissActiveCallout()
                animateTo(suggestion, presentation)
            }
        }
    }

    private fun animateTo(suggestion: SearchSuggestion, presentation: SearchSelectionPresentation) {
        map()?.animateCamera(CameraUpdateFactory.newLatLngZoom(suggestion.coordinate, presentation.zoom))
    }
}
