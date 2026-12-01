package ie.baregps.worldwide

import android.content.Context
import android.view.View
import ie.baregps.worldwide.data.BareGpsRepository
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class SelectedProviderTrailController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val polylineLayerController: MapPolylineLayerController,
    private val providerColor: (StartPlaceProvider) -> Int,
) {
    private var selectedTrail: TrailOverview? = null

    fun show(
        trail: TrailOverview,
        map: MapLibreMap?,
        pill: MapOverlayPillViews?,
        onUnavailable: (String) -> Unit,
    ) {
        clear(map, pill)
        val detailedTrail = BareGpsRepository.loadTrailDetail(context, trail)
        if (detailedTrail.coordinateSegments.isEmpty()) {
            onUnavailable(detailedTrail.name)
            return
        }
        selectedTrail = detailedTrail
        draw(map, detailedTrail, fitToTrail = true)
        updatePill(pill)
    }

    fun redraw(map: MapLibreMap?, pill: MapOverlayPillViews?) {
        selectedTrail?.let { draw(map, it, fitToTrail = false) }
        updatePill(pill)
    }

    fun clear(map: MapLibreMap?, pill: MapOverlayPillViews?) {
        selectedTrail = null
        polylineLayerController.clearProviderTrail(map)
        updatePill(pill)
    }

    private fun draw(map: MapLibreMap?, trail: TrailOverview, fitToTrail: Boolean) {
        val mapLibre = map ?: return
        val color = providerColor(trail.provider)
        polylineLayerController.replaceProviderTrail(
            map = mapLibre,
            coordinateSegments = trail.coordinateSegments.map { segment ->
                segment.map { LatLng(it.latitude, it.longitude) }
            },
            color = color,
            width = 5f,
        )
        if (fitToTrail) fitMapToTrail(mapLibre, trail)
    }

    private fun fitMapToTrail(map: MapLibreMap, trail: TrailOverview) {
        val coordinates = trail.coordinateSegments.flatten().map { LatLng(it.latitude, it.longitude) }
        val bounds = MapOverlayGeometry.boundsForCoordinates(coordinates) ?: return
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, dp(48), dp(84), dp(48), dp(132)))
    }

    private fun updatePill(pill: MapOverlayPillViews?) {
        val views = pill ?: return
        val trail = selectedTrail
        if (trail == null) {
            views.root.visibility = View.GONE
        } else {
            views.label.text = trail.name
            views.label.setTextColor(providerColor(trail.provider))
            views.root.visibility = View.VISIBLE
            views.root.requestLayout()
        }
    }
}
