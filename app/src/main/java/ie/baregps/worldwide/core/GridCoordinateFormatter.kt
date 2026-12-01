package ie.baregps.worldwide.core

import java.util.Locale
import kotlin.math.*

enum class GridCoordinateSystem(val raw: String, val title: String) {
    IrishGrid("irishGrid", "Irish Grid"),
    BritishNationalGrid("britishNationalGrid", "British National Grid"),
    Itm("itm", "ITM"),
    LatitudeLongitude("latitudeLongitude", "Lat/Long"),
    Utm("utm", "UTM"),
    Mgrs("mgrs", "MGRS");

    companion object {
        fun fromRaw(raw: String?): GridCoordinateSystem? = entries.firstOrNull { it.raw == raw }
    }
}

enum class GridCoordinateUsageArea { Ireland, Britain, Elsewhere }

data class GridCoordinateContext(
    val usageArea: GridCoordinateUsageArea,
    val validSystems: List<GridCoordinateSystem>,
    val preferredSystem: GridCoordinateSystem,
)

data class ParsedGridCoordinateInput(val displayString: String, val coordinate: GeoPoint)

object GridCoordinateFormatter {
    private const val BANDS = "CDEFGHJKLMNPQRSTUVWX"
    private val columnSets = listOf("ABCDEFGH", "JKLMNPQR", "STUVWXYZ")
    private val rowSets = listOf("ABCDEFGHJKLMNPQRSTUV", "FGHJKLMNPQRSTUVABCDE")

    fun usageArea(coordinate: GeoPoint): GridCoordinateUsageArea = when {
        coordinate.latitude in 51.2..55.9 && coordinate.longitude in -10.9..-5.1 -> GridCoordinateUsageArea.Ireland
        coordinate.latitude in 49.0..61.1 && coordinate.longitude in -8.8..2.1 -> GridCoordinateUsageArea.Britain
        else -> GridCoordinateUsageArea.Elsewhere
    }

    fun usageContext(coordinate: GeoPoint): GridCoordinateContext = when (usageArea(coordinate)) {
        GridCoordinateUsageArea.Ireland -> GridCoordinateContext(
            GridCoordinateUsageArea.Ireland,
            listOf(GridCoordinateSystem.IrishGrid, GridCoordinateSystem.Itm, GridCoordinateSystem.LatitudeLongitude, GridCoordinateSystem.Mgrs, GridCoordinateSystem.Utm),
            GridCoordinateSystem.IrishGrid,
        )
        GridCoordinateUsageArea.Britain -> GridCoordinateContext(
            GridCoordinateUsageArea.Britain,
            listOf(GridCoordinateSystem.BritishNationalGrid, GridCoordinateSystem.LatitudeLongitude, GridCoordinateSystem.Mgrs, GridCoordinateSystem.Utm),
            GridCoordinateSystem.BritishNationalGrid,
        )
        GridCoordinateUsageArea.Elsewhere -> GridCoordinateContext(
            GridCoordinateUsageArea.Elsewhere,
            listOf(GridCoordinateSystem.LatitudeLongitude, GridCoordinateSystem.Mgrs, GridCoordinateSystem.Utm),
            GridCoordinateSystem.LatitudeLongitude,
        )
    }

    fun format(coordinate: GeoPoint, system: GridCoordinateSystem): String? {
        if (!valid(coordinate)) return null
        return when (system) {
            GridCoordinateSystem.IrishGrid -> IrishGrid.referenceForCoordinate(coordinate.latitude, coordinate.longitude)
            GridCoordinateSystem.BritishNationalGrid -> britishProjection(coordinate)?.let(::britishReference)
            GridCoordinateSystem.Itm -> transverseMercator(
                Math.toRadians(coordinate.latitude), Math.toRadians(coordinate.longitude),
                6378137.0, 6356752.314140356, 0.99982, 53.5, -8.0, 750_000.0, 600_000.0,
            ).let { "ITM %.0f %.0f".format(Locale.US, it.first, it.second) }
            GridCoordinateSystem.LatitudeLongitude -> "%.5f, %.5f".format(Locale.US, coordinate.latitude, coordinate.longitude)
            GridCoordinateSystem.Utm -> utm(coordinate)?.let { "%02d%s %.0f %.0f".format(Locale.US, it.zone, it.band, it.easting, it.northing) }
            GridCoordinateSystem.Mgrs -> utm(coordinate)?.let { value ->
                mgrsSquare(value.zone, value.easting, value.northing)?.let { square ->
                    "%02d%s %s %05d %05d".format(
                        Locale.US, value.zone, value.band, square,
                        floor(value.easting).toInt() % 100_000,
                        floor(value.northing).toInt() % 100_000,
                    )
                }
            }
        }
    }

