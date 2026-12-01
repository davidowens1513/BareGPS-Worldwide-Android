package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.bearingDegrees
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview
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

    fun prominence(prominenceMeters: Double): String =
        "%.1f m".format(Locale.US, prominenceMeters)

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

    fun routeMetrics(trail: TrailOverview): String =
        listOfNotNull(
            trail.lengthMeters?.let(::distance)?.replace(" ", ""),
            trail.ascentMeters?.let { "${elevation(it).replace(" ", "")}↑" }
        ).ifEmpty { listOf("Route") }.joinToString(", ")

    fun routeDetail(trail: TrailOverview): String {
        val routeState = when {
            trail.startLatitude != null && trail.startLongitude != null && trail.finishLatitude != null && trail.finishLongitude != null -> "mapped start/finish"
            trail.coordinateSegments.isNotEmpty() -> "mapped route"
            else -> "route"
        }
        return listOf(placeDataSourceName(trail.provider), routeMetrics(trail), routeState)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }

    fun startPlaceData(start: StartPlace, hasNearbyHills: Boolean): String {
        val parts = mutableListOf("Location: ${placeDataSourceName(start.provider)}")
        if (start.provider == StartPlaceProvider.Coillte || start.provider == StartPlaceProvider.SportIreland || start.provider == StartPlaceProvider.Outscape) {
            parts += "Walk: ${placeDataSourceName(start.provider)}"
        }
        if (hasNearbyHills) parts += "Hills: MountainViews.ie"
        return "Data: ${parts.joinToString(" - ")}"
    }

    fun placeDataSourceName(provider: StartPlaceProvider): String = when (provider) {
        StartPlaceProvider.MountainViews -> "MountainViews.ie"
        StartPlaceProvider.SportIreland -> "Sport Ireland"
        StartPlaceProvider.Coillte -> "Coillte"
        StartPlaceProvider.Outscape -> "Outscape NI"
        StartPlaceProvider.Unknown -> "Not supplied"
    }

    fun alternateHillNameForDisplay(peak: Peak): String? {
        val alternate = peak.alternateHillName.trim()
        if (alternate.isBlank()) return null
        val normalizedTitle = duplicateNameComparisonText(peak.name)
        val normalizedAlternate = duplicateNameComparisonText(alternate)
        if (normalizedAlternate.isBlank() || normalizedTitle.contains(normalizedAlternate)) return null
        return alternate
    }

    fun duplicateNameComparisonText(text: String): String =
        text.lowercase(Locale.US).filter { it.isLetterOrDigit() }

    fun classificationTitle(code: String): String = when (code) {
        "MA" -> "Marilyn"
        "F" -> "Furth"
        "HU" -> "Hump"
        "TU" -> "TuMP"
        "HEW" -> "Hewitt"
        "A" -> "Arderin"
        "AB" -> "Arderin Beg"
        "BIN" -> "Binnion"
        "VL" -> "Vandeleur-Lynam"
        "P500" -> "P500"
        "P600" -> "P600"
        "HH" -> "Highest Hundred"
        "L100" -> "Nearest 100"
        "RHP" -> "Range Highpoint"
        "PT50_CONNACHT" -> "Connacht Top 50"
        "PT50_LEINSTER" -> "Leinster Top 50"
        "PT50_MUNSTER" -> "Munster Top 50"
        "PT50_ULSTER" -> "Ulster Top 50"
        "COH" -> "County Highpoint"
        "OTHER" -> "Other"
        "5" -> "Dodd (500-599m)"
        "4" -> "Carn"
        else -> code
    }
}
