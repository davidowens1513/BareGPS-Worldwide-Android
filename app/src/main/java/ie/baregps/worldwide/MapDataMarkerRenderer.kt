package ie.baregps.worldwide

import android.content.Context
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.maps.MapLibreMap

class MapDataMarkerRenderer(
    private val context: Context,
    private val markerLayerController: MapMarkerLayerController,
    private val markerBitmapFactory: MarkerBitmapFactory,
) {
    private var peakBand: MarkerZoomPresentation? = null
    private var startBand: MarkerZoomPresentation? = null
    private var peakIcons: ((Double) -> Map<PeakMarkerIconKind, Icon>)? = null
    private var startIcons: ((Double, Boolean) -> Map<StartPlaceProvider, Icon>)? = null

    fun refreshZoomPresentation(map: MapLibreMap) {
        val zoom = map.cameraPosition.zoom
        val band = MarkerZoomPresentation.at(zoom)
        if (peakBand != band) peakIcons?.let {
            markerLayerController.updatePeakIcons(it(zoom))
            peakBand = band
        }
        if (startBand != band) startIcons?.let {
            markerLayerController.updateStartIcons(it(zoom, false), it(zoom, true))
            startBand = band
        }
    }

    fun replacePeakMarkers(
        map: MapLibreMap,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        selectedPeakId: String?,
        showsHillMarkers: Boolean,
        markerColor: (String) -> Int,
    ) {
        val iconFactory = IconFactory.getInstance(context)
        peakIcons = { zoom -> mapOf(
                PeakMarkerIconKind.Default to iconFactory.fromBitmap(markerBitmapFactory.peak(markerColor("hills"), zoom = zoom)),
                PeakMarkerIconKind.Logged to iconFactory.fromBitmap(markerBitmapFactory.peak(markerColor("logged"), zoom = zoom)),
                PeakMarkerIconKind.SelectedDefault to iconFactory.fromBitmap(markerBitmapFactory.peak(markerColor("hills"), selected = true, zoom = zoom)),
                PeakMarkerIconKind.SelectedLogged to iconFactory.fromBitmap(markerBitmapFactory.peak(markerColor("logged"), selected = true, zoom = zoom)),
            ) }
        peakBand = MarkerZoomPresentation.at(map.cameraPosition.zoom)
        markerLayerController.replacePeakMarkers(
            map = map,
            peaks = if (showsHillMarkers) peaks else emptyList(),
            loggedPeakIds = loggedPeakIds,
            selectedPeakId = selectedPeakId,
            icons = peakIcons!!(map.cameraPosition.zoom),
        )
    }

    fun replaceStartMarkers(
        map: MapLibreMap,
        starts: List<StartPlace>,
        selectedStartPlaceKey: String?,
        providerColor: (StartPlaceProvider) -> Int,
        selectionKey: (StartPlace) -> String,
    ) {
        val iconFactory = IconFactory.getInstance(context)
        startIcons = { zoom, selected -> StartPlaceProvider.entries.associateWith { provider ->
            iconFactory.fromBitmap(markerBitmapFactory.start(providerColor(provider), selected = selected, zoom = zoom))
        } }
        startBand = MarkerZoomPresentation.at(map.cameraPosition.zoom)
        val icons = startIcons!!(map.cameraPosition.zoom, false)
        val selectedIcons = startIcons!!(map.cameraPosition.zoom, true)
        markerLayerController.replaceStartMarkers(
            map = map,
            starts = starts,
            selectedStartPlaceKey = selectedStartPlaceKey,
            icons = icons,
            selectedIcons = selectedIcons,
            selectionKey = selectionKey,
        )
    }
}
