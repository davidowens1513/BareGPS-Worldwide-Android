package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.bearingDegrees
import ie.baregps.worldwide.core.distanceMeters
import kotlin.math.roundToInt

data class GoToNavigationPresentation(
    val distanceText: String,
    val bearingText: String,
    val headingText: String,
    val bearingDegrees: Double?,
    val headingDegrees: Double?,
    val targetRotationDegrees: Double,
    val northRotationDegrees: Double?,
)

object GoToNavigation {
    fun presentation(
        current: GeoPoint?,
        target: GoToTarget,
        headingDegrees: Double?,
        compassAvailable: Boolean = true,
        distanceFormatter: (Double) -> String,
    ): GoToNavigationPresentation {
        val targetPoint = GeoPoint(target.coordinate.latitude, target.coordinate.longitude)
        val bearing = current?.let { bearingDegrees(it, targetPoint) }
        val heading = headingDegrees?.let(::normalizedDegrees)
        val distance = current?.let { distanceMeters(it, targetPoint) }

        return GoToNavigationPresentation(
            distanceText = distance?.let(distanceFormatter) ?: "Waiting for GPS…",
            bearingText = when {
                bearing == null -> "Waiting..."
                else -> "${bearing.roundToInt()}°"
            },
            headingText = when {
                !compassAvailable -> "No Compass Detected"
                heading != null -> "${heading.roundToInt()}°"
                else -> "Waiting..."
            },
            bearingDegrees = bearing,
            headingDegrees = heading,
            targetRotationDegrees = when {
                bearing == null -> 0.0
                heading == null -> bearing
                else -> bearing - heading
            },
            northRotationDegrees = heading?.let { -it },
        )
    }

    fun normalizedDegrees(value: Double): Double =
        ((value % 360.0) + 360.0) % 360.0

    fun smoothedHeading(previous: Double?, next: Double, factor: Double = 0.18): Double {
        val normalizedNext = normalizedDegrees(next)
        val current = previous ?: return normalizedNext
        val difference = ((normalizedNext - current + 540.0) % 360.0) - 180.0
        return normalizedDegrees(current + difference * factor)
    }
}
