package ie.baregps.worldwide

import ie.baregps.worldwide.core.RecordingState
import android.location.LocationManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingDisplayTest {
    @Test
    fun statusTextReflectsRecordingState() {
        assertEquals(
            "Recording in progress.",
            RecordingDisplay.statusText(RecordingState.Recording),
        )
        assertEquals(
            "A recording is ready to resume, save, or discard.",
            RecordingDisplay.statusText(RecordingState.StoppedUnsaved),
        )
        assertEquals(
            "No active recording. Start a new GPX track or import one from Files.",
            RecordingDisplay.statusText(RecordingState.Idle),
        )
    }

    @Test
    fun durationUsesLiveNowWhenRecordingHasTimedPoints() {
        assertEquals(
            20_000L,
            RecordingDisplay.durationMillis(
                pointTimesMillis = listOf(10_000L, 15_000L),
                isRecording = true,
                accumulatedDurationMillis = 0L,
                recordingStartedAtMillis = 0L,
                nowMillis = 30_000L,
            ),
        )
    }

    @Test
    fun durationUsesLastPointWhenRecordingIsPaused() {
        assertEquals(
            5_000L,
            RecordingDisplay.durationMillis(
                pointTimesMillis = listOf(10_000L, 15_000L),
                isRecording = false,
                accumulatedDurationMillis = 0L,
                recordingStartedAtMillis = 0L,
                nowMillis = 30_000L,
            ),
        )
    }

    @Test
    fun durationDoesNotCountBeforeFirstAcceptedPoint() {
        assertEquals(
            0L,
            RecordingDisplay.durationMillis(
                pointTimesMillis = emptyList(),
                isRecording = true,
                accumulatedDurationMillis = 4_000L,
                recordingStartedAtMillis = 10_000L,
                nowMillis = 17_000L,
            ),
        )
    }

    @Test
    fun controlStatesResumeAndEnableSaveOnlyWhenPausedWithPoints() {
        val states = RecordingDisplay.controlStates(RecordingState.StoppedUnsaved)
            .associateBy { it.key }

        assertEquals("Resume", states.getValue("Start").displayTitle)
        assertEquals(true, states.getValue("Start").enabled)
        assertEquals(false, states.getValue("Stop").enabled)
        assertEquals(true, states.getValue("Save").enabled)
        assertEquals(true, states.getValue("Discard").enabled)
    }

    @Test
    fun controlStatesDisableActionsWhileSaving() {
        val states = RecordingDisplay.controlStates(RecordingState.Saving)
            .associateBy { it.key }

        assertEquals(false, states.getValue("Start").enabled)
        assertEquals(false, states.getValue("Stop").enabled)
        assertEquals(false, states.getValue("Save").enabled)
        assertEquals(false, states.getValue("Discard").enabled)
    }

    @Test
    fun controlStatesEnableIdleStartWhileGpsIsStillAcquiring() {
        val waiting = RecordingDisplay.controlStates(RecordingState.Idle)
            .associateBy { it.key }
        val stopped = RecordingDisplay.controlStates(RecordingState.StoppedUnsaved)
            .associateBy { it.key }

        assertEquals(true, waiting.getValue("Start").enabled)
        assertEquals("Start", waiting.getValue("Start").displayTitle)
        assertEquals(true, stopped.getValue("Start").enabled)
        assertEquals("Resume", stopped.getValue("Start").displayTitle)
    }

    @Test
    fun controlStatesTreatFirstPointAcquisitionAsCancelableButNotStoppable() {
        val states = RecordingDisplay.controlStates(RecordingState.Recording, hasTrackPoints = false)
            .associateBy { it.key }

        assertEquals(false, states.getValue("Start").enabled)
        assertEquals(false, states.getValue("Stop").enabled)
        assertEquals(false, states.getValue("Save").enabled)
        assertEquals(true, states.getValue("Discard").enabled)
    }

    @Test
    fun controlStatesEnableStopOnlyAfterRecordingHasTrackPoints() {
        val states = RecordingDisplay.controlStates(RecordingState.Recording, hasTrackPoints = true)
            .associateBy { it.key }

        assertEquals(false, states.getValue("Start").enabled)
        assertEquals(true, states.getValue("Stop").enabled)
        assertEquals(false, states.getValue("Save").enabled)
        assertEquals(false, states.getValue("Discard").enabled)
    }

    @Test
    fun idleStatusWaitsForUserInputEvenWhenGpsIsNotReady() {
        assertEquals(
            "No active recording. Start a new GPX track or import one from Files.",
            RecordingDisplay.statusText(
                RecordingState.Idle,
                RecordingGpsReadiness(ready = false, statusText = "Waiting for GPS..."),
            ),
        )
        assertEquals(
            "No active recording. Start a new GPX track or import one from Files.",
            RecordingDisplay.statusText(
                RecordingState.Idle,
                RecordingGpsReadiness(ready = true, statusText = "GPS ready."),
            ),
        )
        assertEquals(
            "Recording in progress.",
            RecordingDisplay.statusText(
                RecordingState.Recording,
                RecordingGpsReadiness(ready = false, statusText = "Waiting for GPS..."),
            ),
        )
    }

    @Test
    fun statusPresentationMarksOnlyActiveAcquisitionAsWarning() {
        assertEquals(
            RecordingStatusPresentation(
                "No active recording. Start a new GPX track or import one from Files.",
                isWarning = false,
            ),
            RecordingDisplay.statusPresentation(
                RecordingState.Idle,
                RecordingGpsReadiness(ready = false, statusText = "Waiting for GPS..."),
            ),
        )
        assertEquals(
            RecordingStatusPresentation("Recording in progress.", isWarning = false),
            RecordingDisplay.statusPresentation(RecordingState.Recording),
        )
        assertEquals(
            RecordingStatusPresentation("Acquiring first GPS point...", isWarning = true),
            RecordingDisplay.statusPresentation(RecordingState.Recording, hasTrackPoints = false),
        )
    }

    @Test
    fun gpsReadinessUsesFirstPointRecordingAccuracy() {
        assertEquals(
            RecordingGpsReadiness(false, "Waiting for GPS..."),
            RecordingDisplay.gpsReadiness(
                hasFreshLocation = false,
                horizontalAccuracyMeters = null,
                distanceFormatter = { "${it.toInt()} m" },
            ),
        )
        assertEquals(
            RecordingGpsReadiness(true, "GPS usable. Accuracy 20 m"),
            RecordingDisplay.gpsReadiness(
                hasFreshLocation = true,
                horizontalAccuracyMeters = 20f,
                distanceFormatter = { "${it.toInt()} m" },
            ),
        )
        assertEquals(
            RecordingGpsReadiness(false, "Waiting for GPS... Accuracy 25 m"),
            RecordingDisplay.gpsReadiness(
                hasFreshLocation = true,
                horizontalAccuracyMeters = 25f,
                provider = LocationManager.NETWORK_PROVIDER,
                distanceFormatter = { "${it.toInt()} m" },
            ),
        )
        assertEquals(
            RecordingGpsReadiness(false, "Waiting for GPS... Accuracy 36 m"),
            RecordingDisplay.gpsReadiness(
                hasFreshLocation = true,
                horizontalAccuracyMeters = 36f,
                distanceFormatter = { "${it.toInt()} m" },
            ),
        )
        assertEquals(
            RecordingGpsReadiness(true, "GPS ready."),
            RecordingDisplay.gpsReadiness(
                hasFreshLocation = true,
                horizontalAccuracyMeters = 10f,
                distanceFormatter = { "${it.toInt()} m" },
            ),
        )
    }

    @Test
    fun metricRowsKeepDialogOrderAndFallbacks() {
        val rows = RecordingDisplay.metricRows(
            distanceMeters = 1200.0,
            durationMillis = 65_000L,
            ascentMeters = 42.0,
            descentMeters = 18.0,
            elevationMeters = null,
            accuracyText = "7m",
            distanceFormatter = { "${it.toInt()}m" },
            durationFormatter = { "${it / 1000}s" },
            ascentFormatter = { "${it.toInt()}m" },
            elevationFormatter = { "${it.toInt()}m" },
        )

        assertEquals(
            listOf("Distance", "Time", "Ascent", "Descent", "Elevation", "Accuracy"),
            rows.map { it.title },
        )
        assertEquals(listOf("1200m", "65s", "42m", "18m", "u/a", "7m"), rows.map { it.value })
    }

    @Test
    fun stripValuesCompactMetricSpacingAndFallbackElevation() {
        val values = RecordingDisplay.stripValues(
            distanceMeters = 1200.0,
            durationMillis = 65_000L,
            ascentMeters = 42.0,
            elevationMeters = null,
            distanceFormatter = { "${it.toInt()} m" },
            durationFormatter = { "${it / 1000} s" },
            ascentFormatter = { "${it.toInt()} m" },
            elevationFormatter = { "${it.toInt()} m" },
        )

        assertEquals(RecordingStripValues("65 s", "1200m", "42m", "u/a"), values)
    }

    @Test
    fun accuracyTextCompactsFormattedDistanceOrFallsBack() {
        assertEquals(
            "7m",
            RecordingDisplay.accuracyText(7f) { "${it.toInt()} m" },
        )
        assertEquals(
            "u/a",
            RecordingDisplay.accuracyText(null) { "${it.toInt()} m" },
        )
    }

    @Test
    fun compactRecordingStripWidthGivesExtraSpaceToMetricsNotStatusCircle() {
        val narrow = RecordingStripLayout.metricsAndStatusWidths(stripWidthDp = 226, metricCount = 4, statusWidthDp = 42)
        val wide = RecordingStripLayout.metricsAndStatusWidths(stripWidthDp = 286, metricCount = 4, statusWidthDp = 42)

        assertEquals(42, narrow.statusWidthDp)
        assertEquals(42, wide.statusWidthDp)
        assertTrue(wide.metricWidthDp > narrow.metricWidthDp)
    }
}
