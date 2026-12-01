package ie.baregps.worldwide.core

import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.tan

data class RasterTile(val zoom: Int, val column: Int, val row: Int)

object CacheTiling {
    fun tilesForBounds(bounds: GeoBounds, minZoom: Int, maxZoom: Int): List<RasterTile> {
        if (maxZoom < minZoom) return emptyList()
        val tiles = mutableListOf<RasterTile>()
        for (zoom in minZoom..maxZoom) {
            val x1 = lonTile(bounds.west, zoom)
            val x2 = lonTile(bounds.east, zoom)
            val y1 = latTile(bounds.north, zoom)
            val y2 = latTile(bounds.south, zoom)
            for (x in minOf(x1, x2)..maxOf(x1, x2)) {
                for (y in minOf(y1, y2)..maxOf(y1, y2)) {
                    tiles += RasterTile(zoom, x, y)
                }
            }
        }
        return tiles
    }

    fun effectiveZoomRange(
        bounds: GeoBounds,
        minZoom: Int,
        requestedMaxZoom: Int,
        sourceMaxZoom: Int,
        appMaxZoom: Int,
        tileLimit: Long,
    ): IntRange? {
        val startZoom = minZoom.coerceAtLeast(0)
        var endZoom = min(requestedMaxZoom, min(sourceMaxZoom, appMaxZoom))
        while (endZoom >= startZoom && tilesForBounds(bounds, startZoom, endZoom).size > tileLimit) {
            endZoom -= 1
        }
        return if (endZoom >= startZoom) startZoom..endZoom else null
    }

    private fun lonTile(lon: Double, zoom: Int): Int {
        val n = 1 shl zoom
        return floor(((lon + 180.0) / 360.0) * n).toInt().coerceIn(0, n - 1)
    }

    private fun latTile(lat: Double, zoom: Int): Int {
        val clampedLat = lat.coerceIn(-85.05112878, 85.05112878)
        val latRad = Math.toRadians(clampedLat)
        val n = 1 shl zoom
        return floor((1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / Math.PI) / 2.0 * n)
            .toInt()
            .coerceIn(0, n - 1)
    }
}
