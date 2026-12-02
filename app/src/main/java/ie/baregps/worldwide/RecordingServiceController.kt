package ie.baregps.worldwide

import android.content.Context
import android.content.Intent
import android.location.Location
import androidx.core.content.ContextCompat

class RecordingServiceController(private val context: Context) {
    fun isActive(): Boolean =
        RecordingForegroundService.isRecordingActive(context)

    fun start(quality: TrackRecordingQuality, reset: Boolean) {
        ContextCompat.startForegroundService(context, startIntent(context, quality, reset))
    }

    fun stop() {
        context.startService(stopIntent(context))
    }

    fun interrupt(reason: String) {
        context.startService(interruptIntent(context, reason))
    }

    fun discard() {
        context.startService(discardIntent(context))
        RecordingForegroundService.discardActiveRecording(context)
    }

    fun readRecordedSegments(): List<List<Location>> =
        RecordingForegroundService.readRecordedSegments(context)

    fun readDiagnostics(): String =
        RecordingForegroundService.readRecordingDiagnostics(context)

    companion object {
        fun startIntent(context: Context, quality: TrackRecordingQuality, reset: Boolean): Intent =
            Intent(context, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_START
                putExtra(RecordingForegroundService.EXTRA_RESET, reset)
                putExtra(RecordingForegroundService.EXTRA_MINIMUM_DISTANCE_METERS, quality.minimumDistanceMeters)
                putExtra(
                    RecordingForegroundService.EXTRA_MAXIMUM_SAMPLING_INTERVAL_MILLIS,
                    quality.maximumSamplingIntervalMillis,
                )
                putExtra(
                    RecordingForegroundService.EXTRA_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS,
                    quality.minimumTimedSampleDistanceMeters,
                )
            }

        fun stopIntent(context: Context): Intent =
            Intent(context, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_STOP
            }

        fun discardIntent(context: Context): Intent =
            Intent(context, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_DISCARD
            }

        fun interruptIntent(context: Context, reason: String): Intent =
            Intent(context, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_INTERRUPT
                putExtra(RecordingForegroundService.EXTRA_INTERRUPTION_REASON, reason)
            }
    }
}
