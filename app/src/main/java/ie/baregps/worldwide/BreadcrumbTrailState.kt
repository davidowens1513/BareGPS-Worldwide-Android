package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters
import org.maplibre.android.geometry.LatLng

class BreadcrumbTrailState(
    private val durationMillis: Long = RecordingLocationPolicy.BREADCRUMB_TRAIL_DURATION_MILLIS,
    private val maximumLengthMeters: Double = RecordingLocationPolicy.BREADCRUMB_TRAIL_MAXIMUM_LENGTH_METERS,
    private val minimumDistanceMeters: Double = RecordingLocationPolicy.BREADCRUMB_MINIMUM_DISTANCE_METERS,
    private val staleSampleIntervalMillis: Long = RecordingLocationPolicy.BREADCRUMB_STALE_SAMPLE_INTERVAL_MILLIS,
    private val staleSampleDistanceMeters: Double = RecordingLocationPolicy.BREADCRUMB_STALE_SAMPLE_DISTANCE_METERS,
) {
    private val points = mutableListOf<BreadcrumbPoint>()

    val coordinates: List<LatLng>
        get() = points.map { it.coordinate }

    val size: Int
        get() = points.size

    fun append(coordinate: LatLng, timestampMillis: Long): Boolean {
        val previous = points.lastOrNull()
        if (previous != null && timestampMillis <= previous.timestampMillis) return false

        points.removeAll { timestampMillis - it.timestampMillis > durationMillis }
        val last = points.lastOrNull()
        if (last != null) {
            val distanceFromLast = distanceBetween(last.coordinate, coordinate)
            val timeSinceLast = timestampMillis - last.timestampMillis
            if (timeSinceLast > staleSampleIntervalMillis && distanceFromLast > staleSampleDistanceMeters) {
                points.clear()
            } else if (distanceFromLast < minimumDistanceMeters) {
                return false
            }
        }
        points += BreadcrumbPoint(coordinate, timestampMillis)
        pruneToMaximumLength()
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

    private fun pruneToMaximumLength() {
        var trailLength = points.zipWithNext { first, second ->
            distanceBetween(first.coordinate, second.coordinate)
        }.sum()
        while (points.size > 1 && trailLength > maximumLengthMeters) {
            trailLength -= distanceBetween(points[0].coordinate, points[1].coordinate)
            points.removeAt(0)
        }
    }
}