    fun parse(input: String, system: GridCoordinateSystem): ParsedGridCoordinateInput? = when (system) {
        GridCoordinateSystem.IrishGrid -> IrishGrid.coordinateForReference(input)?.let {
            ParsedGridCoordinateInput(IrishGrid.referenceForCoordinate(it.latitude, it.longitude) ?: input.trim().uppercase(), it)
        }
        GridCoordinateSystem.BritishNationalGrid -> parseBritishReference(input)?.let { parsed ->
            britishCoordinate(parsed.first, parsed.second)?.let { coordinate ->
                ParsedGridCoordinateInput(britishReference(parsed) ?: input.trim().uppercase(), coordinate)
            }
        }
        GridCoordinateSystem.Itm -> parseItm(input)?.let { parsed ->
            inverseTransverseMercator(parsed.first, parsed.second, 6378137.0, 6356752.314140356, 0.99982, 53.5, -8.0, 750_000.0, 600_000.0)?.let {
                ParsedGridCoordinateInput("ITM %.0f %.0f".format(Locale.US, parsed.first, parsed.second), GeoPoint(Math.toDegrees(it.first), Math.toDegrees(it.second)))
            }
        }
        GridCoordinateSystem.LatitudeLongitude -> parseLatLong(input)?.let {
            ParsedGridCoordinateInput("%.5f, %.5f".format(Locale.US, it.latitude, it.longitude), it)
        }
        GridCoordinateSystem.Utm -> parseUtm(input)?.let { parsed ->
            fromUtm(parsed.zone, parsed.north, parsed.easting, parsed.northing)?.let { coordinate ->
                val band = parsed.band ?: latitudeBand(coordinate.latitude)
                ParsedGridCoordinateInput("%02d%s %.0f %.0f".format(Locale.US, parsed.zone, band, parsed.easting, parsed.northing), coordinate)
            }
        }
        GridCoordinateSystem.Mgrs -> parseMgrs(input)?.let { parsed ->
            fromUtm(parsed.zone, parsed.north, parsed.easting, parsed.northing)?.let { coordinate ->
                ParsedGridCoordinateInput(
                    "%02d%s %s %05d %05d".format(Locale.US, parsed.zone, parsed.band, parsed.square, parsed.easting.roundToInt() % 100_000, parsed.northing.roundToInt() % 100_000),
                    coordinate,
                )
            }
        }
    }?.takeIf { valid(it.coordinate) }

    private fun valid(point: GeoPoint) = point.latitude.isFinite() && point.longitude.isFinite() && point.latitude in -90.0..90.0 && point.longitude in -180.0..180.0

    private fun parseLatLong(input: String): GeoPoint? {
        val parts = input.replace(',', ' ').trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (parts.size != 2) return null
        val lat = parts[0].toDoubleOrNull() ?: return null
        val lon = parts[1].toDoubleOrNull() ?: return null
        return GeoPoint(lat, lon).takeIf(::valid)
    }

    private fun parseItm(input: String): Pair<Double, Double>? {
        val parts = input.uppercase(Locale.US).replace("ITM", "").replace(',', ' ').trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (parts.size != 2) return null
        val e = parts[0].toDoubleOrNull()?.takeIf(Double::isFinite) ?: return null
        val n = parts[1].toDoubleOrNull()?.takeIf(Double::isFinite) ?: return null
        return (e to n).takeIf { e in 0.0..1_000_000.0 && n in 0.0..1_500_000.0 }
    }

    private fun britishProjection(point: GeoPoint): Pair<Double, Double>? {
        val local = wgs84ToLocal(point, 6377563.396, 6356256.909, -446.448, 125.157, -542.060, 20.4894e-6, -0.1502, -0.2470, -0.8421) ?: return null
        return transverseMercator(local.first, local.second, 6377563.396, 6356256.909, 0.9996012717, 49.0, -2.0, -100_000.0, 400_000.0)
    }

