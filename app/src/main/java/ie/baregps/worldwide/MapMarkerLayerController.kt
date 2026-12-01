package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class MapMarkerLayerController {
    private val peakMarkers = mutableListOf<Pair<Peak, Marker>>()
    private val peakIconKinds = mutableMapOf<Long, PeakMarkerIconKind>()
    private val selectedStartIds = mutableSetOf<Long>()
    private val startMarkers = mutableListOf<Pair<StartPlace, Marker>>()
    private val savedWaypointMarkers = mutableListOf<Pair<SavedWaypoint, Marker>>()
    private val importedGpxMarkers = mutableListOf<Marker>()
    private var goToTargetMarker: Marker? = null
    private var goToTargetMarkerKey: String? = null

    fun peakFor(marker: Marker): Peak? =
        peakMarkers.firstOrNull { it.second == marker }?.first

    fun startFor(marker: Marker): StartPlace? =
        startMarkers.firstOrNull { it.second == marker }?.first

    fun waypointFor(marker: Marker): SavedWaypoint? =
        savedWaypointMarkers.firstOrNull { it.second == marker }?.first

    fun hasImportedGpxMarkers(): Boolean = importedGpxMarkers.isNotEmpty()

    fun replaceGoToTargetMarker(map: MapLibreMap, target: GoToTarget?, icon: Icon) {
        if (target?.showsMapMarker != true) {
            clearGoToTargetMarker(map)
            return
        }
        val key = listOf(target.title, target.subtitle, target.coordinate.latitude, target.coordinate.longitude).joinToString("|")
        if (goToTargetMarker != null && goToTargetMarkerKey == key) return
        clearGoToTargetMarker(map)
        goToTargetMarker = map.addMarker(
            MarkerOptions()
                .position(target.coordinate)
                .title(target.title)
                .snippet(target.subtitle)
                .icon(icon)
        )
        goToTargetMarkerKey = key
    }

    fun clearGoToTargetMarker(map: MapLibreMap?) {
        val marker = goToTargetMarker ?: return
        map?.removeMarker(marker)
        goToTargetMarker = null
        goToTargetMarkerKey = null
    }

    fun clearImportedGpxMarkers(map: MapLibreMap) {
        importedGpxMarkers.forEach { map.removeMarker(it) }
        importedGpxMarkers.clear()
    }

    fun replacePeakMarkers(
        map: MapLibreMap,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        selectedPeakId: String?,
        icons: Map<PeakMarkerIconKind, Icon>,
    ) {
        peakMarkers.forEach { (_, marker) -> map.removeMarker(marker) }
        peakMarkers.clear()
        peakIconKinds.clear()
        peaks.forEach { peak ->
            val presentation = MapMarkerDisplay.peakPresentation(peak, loggedPeakIds, selectedPeakId)
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(peak.latitude, peak.longitude))
                    .title(presentation.title)
                    .snippet(presentation.snippet)
                    .icon(icons.getValue(presentation.iconKind))
            )
            peakMarkers += peak to marker
            peakIconKinds[marker.id] = presentation.iconKind
        }
    }

    fun replaceStartMarkers(
        map: MapLibreMap,
        starts: List<StartPlace>,
        selectedStartPlaceKey: String?,
        icons: Map<StartPlaceProvider, Icon>,
        selectedIcons: Map<StartPlaceProvider, Icon>,
        selectionKey: (StartPlace) -> String,
    ) {
        startMarkers.forEach { (_, marker) -> map.removeMarker(marker) }
        startMarkers.clear()
        selectedStartIds.clear()
        starts.forEach { start ->
            val presentation = MapMarkerDisplay.startPresentation(start, selectedStartPlaceKey, selectionKey)
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(start.latitude, start.longitude))
                    .title(presentation.title)
                    .snippet(presentation.snippet)
                    .icon(if (presentation.selected) selectedIcons[start.provider] else icons[start.provider])
            )
            startMarkers += start to marker
            if (presentation.selected) selectedStartIds += marker.id
        }
    }

    fun updatePeakIcons(icons: Map<PeakMarkerIconKind, Icon>) {
        peakMarkers.forEach { (_, marker) -> marker.icon = icons.getValue(peakIconKinds.getValue(marker.id)) }
    }

    fun updateStartIcons(icons: Map<StartPlaceProvider, Icon>, selectedIcons: Map<StartPlaceProvider, Icon>) {
        startMarkers.forEach { (start, marker) ->
            marker.icon = if (marker.id in selectedStartIds) selectedIcons.getValue(start.provider) else icons.getValue(start.provider)
        }
    }

    fun replaceSavedWaypointMarkers(
        map: MapLibreMap,
        personalWaypoints: List<SavedWaypoint>,
        importedWaypoints: List<SavedWaypoint>,
        personalIcon: Icon,
        importedIcon: Icon,
        subtitle: (SavedWaypoint) -> String,
    ) {
        savedWaypointMarkers.forEach { (_, marker) -> map.removeMarker(marker) }
        savedWaypointMarkers.clear()
        (personalWaypoints.map { it to personalIcon } + importedWaypoints.map { it to importedIcon }).forEach { (waypoint, icon) ->
            val marker = map.addMarker(
                MarkerOptions()
                    .position(waypoint.coordinate)
                    .title(waypoint.name)
                    .snippet(subtitle(waypoint))
                    .icon(icon)
            )
            savedWaypointMarkers += waypoint to marker
        }
    }

    fun replaceImportedGpxMarkers(
        map: MapLibreMap,
        waypoints: List<GpxWaypoint>,
        fileName: String,
        icon: Icon,
    ) {
        clearImportedGpxMarkers(map)
        waypoints.forEach { waypoint ->
            importedGpxMarkers += map.addMarker(
                MarkerOptions()
                    .position(waypoint.coordinate)
                    .title(waypoint.name)
                    .snippet(fileName)
                    .icon(icon)
            )
        }
    }
}
