package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordingEngineInstrumentedTest {
    @Test
    fun acceptsUsableWalkingPointsOnce() {
        val engine = RecordingEngine(
            quality = TrackRecordingQuality.Standard,
            recordingStartedAtMillis = 1_000L,
        )

        val first = engine.evaluate(location(53.0, -8.0, accuracy = 5f, time = 1_000L), nowMillis = 1_000L)
        val second = engine.evaluate(location(53.0002, -8.0, accuracy = 5f, time = 12_000L), nowMillis = 12_000L)

        assertTrue(first.accepted)
        assertTrue(first.startedNewSegment)
        assertTrue(second.accepted)
        assertFalse(second.startedNewSegment)
        assertEquals(1, engine.segments.size)
        assertEquals(2, engine.acceptedLocations.size)
    }

    @Test
    fun rejectsPoorAccuracyWithoutMutatingTrack() {
        val engine = RecordingEngine(
            quality = TrackRecordingQuality.Standard,
            recordingStartedAtMillis = 1_000L,
        )

        val decision = engine.evaluate(location(53.0, -8.0, accuracy = 80f, time = 1_000L), nowMillis = 1_000L)

        assertFalse(decision.accepted)
        assertEquals("horizontal_accuracy", decision.rejectionReason)
        assertEquals(0, engine.acceptedLocations.size)
    }

    @Test
    fun longGpsGapStartsANewSegmentInsteadOfDrawingAcrossGap() {
        val engine = RecordingEngine(
            quality = TrackRecordingQuality.Standard,
            recordingStartedAtMillis = 1_000L,
        )

        engine.evaluate(location(53.0, -8.0, accuracy = 5f, time = 1_000L), nowMillis = 1_000L)
        engine.evaluate(location(53.0002, -8.0, accuracy = 5f, time = 8_000L), nowMillis = 8_000L)
        val afterGap = engine.evaluate(location(53.01, -8.0, accuracy = 5f, time = 120_000L), nowMillis = 120_000L)

        assertTrue(afterGap.accepted)
        assertTrue(afterGap.startedNewSegment)
        assertEquals(2, engine.segments.size)
    }

    @Test
    fun rejectsNetworkFixesForRecordingEvenWhenAccurate() {
        val engine = RecordingEngine(
            quality = TrackRecordingQuality.Standard,
            recordingStartedAtMillis = 1_000L,
        )

        val decision = engine.evaluate(
            location(53.0, -8.0, accuracy = 5f, time = 1_000L, provider = LocationManager.NETWORK_PROVIDER),
            nowMillis = 1_000L,
        )

        assertFalse(decision.accepted)
        assertEquals("horizontal_accuracy", decision.rejectionReason)
    }

    private fun location(
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        time: Long,
        provider: String = LocationManager.GPS_PROVIDER,
    ): Location =
        Location(provider).apply {
            this.latitude = latitude
            this.longitude = longitude
            this.accuracy = accuracy
            this.time = time
        }
}