    private fun britishCoordinate(easting: Double, northing: Double): GeoPoint? {
        val local = inverseTransverseMercator(easting, northing, 6377563.396, 6356256.909, 0.9996012717, 49.0, -2.0, -100_000.0, 400_000.0) ?: return null
        return localToWgs84(local.first, local.second, 6377563.396, 6356256.909, 446.448, -125.157, 542.060, -20.4894e-6, 0.1502, 0.2470, 0.8421)
    }

    private fun britishReference(projected: Pair<Double, Double>): String? {
        val e = projected.first.roundToInt()
        val n = projected.second.roundToInt()
        if (e < 0 || n < 0) return null
        val e100k = e / 100_000
        val n100k = n / 100_000
        if (e100k !in 0..6 || n100k !in 0..12) return null
        val first = gridLetter(((19 - n100k) - ((19 - n100k) % 5)) / 5 * 5 + ((e100k + 10) / 5)) ?: return null
        val second = gridLetter(((19 - n100k) * 5 % 25) + (e100k % 5)) ?: return null
        return "%c%c %05d %05d".format(Locale.US, first, second, e % 100_000, n % 100_000)
    }

    private fun parseBritishReference(input: String): Pair<Double, Double>? {
        val cleaned = input.uppercase(Locale.US).filter { it.isLetterOrDigit() }
        if (cleaned.length < 4) return null
        val first = gridValue(cleaned[0]) ?: return null
        val second = gridValue(cleaned[1]) ?: return null
        val digits = cleaned.drop(2)
        if (digits.length !in 2..10 || digits.length % 2 != 0 || digits.any { !it.isDigit() }) return null
        val e100k = ((first - 2) % 5) * 5 + (second % 5)
        val n100k = (19 - (first / 5) * 5) - (second / 5)
        if (e100k < 0 || n100k < 0) return null
        val half = digits.length / 2
        val scale = 10.0.pow(5 - half)
        return (e100k * 100_000 + digits.take(half).toInt() * scale) to (n100k * 100_000 + digits.drop(half).toInt() * scale)
    }

    private fun gridLetter(value: Int): Char? = if (value in 0..24) ('A'.code + value + if (value >= 8) 1 else 0).toChar() else null
    private fun gridValue(letter: Char): Int? {
        if (letter !in 'A'..'Z' || letter == 'I') return null
        var value = letter.code - 'A'.code
        if (value > 7) value--
        return value.takeIf { it in 0..24 }
    }

    private data class Utm(val zone: Int, val band: String, val easting: Double, val northing: Double)
    private data class ParsedUtm(val zone: Int, val band: String?, val north: Boolean, val easting: Double, val northing: Double)
    private data class ParsedMgrs(val zone: Int, val band: String, val square: String, val north: Boolean, val easting: Double, val northing: Double)

    private fun utm(point: GeoPoint): Utm? {
        val lat = point.latitude
        val lon = point.longitude
        if (lat !in -80.0..84.0) return null
        val zone = zoneNumber(lat, lon)
        val origin = (zone - 1) * 6 - 177.0
        val a = 6378137.0
        val ecc = 0.00669438
        val k0 = 0.9996
        val latRad = Math.toRadians(lat)
        val lonRad = Math.toRadians(lon)
        val originRad = Math.toRadians(origin)
        val prime = ecc / (1 - ecc)
        val n = a / sqrt(1 - ecc * sin(latRad).pow(2))
        val t = tan(latRad).pow(2)
        val c = prime * cos(latRad).pow(2)
        val term = cos(latRad) * (lonRad - originRad)
        val m = a * ((1 - ecc / 4 - 3 * ecc.pow(2) / 64 - 5 * ecc.pow(3) / 256) * latRad - (3 * ecc / 8 + 3 * ecc.pow(2) / 32 + 45 * ecc.pow(3) / 1024) * sin(2 * latRad) + (15 * ecc.pow(2) / 256 + 45 * ecc.pow(3) / 1024) * sin(4 * latRad) - 35 * ecc.pow(3) / 3072 * sin(6 * latRad))
        val easting = k0 * n * (term + (1 - t + c) * term.pow(3) / 6 + (5 - 18 * t + t * t + 72 * c - 58 * prime) * term.pow(5) / 120) + 500_000
        var northing = k0 * (m + n * tan(latRad) * (term.pow(2) / 2 + (5 - t + 9 * c + 4 * c * c) * term.pow(4) / 24 + (61 - 58 * t + t * t + 600 * c - 330 * prime) * term.pow(6) / 720))
        if (lat < 0) northing += 10_000_000
        return Utm(zone, latitudeBand(lat), easting, northing)
    }

