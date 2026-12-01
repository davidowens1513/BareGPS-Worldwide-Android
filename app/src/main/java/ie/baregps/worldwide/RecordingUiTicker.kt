package ie.baregps.worldwide

import android.os.Handler

class RecordingUiTicker(
    private val handler: Handler,
    private val refresh: () -> Unit,
    private val isRecording: () -> Boolean,
    private val intervalMillis: Long = 1_000L,
) {
    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            if (isRecording()) handler.postDelayed(this, intervalMillis)
        }
    }

    fun start() {
        stop()
        handler.post(ticker)
    }

    fun stop() {
        handler.removeCallbacks(ticker)
    }
}
