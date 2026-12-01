package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class GpxAndroidAdapterTest {
    @Test
    fun waypointCollectionFixtureImportsNamedPoints() {
        val xml = requireNotNull(javaClass.getResource("/azores-waypoints.gpx")).readText()
        val imported = GpxAndroidAdapter.parseImport(xml)

        assertEquals(listOf("Ponta Delgada", "Sete Cidades"), imported.waypoints.map { it.name })
        assertTrue(imported.trackSegments.isEmpty())
    }

    @Test
    fun importedXmlEscapesNamesAndWritesMultiPointSegments() {
        val xml = GpxAndroidAdapter.importedXml(
            imported = GpxImport(
                waypoints = listOf(GpxWaypoint("Camp & Tea", LatLng(53.1, -8.1))),
                trackSegments = listOf(listOf(LatLng(53.1, -8.1), LatLng(53.2, -8.2))),
                encounteredContent = true,
            ),
            name = "A&B <Route>",
        )

        assertTrue(xml.contains("A&amp;B &lt;Route&gt;"))
        assertTrue(xml.contains("Camp &amp; Tea"))
        assertEquals(2, Regex("<trkpt ").findAll(xml).count())
    }
}
