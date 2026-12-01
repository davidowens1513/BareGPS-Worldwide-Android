package ie.baregps.worldwide.core

import ie.baregps.worldwide.RecordingLocationPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RecordingMetricsTest {
    @Test
    fun emptyTrackHasNoSummary() {
        assertEquals(null, RecordingMetricsCalculator.summary(emptyList()))
    }

    @Test
    fun summaryCalculatesDistanceAndElevationTotals() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 100.0),
            TrackPoint(53.0009, -8.0000, 106.0),
            TrackPoint(53.0018, -8.0000, 103.0),
            TrackPoint(53.0027, -8.0000, 115.0),
        )

        val summary = RecordingMetricsCalculator.summary(points, smoothingWindow = 1, ascentThresholdMeters = 3.0)

        assertNotNull(summary)
        assertEquals(300.0, summary!!.distanceMeters, 8.0)
        assertEquals(18.0, summary.ascentMeters, 0.1)
        assertEquals(3.0, summary.descentMeters, 0.1)
        assertEquals(115.0, summary.currentElevationMeters!!, 0.1)
    }

    @Test
    fun smallAltitudeNoiseIsIgnoredButAnchorBoundsProtectRealGain() {
        val altitudes = listOf(100.0, 101.0, 100.5, 101.5, 110.0)
        val totals = RecordingMetricsCalculator.accumulatedElevationTotals(altitudes, noiseThreshold = 3.0)
        val anchors = RecordingMetricsCalculator.altitudeAnchorBounds(altitudes)

        assertEquals(9.5, totals.first, 0.1)
        assertEquals(0.0, totals.second, 0.1)
        assertEquals(10.0, anchors.first, 0.1)
    }

    @Test
    fun endpointFloorProtectsObviousNetAscentFromSmoothing() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 6.0),
            TrackPoint(53.0009, -8.0000, 106.0),
        )

        val summary = RecordingMetricsCalculator.summary(points, smoothingWindow = 5, ascentThresholdMeters = 4.0)

        assertEquals(100.0, summary!!.ascentMeters, 0.1)
        assertEquals(0.0, summary.descentMeters, 0.1)
    }

    @Test
    fun endpointFloorProtectsObviousNetDescentFromSmoothing() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 106.0),
            TrackPoint(53.0009, -8.0000, 6.0),
        )

        val summary = RecordingMetricsCalculator.summary(points, smoothingWindow = 5, ascentThresholdMeters = 4.0)

        assertEquals(0.0, summary!!.ascentMeters, 0.1)
        assertEquals(100.0, summary.descentMeters, 0.1)
    }

    @Test
    fun medianSmoothingSuppressesSingleSpike() {
        val smoothed = RecordingMetricsCalculator.smoothedAltitudes(
            listOf(100.0, 101.0, 180.0, 102.0, 103.0),
            smoothingWindow = 3,
        )

        assertEquals(listOf(100.5, 101.0, 102.0, 103.0, 102.5), smoothed)
    }

    @Test
    fun defaultFieldSmoothingSuppressesFlatAltitudeNoise() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 100.0),
            TrackPoint(53.0001, -8.0000, 100.0),
            TrackPoint(53.0002, -8.0000, 106.0),
            TrackPoint(53.0003, -8.0000, 94.0),
            TrackPoint(53.0004, -8.0000, 100.0),
            TrackPoint(53.0005, -8.0000, 100.0),
            TrackPoint(53.0006, -8.0000, 106.0),
            TrackPoint(53.0007, -8.0000, 94.0),
            TrackPoint(53.0008, -8.0000, 100.0),
            TrackPoint(53.0009, -8.0000, 100.0),
        )

        val summary = RecordingMetricsCalculator.summary(
            points = points,
            smoothingWindow = RecordingLocationPolicy.ELEVATION_SMOOTHING_WINDOW,
            ascentThresholdMeters = RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS,
        )

        assertEquals(0.0, summary!!.ascentMeters, 0.1)
        assertEquals(0.0, summary.descentMeters, 0.1)
    }

    @Test
    fun defaultFieldSmoothingKeepsSustainedNetAscent() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 100.0),
            TrackPoint(53.0001, -8.0000, 101.0),
            TrackPoint(53.0002, -8.0000, 103.0),
            TrackPoint(53.0003, -8.0000, 106.0),
            TrackPoint(53.0004, -8.0000, 109.0),
            TrackPoint(53.0005, -8.0000, 112.0),
            TrackPoint(53.0006, -8.0000, 115.0),
            TrackPoint(53.0007, -8.0000, 118.0),
        )

        val summary = RecordingMetricsCalculator.summary(
            points = points,
            smoothingWindow = RecordingLocationPolicy.ELEVATION_SMOOTHING_WINDOW,
            ascentThresholdMeters = RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS,
        )

        assertEquals(18.0, summary!!.ascentMeters, 0.1)
        assertEquals(0.0, summary.descentMeters, 0.1)
    }

    @Test
    fun fieldStyleWalkingTrackKeepsDistanceAndAscentWithinTolerance() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 100.0, 0L),
            TrackPoint(53.0005, -8.0001, 104.0, 10_000L),
            TrackPoint(53.0010, -8.0000, 107.0, 20_000L),
            TrackPoint(53.0015, -8.0001, 111.0, 30_000L),
            TrackPoint(53.0020, -8.0000, 114.0, 40_000L),
        )

        val summary = RecordingMetricsCalculator.summary(points, smoothingWindow = 3, ascentThresholdMeters = 3.0)

        assertEquals(228.0, summary!!.distanceMeters, 16.0)
        assertEquals(14.0, summary.ascentMeters, 0.1)
    }

    @Test
    fun altitudeSpikeDoesNotInflateAscentOrDescent() {
        val points = listOf(
            TrackPoint(53.0000, -8.0000, 100.0),
            TrackPoint(53.0005, -8.0000, 101.0),
            TrackPoint(53.0010, -8.0000, 165.0),
            TrackPoint(53.0015, -8.0000, 102.0),
            TrackPoint(53.0020, -8.0000, 104.0),
        )

        val summary = RecordingMetricsCalculator.summary(points, smoothingWindow = 3, ascentThresholdMeters = 3.0)

        assertEquals(4.0, summary!!.ascentMeters, 0.1)
        assertEquals(1.0, summary.descentMeters, 0.1)
    }
}
