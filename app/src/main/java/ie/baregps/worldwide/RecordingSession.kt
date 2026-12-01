package ie.baregps.worldwide

import android.location.Location
import ie.baregps.worldwide.core.RecordingState

class RecordingSession(
    private val maximumVerticalAccuracyMeters: Float = RecordingLocationPolicy.MAXIMUM_VERTICAL_ACCURACY_METERS,
    private val minimumAscentIncrementMeters: Double = RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS,
    private val elevationSmoothingWindow: Int = RecordingLocationPolicy.ELEVATION_SMOOTHING_WINDOW,
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
) {
    private val mutableSegments: MutableList<List<Location>> = mutableListOf()
    val segments: List<List<Location>>
        get() = mutableSegments.map { segment -> segment.map(::Location) }
    val locations: List<Location>
        get() = segments.flatten()
    var isRecording: Boolean = false
        private set
    var state: RecordingState = RecordingState.Idle
        private set
    private var recordingStartedAtMillis = 0L
    private var accumulatedDurationMillis = 0L
    var lastRecordedLocation: Location? = null
        private set
    var distanceMeters = 0.0
        private set
    var ascentMeters = 0.0
        private set
    var descentMeters = 0.0
        private set
    var currentElevationMeters: Double? = null
        private set

    val hasTrackPoints: Boolean
        get() = locations.isNotEmpty()

    fun prepareForStart() {
        state = RecordingState.Preparing
        if (locations.isEmpty()) {
            resetSummary()
            lastRecordedLocation = null
        } else {
            lastRecordedLocation = locations.lastOrNull()
            refreshSummary()
        }
        isRecording = true
        state = RecordingState.Recording
        recordingStartedAtMillis = nowMillis()
    }

    fun restoreActive() {
        isRecording = true
        state = RecordingState.Recording
        recordingStartedAtMillis = nowMillis()
        accumulatedDurationMillis = 0L
    }

    fun clearInactive() {
        isRecording = false
        state = if (locations.isEmpty()) RecordingState.Idle else RecordingState.StoppedUnsaved
        recordingStartedAtMillis = 0L
    }

    fun stop() {
        if (!isRecording) return
        if (locations.isNotEmpty()) {
            accumulatedDurationMillis += (nowMillis() - recordingStartedAtMillis).coerceAtLeast(0L)
        }
        recordingStartedAtMillis = 0L
        isRecording = false
        state = if (locations.isEmpty()) RecordingState.Idle else RecordingState.StoppedUnsaved
    }

    fun discard() {
        mutableSegments.clear()
        lastRecordedLocation = null
        recordingStartedAtMillis = 0L
        accumulatedDurationMillis = 0L
        isRecording = false
        state = RecordingState.Idle
        resetSummary()
    }

    fun syncFromService(serviceSegments: List<List<Location>>): Boolean {
        if (serviceSegments.isEmpty()) return false
        mutableSegments.clear()
        mutableSegments += serviceSegments
            .filter { it.isNotEmpty() }
            .map { segment -> segment.map(::Location) }
        lastRecordedLocation = locations.lastOrNull()
        refreshSummary()
        if (!isRecording) state = RecordingState.StoppedUnsaved
        return true
    }

    fun beginSaving() {
        state = RecordingState.Saving
    }

    fun markSaved() {
        state = RecordingState.Saved
    }

    fun markError() {
        state = RecordingState.Error
    }

    fun durationMillis(): Long =
        RecordingDisplay.durationMillis(
            pointTimesMillis = locations.map { it.time },
            isRecording = isRecording,
            accumulatedDurationMillis = accumulatedDurationMillis,
            recordingStartedAtMillis = recordingStartedAtMillis,
            nowMillis = nowMillis(),
        )

    fun refreshSummary(liveLocation: Location? = null) {
        val summary = RecordingSummaryMapper.summaryForSegments(
            segments = segments,
            currentElevationMeters = liveLocation
                ?.takeIf { LocationAccuracySupport.hasUsableAltitude(it, maximumVerticalAccuracyMeters) }
                ?.let { MeanSeaLevelAltitude.altitudeMeters(it) },
            smoothingWindow = elevationSmoothingWindow,
            ascentThresholdMeters = minimumAscentIncrementMeters,
        )
        distanceMeters = summary?.distanceMeters ?: 0.0
        ascentMeters = summary?.ascentMeters ?: 0.0
        descentMeters = summary?.descentMeters ?: 0.0
        currentElevationMeters = summary?.currentElevationMeters
    }

    private fun resetSummary() {
        distanceMeters = 0.0
        ascentMeters = 0.0
        descentMeters = 0.0
        currentElevationMeters = null
    }
}
