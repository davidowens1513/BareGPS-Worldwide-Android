package ie.baregps.worldwide.core

import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object IrishGrid {
    private const val LETTERS = "ABCDEFGHJKLMNOPQRSTUVWXYZ"

    fun referenceForCoordinate(latitude: Double, longitude: Double): String? {
        if (latitude !in 51.2..55.9 || longitude !in -10.9..-5.1) return null
        val projected = eastingNorthing(latitude, longitude) ?: return null
        return referenceForEastingNorthing(projected.first, projected.second)
    }

    fun referenceForEastingNorthing(easting: Double?, northing: Double?): String {
        if (easting == null || northing == null) return "n/a"
        if (easting < 0.0 || northing < 0.0) return "n/a"
        val e100k = floor(easting / 100_000.0).toInt()
        val n100k = floor(northing / 100_000.0).toInt()
        if (e100k !in 0..4 || n100k !in 0..4) return "n/a"
        val squareIndex = (4 - n100k) * 5 + e100k
        if (squareIndex !in LETTERS.indices) return "n/a"
        val eRemainder = easting.roundToInt() % 100_000
        val nRemainder = northing.roundToInt() % 100_000
        return "%c %05d %05d".format(Locale.US, LETTERS[squareIndex], eRemainder, nRemainder)
    }

    fun coordinateForReference(raw: String): GeoPoint? {
        val compact = raw.trim().uppercase(Locale.US).replace(Regex("[,\\s]+"), "")
        if (compact.length < 3) return null
        val squareIndex = LETTERS.indexOf(compact.first())
        if (squareIndex < 0) return null
        val digits = compact.drop(1)
        if (digits.isEmpty() || digits.any { !it.isDigit() } || digits.length % 2 != 0) return null
        val precision = digits.length / 2
        if (precision !in 1..5) return null
        val e100k = squareIndex % 5
        val n100k = 4 - (squareIndex / 5)
        val scale = 10.0.pow(5 - precision)
        val easting = e100k * 100_000.0 + digits.take(precision).toDouble() * scale
        val northing = n100k * 100_000.0 + digits.drop(precision).toDouble() * scale
        return coordinateForEastingNorthing(easting, northing)
    }

    fun coordinateForEastingNorthing(easting: Double, northing: Double): GeoPoint? {
        var latitude = 53.5
        var longitude = -8.0
        repeat(8) {
            val projected = eastingNorthing(latitude, longitude) ?: return null
            val eError = easting - projected.first
            val nError = northing - projected.second
            latitude += nError / 111_320.0
            longitude += eError / (111_320.0 * cos(Math.toRadians(latitude)).coerceAtLeast(0.25))
        }
        return if (latitude in 51.0..56.2 && longitude in -11.2..-4.8) GeoPoint(latitude, longitude) else null
    }

    fun eastingNorthing(latitude: Double, longitude: Double): Pair<Double, Double>? {
        val a = 6378137.0
        val b = 6356752.3141
        val e2 = 1 - (b * b) / (a * a)
        val lat = Math.toRadians(latitude)
        val lon = Math.toRadians(longitude)
        val nu = a / sqrt(1 - e2 * sin(lat).pow(2))
        val x1 = nu * cos(lat) * cos(lon)
        val y1 = nu * cos(lat) * sin(lon)
        val z1 = (nu * (1 - e2)) * sin(lat)
        val tx = -482.5
        val ty = 130.6
        val tz = -564.6
        val scale = -8.15e-6
        val rx = Math.toRadians(1.042 / 3600.0)
        val ry = Math.toRadians(0.214 / 3600.0)
        val rz = Math.toRadians(0.631 / 3600.0)
        val x2 = tx + (1 + scale) * x1 + (-rz) * y1 + ry * z1
        val y2 = ty + rz * x1 + (1 + scale) * y1 + (-rx) * z1
        val z2 = tz + (-ry) * x1 + rx * y1 + (1 + scale) * z1
        val airyA = 6377340.189
        val airyB = 6356034.447
        val airyE2 = 1 - (airyB * airyB) / (airyA * airyA)
        val p = sqrt(x2 * x2 + y2 * y2)
        var lat2 = atan2(z2, p * (1 - airyE2))
        var previousLat = 0.0
        while (abs(lat2 - previousLat) > 1e-10) {
            previousLat = lat2
            val nu2 = airyA / sqrt(1 - airyE2 * sin(lat2).pow(2))
            lat2 = atan2(z2 + airyE2 * nu2 * sin(lat2), p)
        }
        val lon2 = atan2(y2, x2)
        return transverseMercatorProjection(lat2, lon2, airyA, airyB)
    }

    private fun transverseMercatorProjection(
        latitudeRadians: Double,
        longitudeRadians: Double,
        semiMajorAxis: Double,
        semiMinorAxis: Double,
    ): Pair<Double, Double> {
        val scaleFactor = 1.000035
        val falseNorthing = 250_000.0
        val falseEasting = 200_000.0
        val e2 = 1 - (semiMinorAxis * semiMinorAxis) / (semiMajorAxis * semiMajorAxis)
        val lat0 = Math.toRadians(53.5)
        val lon0 = Math.toRadians(-8.0)
        val n = (semiMajorAxis - semiMinorAxis) / (semiMajorAxis + semiMinorAxis)
        val sinLat = sin(latitudeRadians)
        val cosLat = cos(latitudeRadians)
        val tanLat = tan(latitudeRadians)
        val nu = semiMajorAxis * scaleFactor / sqrt(1 - e2 * sinLat * sinLat)
        val rho = semiMajorAxis * scaleFactor * (1 - e2) / (1 - e2 * sinLat * sinLat).pow(1.5)
        val eta2 = nu / rho - 1
        val meridionalArc = semiMinorAxis * scaleFactor * (
            (1 + n + 1.25 * n * n + 1.25 * n * n * n) * (latitudeRadians - lat0)
                - (3 * n + 3 * n * n + 2.625 * n * n * n) * sin(latitudeRadians - lat0) * cos(latitudeRadians + lat0)
                + (1.875 * n * n + 1.875 * n * n * n) * sin(2 * (latitudeRadians - lat0)) * cos(2 * (latitudeRadians + lat0))
                - (35.0 / 24.0) * n * n * n * sin(3 * (latitudeRadians - lat0)) * cos(3 * (latitudeRadians + lat0))
            )
        val dLon = longitudeRadians - lon0
        val northing = meridionalArc + falseNorthing +
            nu / 2 * sinLat * cosLat * dLon.pow(2) +
            nu / 24 * sinLat * cosLat.pow(3) * (5 - tanLat * tanLat + 9 * eta2) * dLon.pow(4) +
            nu / 720 * sinLat * cosLat.pow(5) * (61 - 58 * tanLat * tanLat + tanLat.pow(4)) * dLon.pow(6)
        val easting = falseEasting +
            nu * cosLat * dLon +
            nu / 6 * cosLat.pow(3) * (nu / rho - tanLat * tanLat) * dLon.pow(3) +
            nu / 120 * cosLat.pow(5) * (5 - 18 * tanLat * tanLat + tanLat.pow(4) + 14 * eta2 - 58 * tanLat * tanLat * eta2) * dLon.pow(5)
        return easting to northing
    }
}