    private fun fromUtm(zone: Int, north: Boolean, easting: Double, northing: Double): GeoPoint? {
        val a = 6378137.0
        val ecc = 0.00669438
        val k0 = 0.9996
        val prime = ecc / (1 - ecc)
        val x = easting - 500_000
        val y = if (north) northing else northing - 10_000_000
        val origin = (zone - 1) * 6 - 177.0
        val m = y / k0
        val mu = m / (a * (1 - ecc / 4 - 3 * ecc.pow(2) / 64 - 5 * ecc.pow(3) / 256))
        val e1 = (1 - sqrt(1 - ecc)) / (1 + sqrt(1 - ecc))
        val phi = mu + (3 * e1 / 2 - 27 * e1.pow(3) / 32) * sin(2 * mu) + (21 * e1.pow(2) / 16 - 55 * e1.pow(4) / 32) * sin(4 * mu) + 151 * e1.pow(3) / 96 * sin(6 * mu) + 1097 * e1.pow(4) / 512 * sin(8 * mu)
        val n1 = a / sqrt(1 - ecc * sin(phi).pow(2))
        val t1 = tan(phi).pow(2)
        val c1 = prime * cos(phi).pow(2)
        val r1 = a * (1 - ecc) / (1 - ecc * sin(phi).pow(2)).pow(1.5)
        val d = x / (n1 * k0)
        val lat = phi - n1 * tan(phi) / r1 * (d.pow(2) / 2 - (5 + 3 * t1 + 10 * c1 - 4 * c1 * c1 - 9 * prime) * d.pow(4) / 24 + (61 + 90 * t1 + 298 * c1 + 45 * t1 * t1 - 252 * prime - 3 * c1 * c1) * d.pow(6) / 720)
        val lon = (d - (1 + 2 * t1 + c1) * d.pow(3) / 6 + (5 - 2 * c1 + 28 * t1 - 3 * c1 * c1 + 8 * prime + 24 * t1 * t1) * d.pow(5) / 120) / cos(phi)
        return GeoPoint(Math.toDegrees(lat), origin + Math.toDegrees(lon)).takeIf(::valid)
    }

    private fun zoneNumber(lat: Double, lon: Double): Int {
        if (lat in 56.0..<64.0 && lon in 3.0..<12.0) return 32
        if (lat in 72.0..<84.0) return when (lon) { in 0.0..<9.0 -> 31; in 9.0..<21.0 -> 33; in 21.0..<33.0 -> 35; in 33.0..<42.0 -> 37; else -> floor((lon + 180) / 6).toInt() + 1 }
        return floor((lon + 180) / 6).toInt() + 1
    }

    private fun latitudeBand(lat: Double): String = BANDS[floor((lat + 80) / 8).toInt().coerceIn(BANDS.indices)].toString()

    private fun parseUtm(input: String): ParsedUtm? {
        val parts = input.uppercase(Locale.US).replace(',', ' ').trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (parts.size != 3) return null
        val match = Regex("^(\\d{1,2})([C-HJ-NP-X]?)$").matchEntire(parts[0]) ?: return null
        val zone = match.groupValues[1].toInt().takeIf { it in 1..60 } ?: return null
        val band = match.groupValues[2].ifBlank { null }
        val e = parts[1].toDoubleOrNull()?.takeIf(Double::isFinite) ?: return null
        val n = parts[2].toDoubleOrNull()?.takeIf(Double::isFinite) ?: return null
        if (e !in 100_000.0..<1_000_000.0 || n !in 0.0..10_000_000.0) return null
        return ParsedUtm(zone, band, band == null || band >= "N", e, n)
    }

    private fun mgrsSquare(zone: Int, easting: Double, northing: Double): String? {
        val columns = columnSets[(zone - 1) % 3]
        val rows = rowSets[(zone - 1) % 2]
        val column = (floor(easting / 100_000).toInt().coerceIn(1, 8) - 1)
        val row = floor(northing / 100_000).toInt().mod(20)
        return "${columns[column]}${rows[row]}"
    }

