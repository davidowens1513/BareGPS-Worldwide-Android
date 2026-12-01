package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordingLifecycleInstrumentedTest {
    @Test
    fun discardClearsActiveTrailState() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val sessionField = MainActivity::class.java.getDeclaredField("recordingSession").apply { isAccessible = true }
                val recordingSession = sessionField.get(activity) as RecordingSession
                recordingSession.prepareForStart()
                recordingSession.syncFromService(
                    listOf(
                        listOf(
                            Location(LocationManager.GPS_PROVIDER).apply {
                                latitude = 53.0
                                longitude = -8.0
                                accuracy = 5f
                                time = 1_000_000L
                            },
                        ),
                    ),
                )

                MainActivity::class.java.getDeclaredMethod("discardTrailRecording").apply {
                    isAccessible = true
                    invoke(activity)
                }

                assertEquals(0, recordingSession.locations.size)
                assertFalse(recordingSession.isRecording)
            }
        }
    }

    @Test
    fun activityDestroyDoesNotClearActiveRecordingFlag() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        RecordingForegroundService.markCurrentInstallSeen(context)
        RecordingForegroundService.setRecordingActive(context, true)
        try {
            ActivityScenario.launch(MainActivity::class.java).close()

            assertTrue(RecordingForegroundService.isRecordingActive(context))
        } finally {
            RecordingForegroundService.setRecordingActive(context, false)
            RecordingForegroundService.activeRecordingFile(context).delete()
        }
    }
}
