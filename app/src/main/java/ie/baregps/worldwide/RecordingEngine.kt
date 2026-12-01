package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import kotlin.math.abs

data class RecordingSampleDecision(
    val acceptedLocation: Location?,
    val rejectionReason: String?,
    val startedNewSegment: Boolean = false,
) {
    val accepted: Boolean get() = acceptedLocation != null
}

class RecordingEngine(
    private val quality: TrackRecordingQuality,
    initialSegments: List<List<Location>> = emptyList(),
    private val recordingStartedAtMillis: Long = System.currentTimeMillis(),
    private val maximumVerticalAccuracyMeters: Float = RecordingLocationPolicy.MAXIMUM_VERTICAL_ACCURACY_METERS,
) {
    private val mutableSegments: MutableList<MutableList<Location>> =
        initialSegments
            .filter { it.isNotEmpty() }
            .map { segment -> segment.map(::Location).toMutableList() }
            .toMutableList()

    val segments: List<List<Location>>
        get() = mutableSegments.map { segment -> segment.map(::Location) }

    val acceptedLocations: List<Location>
        get() = segments.flatten()

    private val lastAcceptedLocation: Location?
        get() = mutableSegments.lastOrNull()?.lastOrNull()

    fun evaluate(location: Location, nowMillis: Long = System.currentTimeMillis()): RecordingSampleDecision {
        val sanitized = sanitizedRecordingLocation(location)
        val recordingElapsedMillis = (nowMillis - recordingStartedAtMillis).coerceAtLeast(0L)
        val last = lastAcceptedLocation
        val isFirstPoint = last == null
        val horizontalAccuracy = sanitized.accuracy.takeIf { sanitized.hasAccuracy() }

        if (!RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = horizontalAccuracy,
                isFirstPoint = isFirstPoint,
                recordingElapsedMillis = recordingElapsedMillis,
                provider = sanitized.provider,
            )
        ) {
            return RecordingSampleDecision(null, "horizontal_accuracy")
        }

        if (last == null) {
            appendAccepted(sanitized, startNewSegment = true)
            return RecordingSampleDecision(sanitized, null, startedNewSegment = true)
        }

        val timeSinceLastPoint = (sanitized.time - last.time).coerceAtLeast(0L)
        val distanceFromLastPoint = last.distanceTo(sanitized)
        val shouldBreakSegment = timeSinceLastPoint >= RecordingLocationPolicy.SEGMENT_BREAK_GAP_MILLIS

        if (!shouldBreakSegment && RecordingLocationPolicy.isImplausibleJump(
                distanceMeters = distanceFromLastPoint.toDouble(),
                timeSinceLastPointMillis = timeSinceLastPoint,
                minimumDistanceMeters = quality.minimumDistanceMeters,
                maximumPlausibleSpeedMetersPerSecond =
                    RecordingLocationPolicy.maximumPlausibleSpeedMetersPerSecond(recordingElapsedMillis),
            )
        ) {
            return RecordingSampleDecision(null, "implausible_jump")
        }

        if (shouldBreakSegment) {
            appendAccepted(sanitized, startNewSegment = true)
            return RecordingSampleDecision(sanitized, null, startedNewSegment = true)
        }

        val hasMeaningfulAltitudeChange =
            last.hasAltitude() &&
                sanitized.hasAltitude() &&
                abs(sanitized.altitude - last.altitude) >= RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS

        if (!RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = distanceFromLastPoint,
                timeSinceLastPointMillis = timeSinceLastPoint,
                hasMeaningfulAltitudeChange = hasMeaningfulAltitudeChange,
                lastHorizontalAccuracyMeters = last.accuracy.takeIf { last.hasAccuracy() },
                currentHorizontalAccuracyMeters = horizontalAccuracy,
                minimumDistanceMeters = quality.minimumDistanceMeters,
                maximumSamplingIntervalMillis = quality.maximumSamplingIntervalMillis,
                minimumTimedSampleDistanceMeters = quality.minimumTimedSampleDistanceMeters,
            )
        ) {
            return RecordingSampleDecision(null, "stationary_or_jitter")
        }

        appendAccepted(sanitized, startNewSegment = false)
        return RecordingSampleDecision(sanitized, null)
    }

    private fun appendAccepted(location: Location, startNewSegment: Boolean) {
        if (startNewSegment || mutableSegments.isEmpty()) {
            mutableSegments += mutableListOf(location)
        } else {
            mutableSegments.last() += location
        }
    }

    private fun sanitizedRecordingLocation(location: Location): Location =
        MeanSeaLevelAltitude.locationWithMslAltitude(location).apply {
            if (!LocationAccuracySupport.hasUsableAltitude(this, maximumVerticalAccuracyMeters)) {
                removeAltitude()
            }
            if (time <= 0L) time = System.currentTimeMillis()
            if (provider.isNullOrBlank()) provider = LocationManager.GPS_PROVIDER
        }
}
