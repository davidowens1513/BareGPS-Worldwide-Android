package ie.baregps.worldwide

import android.graphics.PointF
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import kotlin.math.pow
import kotlin.math.sqrt

object MapOverlayGeometry {
    fun boundsForCoordinates(coordinates: List<LatLng>): LatLngBounds? {
        if (coordinates.isEmpty()) return null
        val builder = LatLngBounds.Builder()
        coordinates.forEach { builder.include(it) }
        return builder.build()
    }

    fun cachedAreaHatchSegments(bounds: LatLngBounds): List<List<LatLng>> {
        val south = bounds.latitudeSouth
        val north = bounds.latitudeNorth
        val west = bounds.longitudeWest
        val east = bounds.longitudeEast
        val latSpan = north - south
        val lonSpan = east - west
        if (latSpan <= 0.0 || lonSpan <= 0.0) return emptyList()

        fun point(x: Double, y: Double): LatLng =
            LatLng(south + y * latSpan, west + x * lonSpan)

        val segments = mutableListOf<List<LatLng>>()
        var offset = -0.9
        while (offset <= 0.9) {
            val intersections = mutableListOf<Pair<Double, Double>>()
            val leftY = offset
            val rightY = 1.0 + offset
            val bottomX = -offset
            val topX = 1.0 - offset
            if (leftY in 0.0..1.0) intersections += 0.0 to leftY
            if (rightY in 0.0..1.0) intersections += 1.0 to rightY
            if (bottomX in 0.0..1.0) intersections += bottomX to 0.0
            if (topX in 0.0..1.0) intersections += topX to 1.0
            if (intersections.size >= 2) {
                val first = intersections.first()
                val second = intersections.last()
                segments += listOf(point(first.first, first.second), point(second.first, second.second))
            }
            offset += 0.11
        }
        return segments
    }

    fun distanceFromPointToSegment(point: PointF, start: PointF, end: PointF): Float =
        distanceFromPointToSegment(
            pointX = point.x,
            pointY = point.y,
            startX = start.x,
            startY = start.y,
            endX = end.x,
            endY = end.y,
        )

    fun distanceFromPointToSegment(
        pointX: Float,
        pointY: Float,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
    ): Float {
        val dx = endX - startX
        val dy = endY - startY
        if (dx == 0f && dy == 0f) {
            return sqrt((pointX - startX).pow(2) + (pointY - startY).pow(2))
        }
        val t = (((pointX - startX) * dx + (pointY - startY) * dy) / (dx * dx + dy * dy)).coerceIn(0f, 1f)
        val nearestX = startX + t * dx
        val nearestY = startY + t * dy
        return sqrt((pointX - nearestX).pow(2) + (pointY - nearestY).pow(2))
    }
}
