package ie.baregps.worldwide.core

import kotlin.math.max
import kotlin.math.min

data class TrackPoint(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double? = null,
    val timeMillis: Long = 0L,
)

data class RecordingMetrics(
    val distanceMeters: Double,
    val ascentMeters: Double,
    val descentMeters: Double,
    val currentElevationMeters: Double?,
)

object RecordingMetricsCalculator {
    const val DEFAULT_SMOOTHING_WINDOW = 5
    const val DEFAULT_ASCENT_THRESHOLD_METERS = 3.0

    fun summary(
        points: List<TrackPoint>,
        currentElevationMeters: Double? = null,
        smoothingWindow: Int = DEFAULT_SMOOTHING_WINDOW,
        ascentThresholdMeters: Double = DEFAULT_ASCENT_THRESHOLD_METERS,
    ): RecordingMetrics? {
        if (points.isEmpty()) return null
        val distance = points.zipWithNext().sumOf { (start, end) ->
            distanceMeters(GeoPoint(start.latitude, start.longitude), GeoPoint(end.latitude, end.longitude))
        }
        val altitudes = points.map { it.altitudeMeters }
        val smoothed = smoothedAltitudes(altitudes, smoothingWindow)
        val totals = accumulatedElevationTotals(smoothed, ascentThresholdMeters)
        val anchors = altitudeAnchorBounds(smoothed)
        val endpointFloor = altitudeEndpointFloor(altitudes)
        return RecordingMetrics(
            distanceMeters = distance,
            ascentMeters = max(max(totals.first, anchors.first), endpointFloor.first),
            descentMeters = max(max(totals.second, anchors.second), endpointFloor.second),
            currentElevationMeters = currentElevationMeters ?: altitudes.lastOrNull { it != null },
        )
    }

    fun smoothedAltitudes(altitudes: List<Double?>, smoothingWindow: Int): List<Double?> {
        val radius = max(0, smoothingWindow / 2)
        return altitudes.mapIndexed { index, altitude ->
            if (altitude == null) {
                null
            } else {
                val lowerBound = max(0, index - radius)
                val upperBound = min(altitudes.lastIndex, index + radius)
                val windowValues = altitudes.subList(lowerBound, upperBound + 1).filterNotNull().sorted()
                when {
                    windowValues.isEmpty() -> null
                    windowValues.size % 2 == 0 -> {
                        val middle = windowValues.size / 2
                        (windowValues[middle - 1] + windowValues[middle]) / 2.0
                    }
                    else -> windowValues[windowValues.size / 2]
                }
            }
        }
    }

    fun accumulatedElevationTotals(altitudes: List<Double?>, noiseThreshold: Double): Pair<Double, Double> {
        var ascentMeters = 0.0
        var descentMeters = 0.0
        var previousAltitude: Double? = null
        var pendingRise = 0.0
        var pendingFall = 0.0
        altitudes.forEach { altitude ->
            if (altitude == null) return@forEach
            val previous = previousAltitude
            if (previous == null) {
                previousAltitude = altitude
                return@forEach
            }
            val delta = altitude - previous
            previousAltitude = altitude
            if (delta > 0) {
                pendingRise += delta
                if (pendingFall > 0) {
                    if (pendingFall >= noiseThreshold) descentMeters += pendingFall
                    pendingFall = 0.0
                }
                if (pendingRise >= noiseThreshold) {
                    ascentMeters += pendingRise
                    pendingRise = 0.0
                }
            } else if (delta < 0) {
                pendingFall += -delta
                if (pendingRise > 0) {
                    if (pendingRise >= noiseThreshold) ascentMeters += pendingRise
                    pendingRise = 0.0
                }
                if (pendingFall >= noiseThreshold) {
                    descentMeters += pendingFall
                    pendingFall = 0.0
                }
            }
        }
        if (pendingRise >= noiseThreshold) ascentMeters += pendingRise
        if (pendingFall >= noiseThreshold) descentMeters += pendingFall
        return ascentMeters to descentMeters
    }

    fun altitudeAnchorBounds(altitudes: List<Double?>): Pair<Double, Double> {
        var runningLow: Double? = null
        var runningHigh: Double? = null
        var minimumAscentMeters = 0.0
        var minimumDescentMeters = 0.0
        altitudes.forEach { altitude ->
            if (altitude == null) return@forEach
            val low = runningLow
            if (low == null) {
                runningLow = altitude
            } else {
                minimumAscentMeters = max(minimumAscentMeters, altitude - low)
                runningLow = min(low, altitude)
            }
            val high = runningHigh
            if (high == null) {
                runningHigh = altitude
            } else {
                minimumDescentMeters = max(minimumDescentMeters, high - altitude)
                runningHigh = max(high, altitude)
            }
        }
        return max(0.0, minimumAscentMeters) to max(0.0, minimumDescentMeters)
    }

    fun altitudeEndpointFloor(altitudes: List<Double?>): Pair<Double, Double> {
        val first = altitudes.firstOrNull { it != null } ?: return 0.0 to 0.0
        val last = altitudes.lastOrNull { it != null } ?: return 0.0 to 0.0
        val delta = last - first
        return max(0.0, delta) to max(0.0, -delta)
    }
}
