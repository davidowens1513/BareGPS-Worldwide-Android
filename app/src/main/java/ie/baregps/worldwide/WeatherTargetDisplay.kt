package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters
import ie.baregps.worldwide.data.Peak
import java.util.Locale

object WeatherTargetDisplay {
    private const val NEAREST_PEAK_MAXIMUM_DISTANCE_METERS = 15_000.0

    fun titleForCenter(center: GeoPoint, peaks: List<Peak>, gridReference: String?): String {
        val nearestPeak = peaks.minByOrNull { peak ->
            distanceMeters(center, GeoPoint(peak.latitude, peak.longitude))
        }
        val nearestPeakDistance = nearestPeak?.let { peak ->
            distanceMeters(center, GeoPoint(peak.latitude, peak.longitude))
        }
        return nearestPeak
            ?.takeIf { nearestPeakDistance != null && nearestPeakDistance < NEAREST_PEAK_MAXIMUM_DISTANCE_METERS }
            ?.name
            ?: gridReference?.takeIf { it.isNotBlank() && it != "n/a" }
            ?: "%.5f, %.5f".format(Locale.getDefault(), center.latitude, center.longitude)
    }
}
