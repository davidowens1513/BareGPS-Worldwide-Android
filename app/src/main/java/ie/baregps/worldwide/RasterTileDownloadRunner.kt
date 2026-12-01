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
) {
    val failed: Boolean = failures == total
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
            mainHandler.post {
                onFinished(RasterTileDownloadResult(tiles.size, failures, bytes))
            }
        }.start()
    }
}
