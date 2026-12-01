package ie.baregps.worldwide

import ie.baregps.worldwide.core.CacheTiling
import ie.baregps.worldwide.core.GeoBounds
import org.maplibre.android.geometry.LatLngBounds
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object RasterTileCacheSupport {
    fun effectiveZoomRange(
        bounds: LatLngBounds,
        detailLevel: CacheDetailLevel,
        layerName: String,
        maximumUsableZoom: Double,
        tileLimit: Long = 5_500L,
    ): Pair<Double, Double>? {
        val sourceMaxZoom = CacheDisplay.sourceMaxZoom(layerName, maximumUsableZoom.toInt())
        val range = CacheTiling.effectiveZoomRange(
            bounds = bounds.toCoreBounds(),
            minZoom = detailLevel.minZoom.coerceAtLeast(6.0).toInt(),
            requestedMaxZoom = detailLevel.maxZoom.toInt(),
            sourceMaxZoom = sourceMaxZoom,
            appMaxZoom = maximumUsableZoom.toInt(),
            tileLimit = tileLimit,
        ) ?: return null
        return range.first.toDouble() to range.last.toDouble()
    }

    fun tilesForBounds(bounds: LatLngBounds, minZoom: Int, maxZoom: Int): List<RasterTileCoordinate> =
        CacheTiling.tilesForBounds(bounds.toCoreBounds(), minZoom, maxZoom)
            .map { RasterTileCoordinate(it.zoom, it.column, it.row) }

    fun tileFile(cacheDirectory: File, layerName: String, tile: RasterTileCoordinate): File =
        File(cacheDirectory, "$layerName/${tile.zoom}/${tile.column}/${tile.row}.png")

    fun downloadTile(cacheDirectory: File, layerName: String, tile: RasterTileCoordinate): Long {
        val target = tileFile(cacheDirectory, layerName, tile)
        if (target.exists() && target.length() > 0L) return target.length()
        val url = tileUrl(layerName, tile) ?: return 0L
        return runCatching {
            target.parentFile?.mkdirs()
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "BareGPSWorldwideAndroid/1.0")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching 0L
                val temp = File(target.parentFile, "${target.name}.download")
                connection.inputStream.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                if (temp.length() <= 0L) {
                    temp.delete()
                    0L
                } else {
                    if (target.exists()) target.delete()
                    temp.renameTo(target)
                    target.length()
                }
            } finally {
                connection.disconnect()
            }
        }.getOrDefault(0L)
    }

    fun tileUrl(layerName: String, tile: RasterTileCoordinate): String? = when (layerName) {
        "OpenTopo" -> "https://tile.opentopomap.org/${tile.zoom}/${tile.column}/${tile.row}.png"
        "OpenStreetMap" -> "https://tile.openstreetmap.org/${tile.zoom}/${tile.column}/${tile.row}.png"
        "Satellite" -> "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/${tile.zoom}/${tile.row}/${tile.column}"
        else -> null
    }

    private fun LatLngBounds.toCoreBounds(): GeoBounds =
        GeoBounds(
            south = latitudeSouth,
            west = longitudeWest,
            north = latitudeNorth,
            east = longitudeEast,
        )
}
