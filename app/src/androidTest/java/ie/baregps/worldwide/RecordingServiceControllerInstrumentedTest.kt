package ie.baregps.worldwide

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordingServiceControllerInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun startIntentCarriesRecordingPolicy() {
        val intent = RecordingServiceController.startIntent(
            context = context,
            quality = TrackRecordingQuality.Detail,
            reset = true,
        )

        assertEquals(RecordingForegroundService.ACTION_START, intent.action)
        assertTrue(intent.getBooleanExtra(RecordingForegroundService.EXTRA_RESET, false))
        assertEquals(
            TrackRecordingQuality.Detail.minimumDistanceMeters,
            intent.getFloatExtra(RecordingForegroundService.EXTRA_MINIMUM_DISTANCE_METERS, 0f),
            0.01f,
        )
        assertEquals(
            TrackRecordingQuality.Detail.maximumSamplingIntervalMillis,
            intent.getLongExtra(RecordingForegroundService.EXTRA_MAXIMUM_SAMPLING_INTERVAL_MILLIS, 0L),
        )
        assertEquals(
            TrackRecordingQuality.Detail.minimumTimedSampleDistanceMeters,
            intent.getFloatExtra(RecordingForegroundService.EXTRA_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS, 0f),
            0.01f,
        )
    }

    @Test
    fun stopAndDiscardIntentsUseServiceActions() {
        val stop = RecordingServiceController.stopIntent(context)
        val discard = RecordingServiceController.discardIntent(context)

        assertEquals(RecordingForegroundService.ACTION_STOP, stop.action)
        assertEquals(RecordingForegroundService.ACTION_DISCARD, discard.action)
        assertFalse(stop.hasExtra(RecordingForegroundService.EXTRA_RESET))
        assertFalse(discard.hasExtra(RecordingForegroundService.EXTRA_RESET))
    }
}
