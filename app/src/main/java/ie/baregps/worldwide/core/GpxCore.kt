package ie.baregps.worldwide.core

import org.w3c.dom.Element
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

data class GpxWaypoint(val name: String, val coordinate: GeoPoint)

data class GpxImportResult(
    val waypoints: List<GpxWaypoint>,
    val trackSegments: List<List<TrackPoint>>,
    val encounteredContent: Boolean,
)

object GpxCore {
    private val inputTimeFormats: List<SimpleDateFormat>
        get() = listOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
        )

    fun parse(xml: String): GpxImportResult {
        if (xml.contains(Regex("<!DOCTYPE", RegexOption.IGNORE_CASE))) {
            error("GPX files with DOCTYPE declarations are not supported.")
        }
        val document = DocumentBuilderFactory.newInstance()
            .apply {
                isNamespaceAware = false
                enableFeatureIfSupported("http://apache.org/xml/features/disallow-doctype-decl", true)
                enableFeatureIfSupported("http://xml.org/sax/features/external-general-entities", false)
                enableFeatureIfSupported("http://xml.org/sax/features/external-parameter-entities", false)
            }
            .newDocumentBuilder()
            .parse(InputSource(StringReader(xml)))

        val waypoints = document.getElementsByTagName("wpt").asElements().mapNotNull { element ->
            val coordinate = element.coordinate() ?: return@mapNotNull null
            GpxWaypoint(element.childText("name").ifBlank { "Waypoint" }, coordinate)
        }
        val trackSegments = buildList {
            document.getElementsByTagName("trkseg").asElements().forEach { segment ->
                segment.getElementsByTagName("trkpt").asElements()
                    .mapNotNull { it.trackPoint() }
                    .takeIf { it.size > 1 }
                    ?.let(::add)
            }
            document.getElementsByTagName("rte").asElements().forEach { route ->
                route.getElementsByTagName("rtept").asElements()
                    .mapNotNull { it.trackPoint() }
                    .takeIf { it.size > 1 }
                    ?.let(::add)
            }
        }
        val encountered = document.getElementsByTagName("wpt").length > 0 ||
            document.getElementsByTagName("trkseg").length > 0 ||
            document.getElementsByTagName("rte").length > 0
        return GpxImportResult(waypoints, trackSegments, encountered)
    }

    fun trackLocations(xml: String): List<TrackPoint> =
        parse(xml).trackSegments.flatten()

    fun writeTrack(name: String, points: List<TrackPoint>): String =
        writeTrackSegments(name, listOf(points))

    fun writeTrackSegments(name: String, segments: List<List<TrackPoint>>): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<gpx version="1.1" creator="BareGPS Worldwide Android" xmlns="http://www.topografix.com/GPX/1/1">""")
            appendLine("  <trk>")
            appendLine("    <name>${xmlEscape(name)}</name>")
            segments.filter { it.isNotEmpty() }.forEach { segment ->
                appendLine("    <trkseg>")
                segment.forEach { point ->
                    appendLine("""      <trkpt lat="${"%.8f".format(Locale.US, point.latitude)}" lon="${"%.8f".format(Locale.US, point.longitude)}">""")
                    point.altitudeMeters?.let { appendLine("        <ele>${"%.1f".format(Locale.US, it)}</ele>") }
                    appendLine("        <time>${isoFormat.format(java.util.Date(point.timeMillis.takeIf { it > 0L } ?: 0L))}</time>")
                    appendLine("      </trkpt>")
                }
                appendLine("    </trkseg>")
            }
            appendLine("  </trk>")
            appendLine("</gpx>")
        }
    }

    private fun Element.trackPoint(): TrackPoint? {
        val coordinate = coordinate() ?: return null
        return TrackPoint(
            latitude = coordinate.latitude,
            longitude = coordinate.longitude,
            altitudeMeters = childText("ele").toDoubleOrNull(),
            timeMillis = parseTime(childText("time")),
        )
    }

    private fun Element.coordinate(): GeoPoint? {
        val latitude = getAttribute("lat").toDoubleOrNull()
        val longitude = getAttribute("lon").toDoubleOrNull()
        if (latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
        return GeoPoint(latitude, longitude)
    }

    private fun parseTime(raw: String): Long =
        inputTimeFormats.firstNotNullOfOrNull { format -> runCatching { format.parse(raw.trim())?.time }.getOrNull() } ?: 0L

    private fun Element.childText(tagName: String): String =
        getElementsByTagName(tagName).item(0)?.textContent?.trim().orEmpty()

    private fun org.w3c.dom.NodeList.asElements(): List<Element> =
        (0 until length).mapNotNull { item(it) as? Element }

    private fun xmlEscape(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun DocumentBuilderFactory.enableFeatureIfSupported(feature: String, value: Boolean) {
        runCatching { setFeature(feature, value) }
    }
}
