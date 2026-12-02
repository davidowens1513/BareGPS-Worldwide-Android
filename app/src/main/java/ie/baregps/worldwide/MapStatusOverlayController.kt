package ie.baregps.worldwide

import android.location.Location
import android.view.View
import android.widget.TextView
import org.maplibre.android.geometry.LatLng

class MapStatusOverlayController {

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
        currentLocation: Location?,
        indicatedCoordinate: LatLng?,
        gridReference: (Double, Double) -> String?,
        distanceText: (Double) -> String,
    ) {
        val current = currentLocation?.let { gridReference(it.latitude, it.longitude) }
        val indicated = indicatedCoordinate?.let { gridReference(it.latitude, it.longitude) }
        val status = StatusSnapshot(
            label = label,
            currentGridReference = current,
            indicatedGridReference = indicated,
            distanceToCentreText = distanceToCentreText(currentLocation, indicatedCoordinate, distanceText),
            gpsAccuracyText = gpsAccuracyText(currentLocation, distanceText),
        )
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
                currentGridReference = status.currentGridReference,
                indicatedGridReference = status.indicatedGridReference,
                distanceToCentreText = status.distanceToCentreText,
                gpsAccuracyText = status.gpsAccuracyText,
            ),
        )
    }

    private data class StatusSnapshot(
        val label: TextView,
        val currentGridReference: String?,
        val indicatedGridReference: String?,
        val distanceToCentreText: String?,
        val gpsAccuracyText: String?,
    )
}