    private fun parseMgrs(input: String): ParsedMgrs? {
        val cleaned = input.uppercase(Locale.US).filter { !it.isWhitespace() && it != ',' }
        val match = Regex("^(\\d{1,2})([C-HJ-NP-X])([A-HJ-NP-Z]{2})(\\d{0,10})$").matchEntire(cleaned) ?: return null
        val zone = match.groupValues[1].toInt().takeIf { it in 1..60 } ?: return null
        val band = match.groupValues[2]
        val square = match.groupValues[3]
        val digits = match.groupValues[4]
        if (digits.length % 2 != 0) return null
        val columns = columnSets[(zone - 1) % 3]
        val rows = rowSets[(zone - 1) % 2]
        val column = columns.indexOf(square[0]).takeIf { it >= 0 } ?: return null
        val row = rows.indexOf(square[1]).takeIf { it >= 0 } ?: return null
        val half = digits.length / 2
        val scale = 10.0.pow(5 - half)
        val e = (column + 1) * 100_000.0 + (digits.take(half).toIntOrNull() ?: 0) * scale
        var n = row * 100_000.0 + (digits.drop(half).toIntOrNull() ?: 0) * scale
        val minimum = minimumNorthing(band)
        while (n < minimum) n += 2_000_000
        return ParsedMgrs(zone, band, square, band >= "N", e, n)
    }

    private fun minimumNorthing(band: String): Double {
        val latitude = mapOf("C" to -80.0, "D" to -72.0, "E" to -64.0, "F" to -56.0, "G" to -48.0, "H" to -40.0, "J" to -32.0, "K" to -24.0, "L" to -16.0, "M" to -8.0, "N" to 0.0, "P" to 8.0, "Q" to 16.0, "R" to 24.0, "S" to 32.0, "T" to 40.0, "U" to 48.0, "V" to 56.0, "W" to 64.0, "X" to 72.0)[band] ?: return 0.0
        return utm(GeoPoint(latitude, 3.0))?.northing ?: 0.0
    }

    private fun wgs84ToLocal(point: GeoPoint, localA: Double, localB: Double, tx: Double, ty: Double, tz: Double, scale: Double, rxSec: Double, rySec: Double, rzSec: Double): Pair<Double, Double>? {
        val a = 6378137.0; val b = 6356752.3141; val e2 = 1 - b * b / (a * a)
        val lat = Math.toRadians(point.latitude); val lon = Math.toRadians(point.longitude)
        val nu = a / sqrt(1 - e2 * sin(lat).pow(2))
        val x = nu * cos(lat) * cos(lon); val y = nu * cos(lat) * sin(lon); val z = nu * (1 - e2) * sin(lat)
        val r = doubleArrayOf(Math.toRadians(rxSec / 3600), Math.toRadians(rySec / 3600), Math.toRadians(rzSec / 3600))
        val x2 = tx + (1 + scale) * x - r[2] * y + r[1] * z
        val y2 = ty + r[2] * x + (1 + scale) * y - r[0] * z
        val z2 = tz - r[1] * x + r[0] * y + (1 + scale) * z
        return cartesianToRadians(x2, y2, z2, localA, localB)
    }

    private fun localToWgs84(lat: Double, lon: Double, a: Double, b: Double, tx: Double, ty: Double, tz: Double, scale: Double, rxSec: Double, rySec: Double, rzSec: Double): GeoPoint? {
        val e2 = 1 - b * b / (a * a); val nu = a / sqrt(1 - e2 * sin(lat).pow(2))
        val x = nu * cos(lat) * cos(lon); val y = nu * cos(lat) * sin(lon); val z = nu * (1 - e2) * sin(lat)
        val rx = Math.toRadians(rxSec / 3600); val ry = Math.toRadians(rySec / 3600); val rz = Math.toRadians(rzSec / 3600)
        val radians = cartesianToRadians(tx + (1 + scale) * x - rz * y + ry * z, ty + rz * x + (1 + scale) * y - rx * z, tz - ry * x + rx * y + (1 + scale) * z, 6378137.0, 6356752.3141) ?: return null
        return GeoPoint(Math.toDegrees(radians.first), Math.toDegrees(radians.second))
    }

    private fun cartesianToRadians(x: Double, y: Double, z: Double, a: Double, b: Double): Pair<Double, Double>? {
        val e2 = 1 - b * b / (a * a); val p = hypot(x, y); if (p <= 0) return null
        var lat = atan2(z, p * (1 - e2)); var previous: Double
        do { previous = lat; val nu = a / sqrt(1 - e2 * sin(lat).pow(2)); lat = atan2(z + e2 * nu * sin(lat), p) } while (abs(lat - previous) > 1e-12)
        return lat to atan2(y, x)
    }

