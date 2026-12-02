package ie.baregps.worldwide

import android.os.Handler
import android.os.Looper
import org.maplibre.android.geometry.LatLngBounds
import java.io.File
import kotlin.math.roundToInt

data class RasterTileDownloadProgress(
    val completed: Int,
    val total: Int,
    val percent: Int,
    val bytes: Long,
)

data class RasterTileDownloadResult(
    val total: Int,
    val failures: Int,
    val bytes: Long,
    val failureMessage: String? = null,
) {
    val failed: Boolean = failures == total
    val partial: Boolean = failures in 1 until total
    val successes: Int = total - failures
}

class RasterTileDownloadRunner(
    private val cacheDirectory: () -> File,
    private val mainHandler: Handler = Handler(Looper.getMainLooper()),
) {
    fun start(
        bounds: LatLngBounds,
        zoomRange: Pair<Double, Double>,
        layerName: String,
        onNoTiles: () -> Unit,
        onProgress: (RasterTileDownloadProgress) -> Unit,
        onFinished: (RasterTileDownloadResult) -> Unit,
    ) {
        val tiles = RasterTileCacheSupport.tilesForBounds(bounds, zoomRange.first.toInt(), zoomRange.second.toInt())
        if (tiles.isEmpty()) {
            onNoTiles()
            return
        }
        val directory = cacheDirectory()
        if (!directory.isDirectory && !directory.mkdirs()) {
            onFinished(
                RasterTileDownloadResult(
                    total = tiles.size,
                    failures = tiles.size,
                    bytes = 0L,
                    failureMessage = "Offline storage is unavailable. Check available storage and try again.",
                ),
            )
            return
        }
        val estimatedRequiredBytes = tiles.size * ESTIMATED_TILE_BYTES + STORAGE_RESERVE_BYTES
        if (directory.usableSpace in 1 until estimatedRequiredBytes) {
            onFinished(
                RasterTileDownloadResult(
                    total = tiles.size,
                    failures = tiles.size,
                    bytes = 0L,
                    failureMessage = "Not enough storage space. Free some space and retry this area.",
                ),
            )
            return
        }
        Thread {
            var completed = 0
            var bytes = 0L
            var failures = 0
            tiles.forEach { tile ->
                val result = RasterTileCacheSupport.downloadTile(cacheDirectory(), layerName, tile)
                if (result > 0L) bytes += result else failures += 1
                completed += 1
                if (completed == 1 || completed == tiles.size || completed % 8 == 0) {
                    val percent = ((completed.toDouble() / tiles.size.toDouble()) * 100).roundToInt().coerceIn(0, 100)
                    mainHandler.post {
                        onProgress(RasterTileDownloadProgress(completed, tiles.size, percent, bytes))
                    }
                }
            }
            val failureMessage = when {
                failures == 0 -> null
                directory.usableSpace < STORAGE_FAILURE_THRESHOLD_BYTES ->
                    "Not enough storage space. Free some space and retry this area."
                failures == tiles.size ->
                    "No tiles could be downloaded. Check the internet connection and retry this area."
                else ->
                    "$failures tiles could not be downloaded. Retry the area when the connection is stable."
            }
            mainHandler.post {
                onFinished(RasterTileDownloadResult(tiles.size, failures, bytes, failureMessage))
            }
        }.start()
    }

    private companion object {
        private const val ESTIMATED_TILE_BYTES = 30_000L
        private const val STORAGE_RESERVE_BYTES = 25L * 1024L * 1024L
        private const val STORAGE_FAILURE_THRESHOLD_BYTES = 10L * 1024L * 1024L
    }
}
