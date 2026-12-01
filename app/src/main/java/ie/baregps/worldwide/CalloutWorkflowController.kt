package ie.baregps.worldwide

import android.widget.FrameLayout
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class CalloutWorkflowController(
    private val rootContainer: () -> FrameLayout,
    private val map: () -> MapLibreMap?,
    private val maximumUsableZoom: () -> Double,
    private val calloutSelectionController: CalloutSelectionController,
    private val calloutCameraController: CalloutCameraController,
    private val calloutHostController: CalloutHostController,
    private val calloutCardBuilder: CalloutCardBuilder,
    private val selectedProviderTrailController: SelectedProviderTrailController,
    private val startPlaceRouteQueryController: StartPlaceRouteQueryController,
    private val loggedPeakState: LoggedPeakState,
    private val appPreferences: AppPreferences,
    private val selectedTrailPill: () -> MapOverlayPillViews?,
    private val refreshPeakMarkers: () -> Unit,
    private val refreshStartMarkers: () -> Unit,
    private val expandedClassification: (Peak) -> String?,
    private val providerColor: (StartPlaceProvider) -> Int,
    private val startGoToPeak: (Peak) -> Unit,
    private val openMountainViewsSummit: (Peak) -> Unit,
    private val openMountainViewsStart: (StartPlace) -> Unit,
    private val openGoogleMapsDirections: (StartPlace) -> Unit,
    private val showRouteUnavailable: (String) -> Unit,
) {
    fun showPeak(peak: Peak) {
        dismiss()
        calloutSelectionController.selectPeak(peak, ::refreshMarkers)
        calloutCameraController.focusCoordinate(map(), LatLng(peak.latitude, peak.longitude))
        val card = calloutCardBuilder.buildPeak(
            peak = peak,
            isLogged = loggedPeakState.isLogged(peak.mvIndex),
            expandedClassification = expandedClassification(peak),
            nearbyStarts = startPlaceRouteQueryController.nearestStartPlaces(peak),
            providerColor = providerColor,
            onGoTo = { startGoToPeak(peak) },
            onToggleLogged = {
                toggleLoggedPeakWithoutReopening(peak)
                dismiss()
                showPeak(peak)
            },
            onOpenMountainViews = { openMountainViewsSummit(peak) },
            onOpenStart = { start ->
                map()?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(start.latitude, start.longitude), maximumUsableZoom()))
                dismiss()
                showStart(start)
            },
        )
        calloutHostController.show(rootContainer(), card, calloutCameraController.anchoredTopDp())
    }

    fun showStart(start: StartPlace) {
        dismiss()
        calloutSelectionController.selectStart(start, { it.selectionKey }, ::refreshMarkers)
        calloutCameraController.focusCoordinate(map(), LatLng(start.latitude, start.longitude))
        val card = calloutCardBuilder.buildStart(
            start = start,
            providerColor = providerColor,
            providerTrails = startPlaceRouteQueryController.providerTrailsForStart(start),
            nearbyPeaks = startPlaceRouteQueryController.nearestPeaks(start),
            onShowProviderTrail = ::showProviderTrail,
            onOpenMountainViewsStart = { openMountainViewsStart(start) },
            onOpenPeak = { peak ->
                map()?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(peak.latitude, peak.longitude), maximumUsableZoom()))
                dismiss()
                showPeak(peak)
            },
            onDirections = { openGoogleMapsDirections(start) },
        )
        calloutHostController.show(rootContainer(), card, calloutCameraController.anchoredTopDp())
    }

    fun dismiss() {
        calloutHostController.dismiss(rootContainer())
        calloutSelectionController.clear(::refreshMarkers)
    }

    fun toggleLoggedPeakWithoutReopening(peak: Peak) {
        loggedPeakState.toggle(peak.mvIndex, appPreferences)
        refreshPeakMarkers()
    }

    fun refreshMarkers() {
        refreshPeakMarkers()
        refreshStartMarkers()
    }

    fun showProviderTrail(trail: TrailOverview) {
        dismiss()
        selectedProviderTrailController.show(
            trail = trail,
            map = map(),
            pill = selectedTrailPill(),
            onUnavailable = showRouteUnavailable,
        )
    }

    fun clearSelectedTrail() {
        selectedProviderTrailController.clear(map(), selectedTrailPill())
    }

    fun redrawSelectedTrail() {
        selectedProviderTrailController.redraw(map(), selectedTrailPill())
    }

    private val StartPlace.selectionKey: String
        get() = listOf(provider.title, startNumber, gridReference, latitude, longitude)
            .joinToString("|")
}
