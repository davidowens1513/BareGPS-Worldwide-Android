package ie.baregps.worldwide

import kotlin.math.roundToInt

object MapOverlayDisplay {
    fun statusLines(
        hillCount: Int,
        showHillCount: Boolean = true,
        currentGridReference: String?,
        indicatedGridReference: String?,
        distanceToCentreText: String?,
        gpsAccuracyText: String?,
    ): List<String> =
        listOfNotNull(
            if (showHillCount) "No. of Hills on Map: $hillCount" else null,
            positionText(currentGridReference, indicatedGridReference),
            distanceToCentreText ?: MapOverlayDisplay.distanceToCentreText(null),
            gpsAccuracyText ?: MapOverlayDisplay.gpsAccuracyText(null),
        )

    fun positionText(currentGridReference: String?, indicatedGridReference: String?): String {
        val lines = listOf(
            "Current Position: ${currentGridReference ?: "Unavailable"}",
            "Centre Position: ${indicatedGridReference ?: "Unavailable"}",
        )
        return lines.joinToString("\n")
    }

    fun gpsAccuracyText(distanceText: String?): String =
        "GPS Accuracy: ${distanceText ?: "Unavailable"}"

    fun distanceToCentreText(distanceText: String?): String =
        "Distance to Centre: ${distanceText ?: "Unavailable"}"

    fun zoomProgress(zoom: Double, minimumZoom: Double = 6.0, maximumZoom: Double): Int =
        ((zoom.coerceIn(minimumZoom, maximumZoom) - minimumZoom) * 10.0).roundToInt()

    fun scaleBarWidthPx(
        baseWidthPx: Float,
        niceMeters: Double,
        metersAcrossBaseWidth: Double,
        minimumWidthPx: Int,
        maximumWidthPx: Int,
    ): Int {
        if (baseWidthPx <= 0f || metersAcrossBaseWidth <= 0.0 || !metersAcrossBaseWidth.isFinite()) {
            return minimumWidthPx.coerceAtMost(maximumWidthPx)
        }
        return (baseWidthPx * (niceMeters / metersAcrossBaseWidth).toFloat())
            .roundToInt()
            .coerceIn(minimumWidthPx, maximumWidthPx)
    }
}
