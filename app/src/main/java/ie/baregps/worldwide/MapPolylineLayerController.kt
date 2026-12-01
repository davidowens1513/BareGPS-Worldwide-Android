package ie.baregps.worldwide

import org.maplibre.android.annotations.Polyline
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class MapPolylineLayerController {
    private val importedGpxPolylines = mutableListOf<Polyline>()
    private val cachedAreaHatches = mutableListOf<Pair<CachedOfflineArea, Polyline>>()
    private val cachedAreaBorders = mutableListOf<Pair<CachedOfflineArea, Polyline>>()
    private val selectedProviderTrailPolylines = mutableListOf<Polyline>()
    private var goToPolyline: Polyline? = null
    private var breadcrumbTrailPolyline: Polyline? = null
    private val recordingTrailPolylines = mutableListOf<Polyline>()

    fun hasImportedGpxPolylines(): Boolean = importedGpxPolylines.isNotEmpty()

    fun clearImportedGpxPolylines(map: MapLibreMap) {
        importedGpxPolylines.forEach { map.removePolyline(it) }
        importedGpxPolylines.clear()
    }

    fun replaceImportedGpxPolylines(
        map: MapLibreMap,
        trackSegments: List<List<LatLng>>,
        color: Int,
        width: Float,
    ) {
        clearImportedGpxPolylines(map)
        trackSegments.filter { it.size > 1 }.forEach { segment ->
            importedGpxPolylines += map.addPolyline(
                PolylineOptions()
                    .addAll(segment)
                    .color(color)
                    .width(width)
            )
        }
    }

    fun replaceCachedAreaOverlays(
        map: MapLibreMap,
        areas: List<CachedOfflineArea>,
        hatchColor: Int,
        borderColor: Int,
        hatchWidth: Float,
        borderWidth: Float,
    ) {
        clearCachedAreaOverlays(map)
        areas
            .filter { it.status == CachedAreaStatus.Ready }
            .forEach { area ->
                val b = area.bounds
                val borderPoints = listOf(
                    LatLng(b.latitudeSouth, b.longitudeWest),
                    LatLng(b.latitudeNorth, b.longitudeWest),
                    LatLng(b.latitudeNorth, b.longitudeEast),
                    LatLng(b.latitudeSouth, b.longitudeEast),
                    LatLng(b.latitudeSouth, b.longitudeWest),
                )
                MapOverlayGeometry.cachedAreaHatchSegments(b).forEach { segment ->
                    cachedAreaHatches += area to map.addPolyline(
                        PolylineOptions()
                            .addAll(segment)
                            .color(hatchColor)
                            .width(hatchWidth)
                    )
                }
                cachedAreaBorders += area to map.addPolyline(
                    PolylineOptions()
                        .addAll(borderPoints)
                        .color(borderColor)
                        .width(borderWidth)
                )
            }
    }

    fun replaceBreadcrumbTrail(map: MapLibreMap, points: List<LatLng>, color: Int, width: Float) {
        breadcrumbTrailPolyline?.let { map.removePolyline(it) }
        breadcrumbTrailPolyline = null
        if (points.size < 2) return
        breadcrumbTrailPolyline = map.addPolyline(
            PolylineOptions()
                .addAll(points)
                .color(color)
                .width(width)
        )
    }

    fun replaceRecordingTrailSegments(map: MapLibreMap, segments: List<List<LatLng>>, color: Int, width: Float) {
        recordingTrailPolylines.forEach { map.removePolyline(it) }
        recordingTrailPolylines.clear()
        segments.filter { it.size > 1 }.forEach { points ->
            recordingTrailPolylines += map.addPolyline(
                PolylineOptions()
                    .addAll(points)
                    .color(color)
                    .width(width)
            )
        }
    }

    fun replaceGoToLine(map: MapLibreMap, start: LatLng?, end: LatLng, color: Int, width: Float) {
        if (start == null) {
            clearGoToLine(map)
            return
        }
        val line = goToPolyline
        if (line == null) {
            goToPolyline = map.addPolyline(
                PolylineOptions()
                    .add(start, end)
                    .color(color)
                    .width(width)
            )
        } else {
            line.points = listOf(start, end)
            line.color = color
            line.width = width
        }
    }

    fun clearGoToLine(map: MapLibreMap?) {
        val line = goToPolyline ?: return
        map?.removePolyline(line)
        goToPolyline = null
    }

    fun replaceProviderTrail(map: MapLibreMap, coordinateSegments: List<List<LatLng>>, color: Int, width: Float) {
        clearProviderTrail(map)
        coordinateSegments.filter { it.size > 1 }.forEach { segment ->
            selectedProviderTrailPolylines += map.addPolyline(
                PolylineOptions()
                    .addAll(segment)
                    .color(color)
                    .width(width)
            )
        }
    }

    fun clearProviderTrail(map: MapLibreMap?) {
        val mapLibre = map ?: return
        selectedProviderTrailPolylines.forEach { mapLibre.removePolyline(it) }
        selectedProviderTrailPolylines.clear()
    }

    private fun clearCachedAreaOverlays(map: MapLibreMap) {
        cachedAreaHatches.forEach { (_, polyline) -> map.removePolyline(polyline) }
        cachedAreaBorders.forEach { (_, polyline) -> map.removePolyline(polyline) }
        cachedAreaHatches.clear()
        cachedAreaBorders.clear()
    }
}
