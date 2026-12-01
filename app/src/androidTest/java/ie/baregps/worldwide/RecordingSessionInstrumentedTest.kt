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
class RecordingSessionInstrumentedTest {
    @Test
    fun startStopAndDiscardOwnRecordingState() {
        var now = 10_000L
        val session = RecordingSession(nowMillis = { now })

        session.prepareForStart()
        assertTrue(session.isRecording)

        now = 16_000L
        session.stop()
        assertFalse(session.isRecording)
        assertEquals(0L, session.durationMillis())

        session.discard()
        assertFalse(session.isRecording)
        assertEquals(0, session.locations.size)
        assertEquals(0L, session.durationMillis())
    }

    @Test
    fun syncFromServiceOwnsAcceptedSegmentsAndBuildsSummary() {
        val session = RecordingSession(nowMillis = { 1_000L })
        session.prepareForStart()

        val first = location(53.0, -8.0, accuracy = 5f, time = 1_000L)
        val second = location(53.0002, -8.0, accuracy = 5f, time = 8_000L)
        val synced = session.syncFromService(listOf(listOf(first, second)))

        assertTrue(synced)
        assertEquals(2, session.locations.size)
        assertEquals(first.latitude, session.locations[0].latitude, 0.000001)
        assertEquals(second.latitude, session.locations[1].latitude, 0.000001)
        assertEquals(1, session.segments.size)
        assertTrue(session.distanceMeters > 0.0)
    }

    @Test
    fun syncFromServiceReplacesLocationsAndSummary() {
        val session = RecordingSession()
        val synced = session.syncFromService(
            listOf(
                listOf(
                    location(53.0, -8.0, accuracy = 5f, time = 1_000L),
                    location(53.0002, -8.0, accuracy = 5f, time = 8_000L),
                ),
            ),
        )

        assertTrue(synced)
        assertEquals(2, session.locations.size)
        assertTrue(session.distanceMeters > 0.0)
    }

    @Test
    fun syncFromServiceDoesNotCountDistanceAcrossSegmentBreaks() {
        val session = RecordingSession()
        val synced = session.syncFromService(
            listOf(
                listOf(
                    location(53.0, -8.0, accuracy = 5f, time = 1_000L),
                    location(53.0002, -8.0, accuracy = 5f, time = 8_000L),
                ),
                listOf(
                    location(54.0, -8.0, accuracy = 5f, time = 120_000L),
                    location(54.0002, -8.0, accuracy = 5f, time = 128_000L),
                ),
            ),
        )

        assertTrue(synced)
        assertEquals(2, session.segments.size)
        assertTrue(session.distanceMeters in 40.0..50.0)
    }

    private fun location(latitude: Double, longitude: Double, accuracy: Float, time: Long): Location =
        Location(LocationManager.GPS_PROVIDER).apply {
            this.latitude = latitude
            this.longitude = longitude
            this.accuracy = accuracy
            this.time = time
        }
}
