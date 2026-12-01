package ie.baregps.worldwide

import android.location.Location
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import org.maplibre.android.geometry.LatLng

class MapStatusOverlayController(
    private val mainHandler: Handler = Handler(Looper.getMainLooper()),
    private val hillCountVisibleMillis: Long = 20_000L,
) {
    private var lastHillCount: Int? = null
    private var showHillCount = true
    private var latestStatus: StatusSnapshot? = null
    private val hideHillCountRunnable = Runnable {
        showHillCount = false
        latestStatus?.let(::renderStatus)
    }

    fun update(label: TextView, lines: List<String>) {
        if (lines.isEmpty()) {
            label.visibility = View.GONE
        } else {
            label.text = lines.joinToString("\n")
            label.visibility = View.VISIBLE
        }
    }

    fun updateStatus(
        label: TextView,
        hillCount: Int,
        currentLocation: Location?,
        indicatedCoordinate: LatLng?,
        gridReference: (Double, Double) -> String?,
        distanceText: (Double) -> String,
    ) {
        val current = currentLocation?.let { gridReference(it.latitude, it.longitude) }
        val indicated = indicatedCoordinate?.let { gridReference(it.latitude, it.longitude) }
        if (lastHillCount != hillCount) {
            lastHillCount = hillCount
            showHillCount = true
            mainHandler.removeCallbacks(hideHillCountRunnable)
            mainHandler.postDelayed(hideHillCountRunnable, hillCountVisibleMillis)
        }
        val status = StatusSnapshot(
            label = label,
            hillCount = hillCount,
            currentGridReference = current,
            indicatedGridReference = indicated,
            distanceToCentreText = distanceToCentreText(currentLocation, indicatedCoordinate, distanceText),
            gpsAccuracyText = gpsAccuracyText(currentLocation, distanceText),
        )
        latestStatus = status
        renderStatus(status)
    }

    private fun gpsAccuracyText(location: Location?, distanceText: (Double) -> String): String? {
        val accurateLocation = location?.takeIf { it.hasAccuracy() } ?: return null
        return MapOverlayDisplay.gpsAccuracyText(distanceText(accurateLocation.accuracy.toDouble()).replace(" ", ""))
    }

    private fun distanceToCentreText(
        currentLocation: Location?,
        indicatedCoordinate: LatLng?,
        distanceText: (Double) -> String,
    ): String? {
        val current = currentLocation ?: return null
        val centre = indicatedCoordinate ?: return null
        val results = FloatArray(1)
        Location.distanceBetween(
            current.latitude,
            current.longitude,
            centre.latitude,
            centre.longitude,
            results,
        )
        return MapOverlayDisplay.distanceToCentreText(distanceText(results[0].toDouble()).replace(" ", ""))
    }

    private fun renderStatus(status: StatusSnapshot) {
        update(
            label = status.label,
            lines = MapOverlayDisplay.statusLines(
                hillCount = status.hillCount,
                showHillCount = showHillCount,
                currentGridReference = status.currentGridReference,
                indicatedGridReference = status.indicatedGridReference,
                distanceToCentreText = status.distanceToCentreText,
                gpsAccuracyText = status.gpsAccuracyText,
            ),
        )
    }

    private data class StatusSnapshot(
        val label: TextView,
        val hillCount: Int,
        val currentGridReference: String?,
        val indicatedGridReference: String?,
        val distanceToCentreText: String?,
        val gpsAccuracyText: String?,
    )
}
