package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingLocationPolicyTest {
    @Test
    fun breadcrumbLimitsMatchFieldTestPolicy() {
        assertEquals(150_000L, RecordingLocationPolicy.BREADCRUMB_TRAIL_DURATION_MILLIS)
        assertEquals(200.0, RecordingLocationPolicy.BREADCRUMB_TRAIL_MAXIMUM_LENGTH_METERS, 0.0)
        assertEquals(2.0, RecordingLocationPolicy.BREADCRUMB_MINIMUM_DISTANCE_METERS, 0.0)
    }

    @Test
    fun breadcrumbAccuracyRejectsMissingInvalidAndCoarseFixes() {
        assertTrue(RecordingLocationPolicy.hasUsableBreadcrumbAccuracy(35f))
        assertFalse(RecordingLocationPolicy.hasUsableBreadcrumbAccuracy(35.1f))
        assertFalse(RecordingLocationPolicy.hasUsableBreadcrumbAccuracy(-1f))
        assertFalse(RecordingLocationPolicy.hasUsableBreadcrumbAccuracy(null))
    }

    @Test
    fun ascentThresholdMatchesSmoothedMetricsNoiseFloor() {
        assertEquals(6.0, RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS, 0.0)
    }

    @Test
    fun smoothingWindowKeepsFieldAscentResponsive() {
        assertEquals(6, RecordingLocationPolicy.ELEVATION_SMOOTHING_WINDOW)
    }

    @Test
    fun implausibleJumpRejectsTooFastMovement() {
        assertTrue(
            RecordingLocationPolicy.isImplausibleJump(
                distanceMeters = 200.0,
                timeSinceLastPointMillis = 10_000L,
                minimumDistanceMeters = 8f,
            ),
        )
    }

    @Test
    fun implausibleJumpAllowsPlausibleMovement() {
        assertFalse(
            RecordingLocationPolicy.isImplausibleJump(
                distanceMeters = 40.0,
                timeSinceLastPointMillis = 10_000L,
                minimumDistanceMeters = 8f,
            ),
        )
    }

    @Test
    fun implausibleJumpUsesMinimumDistanceWhenTimestampDoesNotAdvance() {
        assertTrue(RecordingLocationPolicy.isImplausibleJump(9.0, 0L, minimumDistanceMeters = 8f))
        assertFalse(RecordingLocationPolicy.isImplausibleJump(8.0, 0L, minimumDistanceMeters = 8f))
    }

    @Test
    fun freshLocationAllowsRecentTimestamps() {
        assertTrue(
            RecordingLocationPolicy.isFreshLocation(
                locationTimeMillis = 1_000L,
                nowMillis = 31_000L,
                maximumAgeMillis = 30_000L,
            ),
        )
    }

    @Test
    fun freshLocationRejectsMissingOrStaleTimestamps() {
        assertFalse(RecordingLocationPolicy.isFreshLocation(locationTimeMillis = 0L, nowMillis = 31_000L))
        assertFalse(
            RecordingLocationPolicy.isFreshLocation(
                locationTimeMillis = 999L,
                nowMillis = 31_000L,
                maximumAgeMillis = 30_000L,
            ),
        )
    }

    @Test
    fun freshLocationAllowsDeviceClockSkewTowardFuture() {
        assertTrue(
            RecordingLocationPolicy.isFreshLocation(
                locationTimeMillis = 32_000L,
                nowMillis = 31_000L,
                maximumAgeMillis = 30_000L,
            ),
        )
    }

    @Test
    fun appendPointWhenMinimumDistanceIsReached() {
        assertTrue(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 8f,
                timeSinceLastPointMillis = 1_000L,
                hasMeaningfulAltitudeChange = false,
                lastHorizontalAccuracyMeters = 2f,
                currentHorizontalAccuracyMeters = 2f,
                minimumDistanceMeters = 8f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }

    @Test
    fun appendTimedPointWhenDistanceIsMeaningful() {
        assertTrue(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 3f,
                timeSinceLastPointMillis = 6_000L,
                hasMeaningfulAltitudeChange = false,
                lastHorizontalAccuracyMeters = 1f,
                currentHorizontalAccuracyMeters = 1f,
                minimumDistanceMeters = 8f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }

    @Test
    fun skipAltitudeOnlyTimedPointToAvoidStationaryZigZagNoise() {
        assertFalse(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 1f,
                timeSinceLastPointMillis = 6_000L,
                hasMeaningfulAltitudeChange = true,
                lastHorizontalAccuracyMeters = 1f,
                currentHorizontalAccuracyMeters = 1f,
                minimumDistanceMeters = 8f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }

    @Test
    fun skipShortPointBeforeTimedSampleWindow() {
        assertFalse(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 2f,
                timeSinceLastPointMillis = 5_999L,
                hasMeaningfulAltitudeChange = true,
                lastHorizontalAccuracyMeters = 1f,
                currentHorizontalAccuracyMeters = 1f,
                minimumDistanceMeters = 8f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }

    @Test
    fun firstRecordingPointRequiresBetterAccuracy() {
        assertTrue(RecordingLocationPolicy.hasUsableRecordingAccuracy(20f, isFirstPoint = true))
        assertFalse(RecordingLocationPolicy.hasUsableRecordingAccuracy(36f, isFirstPoint = true))
        assertTrue(RecordingLocationPolicy.hasUsableRecordingAccuracy(14f, isFirstPoint = true))
        assertTrue(RecordingLocationPolicy.hasUsableRecordingAccuracy(20f, isFirstPoint = false))
        assertFalse(RecordingLocationPolicy.hasUsableRecordingAccuracy(null, isFirstPoint = false))
    }

    @Test
    fun recordingPointsMustComeFromGpsProvider() {
        assertFalse(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 5f,
                isFirstPoint = true,
                provider = android.location.LocationManager.NETWORK_PROVIDER,
            ),
        )
        assertFalse(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 5f,
                isFirstPoint = true,
                provider = "fused",
            ),
        )
        assertTrue(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 20f,
                isFirstPoint = true,
                provider = android.location.LocationManager.GPS_PROVIDER,
            ),
        )
    }

    @Test
    fun settlingWindowRequiresBetterAccuracyForEarlyAppendedPoints() {
        assertFalse(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 20f,
                isFirstPoint = false,
                recordingElapsedMillis = 10_000L,
            ),
        )
        assertTrue(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 18f,
                isFirstPoint = false,
                recordingElapsedMillis = 10_000L,
            ),
        )
        assertTrue(
            RecordingLocationPolicy.hasUsableRecordingAccuracy(
                horizontalAccuracyMeters = 20f,
                isFirstPoint = false,
                recordingElapsedMillis = 31_000L,
            ),
        )
    }

    @Test
    fun settlingWindowUsesLowerPlausibleSpeedThreshold() {
        assertEquals(
            2.5,
            RecordingLocationPolicy.maximumPlausibleSpeedMetersPerSecond(10_000L),
            0.0,
        )
        assertEquals(
            5.5,
            RecordingLocationPolicy.maximumPlausibleSpeedMetersPerSecond(31_000L),
            0.0,
        )
        assertTrue(
            RecordingLocationPolicy.isImplausibleJump(
                distanceMeters = 30.0,
                timeSinceLastPointMillis = 10_000L,
                minimumDistanceMeters = 7f,
                maximumPlausibleSpeedMetersPerSecond = RecordingLocationPolicy.maximumPlausibleSpeedMetersPerSecond(10_000L),
            ),
        )
        assertFalse(
            RecordingLocationPolicy.isImplausibleJump(
                distanceMeters = 30.0,
                timeSinceLastPointMillis = 10_000L,
                minimumDistanceMeters = 7f,
                maximumPlausibleSpeedMetersPerSecond = RecordingLocationPolicy.maximumPlausibleSpeedMetersPerSecond(31_000L),
            ),
        )
    }

    @Test
    fun skipPointInsideGpsAccuracyJitterRadius() {
        assertFalse(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 10f,
                timeSinceLastPointMillis = 10_000L,
                hasMeaningfulAltitudeChange = false,
                lastHorizontalAccuracyMeters = 12f,
                currentHorizontalAccuracyMeters = 12f,
                minimumDistanceMeters = 8f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }

    @Test
    fun appendPointOutsideGpsAccuracyJitterRadius() {
        assertTrue(
            RecordingLocationPolicy.shouldAppendPoint(
                distanceFromLastPointMeters = 12f,
                timeSinceLastPointMillis = 10_000L,
                hasMeaningfulAltitudeChange = false,
                lastHorizontalAccuracyMeters = 12f,
                currentHorizontalAccuracyMeters = 12f,
                minimumDistanceMeters = 7f,
                maximumSamplingIntervalMillis = 6_000L,
                minimumTimedSampleDistanceMeters = 3f,
            ),
        )
    }
}
