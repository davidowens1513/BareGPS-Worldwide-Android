package ie.baregps.worldwide

import android.location.LocationManager
import android.os.Build
import androidx.core.location.LocationCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordingForegroundServiceInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun cleanup() {
        RecordingForegroundService.activeRecordingFile(context).delete()
        RecordingForegroundService.recordingDiagnosticsFile(context).delete()
        RecordingForegroundService.setRecordingActive(context, false)
    }

    @Test
    fun activeRecordingFlagCanBePersistedAndCleared() {
        RecordingForegroundService.setRecordingActive(context, true)
        assertTrue(RecordingForegroundService.isRecordingActive(context))

        RecordingForegroundService.setRecordingActive(context, false)
        assertFalse(RecordingForegroundService.isRecordingActive(context))
    }

    @Test
    fun staleInstallMarkerClearsActiveRecordingFiles() {
        RecordingForegroundService.activeRecordingFile(context).writeText("""{"segment":0}""")
        RecordingForegroundService.recordingDiagnosticsFile(context).writeText("""{"accepted":false}""")
        RecordingForegroundService.setRecordingActive(context, true)
        context.getSharedPreferences("gpx_recording_service", android.content.Context.MODE_PRIVATE)
            .edit()
            .putLong("appLastUpdateTime", Long.MIN_VALUE)
            .apply()

        RecordingForegroundService.clearStaleActiveRecordingIfNeeded(context)

        assertFalse(RecordingForegroundService.isRecordingActive(context))
        assertFalse(RecordingForegroundService.activeRecordingFile(context).exists())
        assertFalse(RecordingForegroundService.recordingDiagnosticsFile(context).exists())
    }

    @Test
    fun activeAcquisitionWithoutAcceptedPointsCanBeRestored() {
        RecordingForegroundService.activeRecordingFile(context).delete()
        RecordingForegroundService.recordingDiagnosticsFile(context).delete()
        RecordingForegroundService.setRecordingActive(context, true)

        assertTrue(RecordingForegroundService.shouldRestoreActiveRecording(context))
        assertTrue(RecordingForegroundService.readRecordedSegments(context).isEmpty())
    }

    @Test
    fun readRecordedSegmentsSkipsBadLinesAndRestoresLocationFields() {
        val file = RecordingForegroundService.activeRecordingFile(context)
        file.writeText(
            """
            {"provider":"gps","segment":0,"latitude":53.1,"longitude":-8.2,"time":12345,"altitude":101.5,"mslAltitude":44.5,"accuracy":4.5,"verticalAccuracy":3.0}
            not-json
            {"provider":"network","segment":1,"latitude":53.2,"longitude":-8.3,"time":12346}
            """.trimIndent()
        )

        val segments = RecordingForegroundService.readRecordedSegments(context)
        val locations = segments.flatten()

        assertEquals(2, segments.size)
        assertEquals(2, locations.size)
        assertEquals(LocationManager.GPS_PROVIDER, locations[0].provider)
        assertEquals(53.1, locations[0].latitude, 0.0001)
        assertEquals(-8.2, locations[0].longitude, 0.0001)
        assertEquals(12345L, locations[0].time)
        assertEquals(44.5, locations[0].altitude, 0.1)
        assertTrue(LocationCompat.hasMslAltitude(locations[0]))
        assertEquals(44.5, LocationCompat.getMslAltitudeMeters(locations[0]), 0.1)
        assertEquals(4.5f, locations[0].accuracy, 0.1f)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertEquals(3.0f, locations[0].verticalAccuracyMeters, 0.1f)
        }
        assertEquals(LocationManager.NETWORK_PROVIDER, locations[1].provider)
        assertFalse(locations[1].hasAltitude())
    }

    @Test
    fun readRecordingDiagnosticsReturnsActiveDiagnosticLog() {
        RecordingForegroundService.recordingDiagnosticsFile(context).writeText(
            """{"accepted":false,"rejectionReason":"horizontal_accuracy"}""" + "\n",
        )

        val diagnostics = RecordingForegroundService.readRecordingDiagnostics(context)

        assertTrue(diagnostics.contains("horizontal_accuracy"))
    }
}
