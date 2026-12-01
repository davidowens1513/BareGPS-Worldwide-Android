package ie.baregps.worldwide

import android.location.Location
import ie.baregps.worldwide.core.RecordingMetricsCalculator
import ie.baregps.worldwide.core.TrackPoint

object RecordingSummaryMapper {
    fun sanitizedLocation(location: Location, maximumVerticalAccuracyMeters: Float): Location =
        MeanSeaLevelAltitude.locationWithMslAltitude(location).apply {
            if (!LocationAccuracySupport.hasUsableAltitude(this, maximumVerticalAccuracyMeters)) {
                removeAltitude()
            }
        }

    fun summary(
        points: List<Location>,
        currentElevationMeters: Double?,
        smoothingWindow: Int,
        ascentThresholdMeters: Double,
    ): RecordingSummary? {
        val summary = RecordingMetricsCalculator.summary(
            points.map { location ->
                TrackPoint(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    altitudeMeters = location.takeIf { it.hasAltitude() }?.let { MeanSeaLevelAltitude.altitudeMeters(it) },
                    timeMillis = location.time,
                )
            },
            currentElevationMeters = currentElevationMeters,
            smoothingWindow = smoothingWindow,
            ascentThresholdMeters = ascentThresholdMeters,
        ) ?: return null
        return RecordingSummary(
            distanceMeters = summary.distanceMeters,
            ascentMeters = summary.ascentMeters,
            descentMeters = summary.descentMeters,
            currentElevationMeters = summary.currentElevationMeters,
        )
    }

    fun summaryForSegments(
        segments: List<List<Location>>,
        currentElevationMeters: Double?,
        smoothingWindow: Int,
        ascentThresholdMeters: Double,
    ): RecordingSummary? {
        val segmentSummaries = segments
            .filter { it.isNotEmpty() }
            .mapNotNull { segment ->
                summary(
                    points = segment,
                    currentElevationMeters = null,
                    smoothingWindow = smoothingWindow,
                    ascentThresholdMeters = ascentThresholdMeters,
                )
            }
        if (segmentSummaries.isEmpty()) return summary(
            points = segments.flatten(),
            currentElevationMeters = currentElevationMeters,
            smoothingWindow = smoothingWindow,
            ascentThresholdMeters = ascentThresholdMeters,
        )
        val fallbackElevation = segments.flatten().lastOrNull { it.hasAltitude() }?.let { MeanSeaLevelAltitude.altitudeMeters(it) }
        return RecordingSummary(
            distanceMeters = segmentSummaries.sumOf { it.distanceMeters },
            ascentMeters = segmentSummaries.sumOf { it.ascentMeters },
            descentMeters = segmentSummaries.sumOf { it.descentMeters },
            currentElevationMeters = currentElevationMeters ?: fallbackElevation,
        )
    }
}
