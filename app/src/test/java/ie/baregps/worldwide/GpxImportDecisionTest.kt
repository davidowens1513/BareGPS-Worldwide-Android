package ie.baregps.worldwide

import org.maplibre.android.geometry.LatLng
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GpxImportDecisionTest {
    @Test
    fun showsImportWhenWaypointsExist() {
        val decision = GpxImportDecisions.forImportedGpx(
            GpxImport(
                waypoints = listOf(GpxWaypoint("Point", LatLng(53.0, -8.0))),
                trackSegments = emptyList(),
                encounteredContent = true,
            ),
        )

        assertTrue(decision is GpxImportDecision.ShowImport)
    }

    @Test
    fun explainsWhenGpxContentWasPresentButInvalid() {
        val decision = GpxImportDecisions.forImportedGpx(
            GpxImport(waypoints = emptyList(), trackSegments = emptyList(), encounteredContent = true),
        )

        assertEquals(
            GpxImportDecision.EmptyImportDialog(
                title = "No Usable GPX Data Found",
                message = "The selected file contained GPX data, but none of it could be imported.",
            ),
            decision,
        )
    }

    @Test
    fun explainsWhenNoGpxContentWasFound() {
        val decision = GpxImportDecisions.forImportedGpx(
            GpxImport(waypoints = emptyList(), trackSegments = emptyList(), encounteredContent = false),
        )

        assertEquals(
            GpxImportDecision.EmptyImportDialog(
                title = "No Usable GPX Data Found",
                message = "The selected file did not contain any GPX waypoints, routes, or tracks.",
            ),
            decision,
        )
    }
}
