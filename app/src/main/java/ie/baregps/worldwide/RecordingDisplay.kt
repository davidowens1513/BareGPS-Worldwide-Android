package ie.baregps.worldwide

import ie.baregps.worldwide.core.RecordingState

data class RecordingControlState(
    val key: String,
    val displayTitle: String,
    val enabled: Boolean,
)

data class RecordingMetricRow(
    val title: String,
    val value: String,
)

data class RecordingStripValues(
    val time: String,
    val distance: String,
    val ascent: String,
    val elevation: String,
)

data class RecordingGpsReadiness(
    val ready: Boolean,
    val statusText: String,
)

data class RecordingStatusPresentation(
    val text: String,
    val isWarning: Boolean,
)

object RecordingDisplay {
    fun statusText(state: RecordingState, gpsReadiness: RecordingGpsReadiness? = null): String =
        statusPresentation(state, gpsReadiness).text

    fun statusPresentation(
        state: RecordingState,
        gpsReadiness: RecordingGpsReadiness? = null,
        hasTrackPoints: Boolean = true,
    ): RecordingStatusPresentation =
        when {
            state == RecordingState.Recording && !hasTrackPoints ->
                RecordingStatusPresentation("Acquiring first GPS point...", isWarning = true)
            else ->
                RecordingStatusPresentation(baseStatusText(state), isWarning = false)
        }

    private fun baseStatusText(state: RecordingState): String = when (state) {
        RecordingState.Preparing -> "Preparing GPX recording."
        RecordingState.Recording -> "Recording in progress."
        RecordingState.StoppedUnsaved -> "A recording is ready to resume, save, or discard."
        RecordingState.Saving -> "Saving GPX recording."
        RecordingState.Saved -> "Recording saved."
        RecordingState.Error -> "Recording needs attention."
        RecordingState.Idle -> "No active recording. Start a new GPX track or import one from Files."
    }

    fun durationMillis(
        pointTimesMillis: List<Long>,
        isRecording: Boolean,
        accumulatedDurationMillis: Long,
        recordingStartedAtMillis: Long,
        nowMillis: Long,
    ): Long {
        val firstTime = pointTimesMillis.firstOrNull { it > 0L }
        if (firstTime != null) {
            val endTime = if (isRecording) {
                nowMillis
            } else {
                pointTimesMillis.lastOrNull { it > 0L } ?: firstTime
            }
            return (endTime - firstTime).coerceAtLeast(0L)
        }
        if (isRecording && recordingStartedAtMillis > 0L) return 0L
        return accumulatedDurationMillis
    }

    fun controlStates(
        state: RecordingState,
        hasTrackPoints: Boolean = true,
    ): List<RecordingControlState> = listOf(
        RecordingControlState(
            "Start",
            state.startControlTitle,
            state.canStartOrResume,
        ),
        RecordingControlState("Stop", "Stop", state.canStop && hasTrackPoints),
        RecordingControlState("Save", "Save", state.canSaveOrDiscard),
        RecordingControlState("Discard", "Discard", state.canSaveOrDiscard || (state == RecordingState.Recording && !hasTrackPoints)),
    )

    fun gpsReadiness(
        hasFreshLocation: Boolean,
        horizontalAccuracyMeters: Float?,
        provider: String? = null,
        distanceFormatter: (Double) -> String,
    ): RecordingGpsReadiness {
        if (!hasFreshLocation) {
            return RecordingGpsReadiness(false, "Waiting for GPS...")
        }
        val accuracy = horizontalAccuracyMeters ?: return RecordingGpsReadiness(false, "Waiting for GPS accuracy...")
        if (!RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = accuracy,
                isFirstPoint = true,
                provider = provider,
            )
        ) {
            return RecordingGpsReadiness(
                false,
                "Waiting for GPS... Accuracy ${distanceFormatter(accuracy.toDouble())}",
            )
        }
        if (accuracy > RecordingLocationPolicy.PREFERRED_START_HORIZONTAL_ACCURACY_METERS) {
            return RecordingGpsReadiness(true, "GPS usable. Accuracy ${distanceFormatter(accuracy.toDouble())}")
        }
        return RecordingGpsReadiness(true, "GPS ready.")
    }

    fun metricRows(
        distanceMeters: Double,
        durationMillis: Long,
        ascentMeters: Double,
        descentMeters: Double,
        elevationMeters: Double?,
        accuracyText: String,
        distanceFormatter: (Double) -> String,
        durationFormatter: (Long) -> String,
        ascentFormatter: (Double) -> String,
        elevationFormatter: (Double) -> String,
    ): List<RecordingMetricRow> = listOf(
        RecordingMetricRow("Distance", distanceFormatter(distanceMeters)),
        RecordingMetricRow("Time", durationFormatter(durationMillis)),
        RecordingMetricRow("Ascent", ascentFormatter(ascentMeters)),
        RecordingMetricRow("Descent", ascentFormatter(descentMeters)),
        RecordingMetricRow("Elevation", elevationMeters?.let(elevationFormatter) ?: "u/a"),
        RecordingMetricRow("Accuracy", accuracyText),
    )

    fun stripValues(
        distanceMeters: Double,
        durationMillis: Long,
        ascentMeters: Double,
        elevationMeters: Double?,
        distanceFormatter: (Double) -> String,
        durationFormatter: (Long) -> String,
        ascentFormatter: (Double) -> String,
        elevationFormatter: (Double) -> String,
    ): RecordingStripValues =
        RecordingStripValues(
            time = durationFormatter(durationMillis),
            distance = distanceFormatter(distanceMeters).replace(" ", ""),
            ascent = ascentFormatter(ascentMeters).replace(" ", ""),
            elevation = elevationMeters?.let(elevationFormatter)?.replace(" ", "") ?: "u/a",
        )

    fun accuracyText(accuracyMeters: Float?, distanceFormatter: (Double) -> String): String =
        accuracyMeters
            ?.let { distanceFormatter(it.toDouble()).replace(" ", "") }
            ?: "u/a"
}
