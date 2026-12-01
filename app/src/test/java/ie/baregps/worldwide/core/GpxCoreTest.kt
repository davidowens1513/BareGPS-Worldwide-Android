package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GpxCoreTest {
    @Test
    fun parsesWaypointsTracksAndRoutes() {
        val xml = """
            <gpx version="1.1">
              <wpt lat="53.1" lon="-8.1"><name>Camp</name></wpt>
              <trk><trkseg>
                <trkpt lat="53.1000" lon="-8.1000"><ele>100</ele><time>2026-09-29T10:00:00Z</time></trkpt>
                <trkpt lat="53.1005" lon="-8.1005"><ele>105</ele><time>2026-09-29T10:01:00Z</time></trkpt>
              </trkseg></trk>
              <rte>
                <rtept lat="53.2" lon="-8.2" />
                <rtept lat="53.3" lon="-8.3" />
              </rte>
            </gpx>
        """.trimIndent()

        val parsed = GpxCore.parse(xml)

        assertTrue(parsed.encounteredContent)
        assertEquals(1, parsed.waypoints.size)
        assertEquals("Camp", parsed.waypoints.first().name)
        assertEquals(2, parsed.trackSegments.size)
        assertEquals(100.0, parsed.trackSegments.first().first().altitudeMeters!!, 0.1)
    }

    @Test
    fun ignoresInvalidCoordinatesButReportsEncounteredContent() {
        val parsed = GpxCore.parse("""<gpx><wpt lat="200" lon="-8" /><trk><trkseg><trkpt lat="x" lon="y" /></trkseg></trk></gpx>""")

        assertTrue(parsed.encounteredContent)
        assertEquals(0, parsed.waypoints.size)
        assertEquals(0, parsed.trackSegments.size)
    }

    @Test
    fun writesEscapedTrackAndCanParseItBack() {
        val xml = GpxCore.writeTrack(
            "A&B <Test>",
            listOf(
                TrackPoint(53.0, -8.0, 100.0, 1_800_000L),
                TrackPoint(53.001, -8.001, 110.0, 1_860_000L),
            ),
        )

        val parsed = GpxCore.parse(xml)

        assertTrue(xml.contains("A&amp;B &lt;Test&gt;"))
        assertEquals(1, parsed.trackSegments.size)
        assertEquals(2, parsed.trackSegments.first().size)
    }

    @Test
    fun writesMultipleTrackSegmentsAndCanParseThemBack() {
        val xml = GpxCore.writeTrackSegments(
            "Segmented",
            listOf(
                listOf(
                    TrackPoint(53.0, -8.0, 100.0, 1_800_000L),
                    TrackPoint(53.001, -8.001, 110.0, 1_860_000L),
                ),
                listOf(
                    TrackPoint(53.01, -8.01, 120.0, 2_800_000L),
                    TrackPoint(53.011, -8.011, 130.0, 2_860_000L),
                ),
            ),
        )

        val parsed = GpxCore.parse(xml)

        assertEquals(2, parsed.trackSegments.size)
        assertEquals(2, parsed.trackSegments[0].size)
        assertEquals(2, parsed.trackSegments[1].size)
    }

    @Test
    fun rejectsDoctypeBeforeParserFeatureCompatibilityMatters() {
        val error = assertThrows(IllegalStateException::class.java) {
            GpxCore.parse(
                """
                <!DOCTYPE gpx [
                  <!ENTITY route "unsafe">
                ]>
                <gpx><wpt lat="53.0" lon="-8.0"><name>&route;</name></wpt></gpx>
                """.trimIndent(),
            )
        }

        assertEquals("GPX files with DOCTYPE declarations are not supported.", error.message)
    }
}
