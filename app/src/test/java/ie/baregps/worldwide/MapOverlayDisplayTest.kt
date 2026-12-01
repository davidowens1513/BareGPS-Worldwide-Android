package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class MapOverlayDisplayTest {
    @Test
    fun statusLinesShowHillCountPositionAndAccuracyInOrder() {
        assertEquals(
            listOf(
                "No. of Hills on Map: 42",
                "Current Position: O 12345 67890\nCentre Position: N 12345 67890",
                "Distance to Centre: 23m",
                "GPS Accuracy: 7m",
            ),
            MapOverlayDisplay.statusLines(
                hillCount = 42,
                currentGridReference = "O 12345 67890",
                indicatedGridReference = "N 12345 67890",
                distanceToCentreText = "Distance to Centre: 23m",
                gpsAccuracyText = "GPS Accuracy: 7m",
            ),
        )
    }

    @Test
    fun statusLinesShowUnavailableLabelsForMissingPositionAndAccuracy() {
        assertEquals(
            listOf(
                "No. of Hills on Map: 0",
                "Current Position: Unavailable\nCentre Position: Unavailable",
                "Distance to Centre: Unavailable",
                "GPS Accuracy: Unavailable",
            ),
            MapOverlayDisplay.statusLines(
                hillCount = 0,
                currentGridReference = null,
                indicatedGridReference = null,
                distanceToCentreText = null,
                gpsAccuracyText = null,
            ),
        )
    }

    @Test
    fun statusLinesCanHideHillCount() {
        assertEquals(
            listOf(
                "Current Position: O 12345 67890\nCentre Position: Unavailable",
                "Distance to Centre: 23m",
                "GPS Accuracy: 7m",
            ),
            MapOverlayDisplay.statusLines(
                hillCount = 42,
                showHillCount = false,
                currentGridReference = "O 12345 67890",
                indicatedGridReference = null,
                distanceToCentreText = "Distance to Centre: 23m",
                gpsAccuracyText = "GPS Accuracy: 7m",
            ),
        )
    }

    @Test
    fun gpsAccuracyTextUsesMapOverlayLabel() {
        assertEquals("GPS Accuracy: 7m", MapOverlayDisplay.gpsAccuracyText("7m"))
        assertEquals("GPS Accuracy: Unavailable", MapOverlayDisplay.gpsAccuracyText(null))
    }

    @Test
    fun distanceToCentreTextUsesMapOverlayLabel() {
        assertEquals("Distance to Centre: 23m", MapOverlayDisplay.distanceToCentreText("23m"))
        assertEquals("Distance to Centre: Unavailable", MapOverlayDisplay.distanceToCentreText(null))
    }

    @Test
    fun positionTextShowsUnavailableForMissingLines() {
        assertEquals(
            "Current Position: O 12345 67890\nCentre Position: Unavailable",
            MapOverlayDisplay.positionText("O 12345 67890", null),
        )
        assertEquals(
            "Current Position: Unavailable\nCentre Position: N 12345 67890",
            MapOverlayDisplay.positionText(null, "N 12345 67890"),
        )
    }

    @Test
    fun positionTextShowsCurrentAndIndicatedInOrder() {
        assertEquals(
            "Current Position: O 12345 67890\nCentre Position: N 12345 67890",
            MapOverlayDisplay.positionText("O 12345 67890", "N 12345 67890"),
        )
    }

    @Test
    fun positionTextShowsUnavailableWhenNoPositionIsAvailable() {
        assertEquals(
            "Current Position: Unavailable\nCentre Position: Unavailable",
            MapOverlayDisplay.positionText(null, null),
        )
    }

    @Test
    fun zoomProgressClampsToConfiguredZoomRange() {
        assertEquals(0, MapOverlayDisplay.zoomProgress(4.0, maximumZoom = 18.0))
        assertEquals(64, MapOverlayDisplay.zoomProgress(12.4, maximumZoom = 18.0))
        assertEquals(120, MapOverlayDisplay.zoomProgress(22.0, maximumZoom = 18.0))
    }

    @Test
    fun scaleBarWidthUsesNiceDistanceRatio() {
        assertEquals(
            74,
            MapOverlayDisplay.scaleBarWidthPx(
                baseWidthPx = 147f,
                niceMeters = 100.0,
                metersAcrossBaseWidth = 200.0,
                minimumWidthPx = 58,
                maximumWidthPx = 147,
            ),
        )
    }

    @Test
    fun scaleBarWidthClampsAndHandlesBadInputs() {
        assertEquals(
            58,
            MapOverlayDisplay.scaleBarWidthPx(147f, 10.0, 200.0, minimumWidthPx = 58, maximumWidthPx = 147),
        )
        assertEquals(
            147,
            MapOverlayDisplay.scaleBarWidthPx(147f, 300.0, 200.0, minimumWidthPx = 58, maximumWidthPx = 147),
        )
        assertEquals(
            58,
            MapOverlayDisplay.scaleBarWidthPx(147f, 100.0, 0.0, minimumWidthPx = 58, maximumWidthPx = 147),
        )
    }
}
