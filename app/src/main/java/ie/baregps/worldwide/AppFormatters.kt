package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.bearingDegrees
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt

object AppFormatters {
    fun duration(durationMillis: Long): String {
        val totalSeconds = (durationMillis / 1000).toInt()
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) "%02d:%02d".format(Locale.US, hours, minutes)
        else "%02d:%02d".format(Locale.US, minutes, seconds)
    }

    fun distance(distanceMeters: Double): String =
        if (distanceMeters >= 1000.0) "%.1f km".format(Locale.US, distanceMeters / 1000.0)
        else "%.0f m".format(Locale.US, distanceMeters)

    fun recordingAscent(ascentMeters: Double): String =
        if (ascentMeters >= 1000.0) "%.1f km".format(Locale.US, ascentMeters / 1000.0)
        else "%.0f m".format(Locale.US, ascentMeters)

    fun elevation(elevationMeters: Double): String =
        "%.0f m".format(Locale.US, elevationMeters)

    fun compactElevation(elevationMeters: Double): String =
        "${round(elevationMeters).toInt()}m"

    fun bearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): String {
        val bearing = bearingDegrees(GeoPoint(lat1, lon1), GeoPoint(lat2, lon2))
        return "%03d°".format(Locale.US, bearing.roundToInt())
    }

    fun scaleDistance(meters: Double): String =
        if (meters >= 1000.0) {
            val km = meters / 1000.0
            if (km >= 10.0 || km % 1.0 == 0.0) "%.0f km".format(Locale.US, km)
            else "%.1f km".format(Locale.US, km)
        } else {
            "%.0f m".format(Locale.US, meters)
        }

}
