package ie.baregps.worldwide

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.SeekBar
import kotlin.math.roundToInt

class ZoomSliderController(
    private val maximumZoom: Double,
    private val currentZoom: () -> Double?,
    private val animateZoomTo: (Double) -> Unit,
) {
    private lateinit var slider: SeekBar
    private var isSyncing = false

    fun createSlider(context: Context, activeColor: Int): SeekBar {
        return SeekBar(context).apply {
            max = ((maximumZoom - MINIMUM_ZOOM) * 10).roundToInt()
            progress = progressForCurrentZoom()
            thumbTintList = ColorStateList.valueOf(Color.WHITE)
            progressTintList = ColorStateList.valueOf(activeColor)
            progressBackgroundTintList = ColorStateList.valueOf(Color.argb(60, 0, 0, 0))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !isSyncing) {
                        animateZoomTo((MINIMUM_ZOOM + progress / 10.0).coerceAtMost(maximumZoom))
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
            slider = this
        }
    }

    fun updateFromMap() {
        if (!::slider.isInitialized) return
        val progress = progressForCurrentZoom().coerceIn(0, slider.max)
        if (slider.progress == progress) return
        isSyncing = true
        slider.progress = progress
        isSyncing = false
    }

    private fun progressForCurrentZoom(): Int {
        val zoom = currentZoom() ?: DEFAULT_ZOOM
        return MapOverlayDisplay.zoomProgress(zoom, maximumZoom = maximumZoom)
    }

    private companion object {
        private const val MINIMUM_ZOOM = 6.0
        private const val DEFAULT_ZOOM = 12.4
    }
}
