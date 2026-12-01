package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters
import org.maplibre.android.geometry.LatLng

class BreadcrumbTrailState(
    private val durationMillis: Long = RecordingLocationPolicy.BREADCRUMB_TRAIL_DURATION_MILLIS,
    private val minimumDistanceMeters: Double = 3.0,
) {
    private val points = mutableListOf<BreadcrumbPoint>()

    val coordinates: List<LatLng>
        get() = points.map { it.coordinate }

    val size: Int
        get() = points.size

    fun append(coordinate: LatLng, timestampMillis: Long): Boolean {
        points.removeAll { timestampMillis - it.timestampMillis > durationMillis }
        val last = points.lastOrNull()
        if (last != null && distanceBetween(last.coordinate, coordinate) < minimumDistanceMeters) return false
        points += BreadcrumbPoint(coordinate, timestampMillis)
        return true
    }

    fun clear() {
        points.clear()
    }

    private fun distanceBetween(first: LatLng, second: LatLng): Double =
        distanceMeters(
            GeoPoint(first.latitude, first.longitude),
            GeoPoint(second.latitude, second.longitude),
        )
}
