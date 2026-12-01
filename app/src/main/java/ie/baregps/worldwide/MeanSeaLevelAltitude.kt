package ie.baregps.worldwide

import android.location.Location
import androidx.core.location.LocationCompat
import kotlin.math.floor

object MeanSeaLevelAltitude {
    fun altitudeMeters(location: Location): Double? {
        if (LocationCompat.hasMslAltitude(location)) {
            return LocationCompat.getMslAltitudeMeters(location)
        }
        if (!location.hasAltitude()) return null
        val geoidHeight = Egm96IrelandGeoid.heightMeters(location.latitude, location.longitude) ?: return null
        return location.altitude - geoidHeight
    }

    fun locationWithMslAltitude(location: Location): Location =
        Location(location).apply {
            val mslAltitude = altitudeMeters(location)
            if (mslAltitude == null) {
                removeAltitude()
            } else {
                altitude = mslAltitude
                LocationCompat.setMslAltitudeMeters(this, mslAltitude)
            }
        }
}

object Egm96IrelandGeoid {
    private const val MIN_LATITUDE = 50.0
    private const val MAX_LATITUDE = 56.0
    private const val MIN_LONGITUDE = -11.0
    private const val MAX_LONGITUDE = -5.0

    private val latitudes = doubleArrayOf(50.0, 51.0, 52.0, 53.0, 54.0, 55.0, 56.0)
    private val longitudes = doubleArrayOf(-11.0, -10.0, -9.0, -8.0, -7.0, -6.0, -5.0)

    private val geoidHeights = arrayOf(
        doubleArrayOf(59.09, 58.39, 57.56, 56.09, 54.92, 53.82, 52.94),
        doubleArrayOf(59.55, 59.03, 57.78, 56.14, 54.80, 54.47, 53.96),
        doubleArrayOf(59.41, 58.36, 57.75, 56.48, 55.73, 54.52, 54.03),
        doubleArrayOf(59.95, 58.55, 57.53, 56.87, 55.88, 55.76, 54.59),
        doubleArrayOf(59.36, 58.75, 58.24, 57.52, 56.89, 56.26, 55.26),
        doubleArrayOf(56.14, 57.91, 58.39, 57.59, 57.23, 55.77, 55.09),
        doubleArrayOf(55.78, 56.81, 57.78, 58.14, 57.12, 55.81, 55.04),
    )

    fun heightMeters(latitude: Double, longitude: Double): Double? {
        if (latitude !in MIN_LATITUDE..MAX_LATITUDE || longitude !in MIN_LONGITUDE..MAX_LONGITUDE) return null
        val latIndex = lowerIndex(latitude, latitudes)
        val lonIndex = lowerIndex(longitude, longitudes)
        val latFraction = fraction(latitude, latitudes[latIndex], latitudes[latIndex + 1])
        val lonFraction = fraction(longitude, longitudes[lonIndex], longitudes[lonIndex + 1])
        val southwest = geoidHeights[latIndex][lonIndex]
        val southeast = geoidHeights[latIndex][lonIndex + 1]
        val northwest = geoidHeights[latIndex + 1][lonIndex]
        val northeast = geoidHeights[latIndex + 1][lonIndex + 1]
        val south = interpolate(southwest, southeast, lonFraction)
        val north = interpolate(northwest, northeast, lonFraction)
        return interpolate(south, north, latFraction)
    }

    private fun lowerIndex(value: Double, values: DoubleArray): Int =
        floor(value - values.first()).toInt().coerceIn(0, values.lastIndex - 1)

    private fun fraction(value: Double, lower: Double, upper: Double): Double =
        if (upper == lower) 0.0 else (value - lower) / (upper - lower)

    private fun interpolate(start: Double, end: Double, fraction: Double): Double =
        start + (end - start) * fraction
}
