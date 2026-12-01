package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import ie.baregps.worldwide.core.GpxCore
import ie.baregps.worldwide.core.TrackPoint
import org.maplibre.android.geometry.LatLng
import java.util.Locale

object GpxAndroidAdapter {
    fun trackXml(name: String, locations: List<Location>, fallbackTimeMillis: Long): String =
        GpxCore.writeTrack(
            name,
            locations.map { location -> location.toTrackPoint(fallbackTimeMillis) },
        )

    fun trackSegmentsXml(name: String, segments: List<List<Location>>, fallbackTimeMillis: Long): String =
        GpxCore.writeTrackSegments(
            name,
            segments.map { segment -> segment.map { location -> location.toTrackPoint(fallbackTimeMillis) } },
        )

    fun parseImport(xml: String): GpxImport {
        val parsed = GpxCore.parse(xml)
        return GpxImport(
            waypoints = parsed.waypoints.map { waypoint ->
                GpxWaypoint(waypoint.name, LatLng(waypoint.coordinate.latitude, waypoint.coordinate.longitude))
            },
            trackSegments = parsed.trackSegments.map { segment ->
                segment.map { point -> LatLng(point.latitude, point.longitude) }
            },
            encounteredContent = parsed.encounteredContent,
        )
    }

    fun trackLocations(xml: String): List<Location> =
        GpxCore.trackLocations(xml).map { point ->
            Location(LocationManager.GPS_PROVIDER).apply {
                latitude = point.latitude
                longitude = point.longitude
                point.altitudeMeters?.let { altitude = it }
                if (point.timeMillis > 0L) time = point.timeMillis
            }
        }

    fun importedXml(imported: GpxImport, name: String): String {
        val waypoints = imported.waypoints.joinToString("\n") { waypoint ->
            """  <wpt lat="${"%.7f".format(Locale.US, waypoint.coordinate.latitude)}" lon="${"%.7f".format(Locale.US, waypoint.coordinate.longitude)}"><name>${xmlEscape(waypoint.name)}</name></wpt>"""
        }
        val trackSegments = imported.trackSegments.filter { it.size > 1 }.joinToString("\n") { segment ->
            val points = segment.joinToString("\n") { coordinate ->
                """      <trkpt lat="${"%.7f".format(Locale.US, coordinate.latitude)}" lon="${"%.7f".format(Locale.US, coordinate.longitude)}" />"""
            }
            "    <trkseg>\n$points\n    </trkseg>"
        }
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <gpx version="1.1" creator="BareGPS Worldwide Android" xmlns="http://www.topografix.com/GPX/1/1">
              <metadata><name>${xmlEscape(name)}</name></metadata>
            $waypoints
              <trk>
                <name>${xmlEscape(name)}</name>
            $trackSegments
              </trk>
            </gpx>
        """.trimIndent()
    }

    private fun xmlEscape(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private fun Location.toTrackPoint(fallbackTimeMillis: Long): TrackPoint =
        TrackPoint(
            latitude = latitude,
            longitude = longitude,
            altitudeMeters = takeIf { it.hasAltitude() }?.let { MeanSeaLevelAltitude.altitudeMeters(it) },
            timeMillis = time.takeIf { it > 0L } ?: fallbackTimeMillis,
        )
}