    private fun transverseMercator(lat: Double, lon: Double, a: Double, b: Double, f0: Double, lat0Deg: Double, lon0Deg: Double, n0: Double, e0: Double): Pair<Double, Double> {
        val e2 = 1 - b * b / (a * a); val lat0 = Math.toRadians(lat0Deg); val lon0 = Math.toRadians(lon0Deg); val n = (a - b) / (a + b)
        val sinLat = sin(lat); val cosLat = cos(lat); val tanLat = tan(lat)
        val nu = a * f0 / sqrt(1 - e2 * sinLat * sinLat); val rho = a * f0 * (1 - e2) / (1 - e2 * sinLat * sinLat).pow(1.5); val eta2 = nu / rho - 1
        val m = b * f0 * ((1 + n + 1.25 * n * n + 1.25 * n.pow(3)) * (lat - lat0) - (3 * n + 3 * n * n + 2.625 * n.pow(3)) * sin(lat - lat0) * cos(lat + lat0) + (1.875 * n * n + 1.875 * n.pow(3)) * sin(2 * (lat - lat0)) * cos(2 * (lat + lat0)) - 35.0 / 24.0 * n.pow(3) * sin(3 * (lat - lat0)) * cos(3 * (lat + lat0)))
        val d = lon - lon0
        val north = m + n0 + nu / 2 * sinLat * cosLat * d.pow(2) + nu / 24 * sinLat * cosLat.pow(3) * (5 - tanLat * tanLat + 9 * eta2) * d.pow(4) + nu / 720 * sinLat * cosLat.pow(5) * (61 - 58 * tanLat * tanLat + tanLat.pow(4)) * d.pow(6)
        val east = e0 + nu * cosLat * d + nu / 6 * cosLat.pow(3) * (nu / rho - tanLat * tanLat) * d.pow(3) + nu / 120 * cosLat.pow(5) * (5 - 18 * tanLat * tanLat + tanLat.pow(4) + 14 * eta2 - 58 * tanLat * tanLat * eta2) * d.pow(5)
        return east to north
    }

    private fun inverseTransverseMercator(e: Double, north: Double, a: Double, b: Double, f0: Double, lat0Deg: Double, lon0Deg: Double, n0: Double, e0: Double): Pair<Double, Double>? {
        val e2 = 1 - b * b / (a * a); val lat0 = Math.toRadians(lat0Deg); val lon0 = Math.toRadians(lon0Deg); val n = (a - b) / (a + b)
        var lat = lat0; var m = 0.0; var iterations = 0
        do { if (++iterations > 32) return null; lat += (north - n0 - m) / (a * f0); m = b * f0 * ((1 + n + 1.25 * n * n + 1.25 * n.pow(3)) * (lat - lat0) - (3 * n + 3 * n * n + 2.625 * n.pow(3)) * sin(lat - lat0) * cos(lat + lat0) + (1.875 * n * n + 1.875 * n.pow(3)) * sin(2 * (lat - lat0)) * cos(2 * (lat + lat0)) - 35.0 / 24.0 * n.pow(3) * sin(3 * (lat - lat0)) * cos(3 * (lat + lat0))) } while (abs(north - n0 - m) >= 0.00001)
        val sinLat = sin(lat); val cosLat = cos(lat); val tanLat = tan(lat); val nu = a * f0 / sqrt(1 - e2 * sinLat * sinLat); val rho = a * f0 * (1 - e2) / (1 - e2 * sinLat * sinLat).pow(1.5); val eta2 = nu / rho - 1; val d = e - e0
        val outLat = lat - tanLat / (2 * rho * nu) * d.pow(2) + tanLat / (24 * rho * nu.pow(3)) * (5 + 3 * tanLat.pow(2) + eta2 - 9 * tanLat.pow(2) * eta2) * d.pow(4) - tanLat / (720 * rho * nu.pow(5)) * (61 + 90 * tanLat.pow(2) + 45 * tanLat.pow(4)) * d.pow(6)
        val outLon = lon0 + d / (cosLat * nu) - (nu / rho + 2 * tanLat.pow(2)) * d.pow(3) / (6 * cosLat * nu.pow(3)) + (5 + 28 * tanLat.pow(2) + 24 * tanLat.pow(4)) * d.pow(5) / (120 * cosLat * nu.pow(5)) - (61 + 662 * tanLat.pow(2) + 1320 * tanLat.pow(4) + 720 * tanLat.pow(6)) * d.pow(7) / (5040 * cosLat * nu.pow(7))
        return outLat to outLon
    }
}
