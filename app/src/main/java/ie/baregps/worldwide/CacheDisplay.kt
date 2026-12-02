package ie.baregps.worldwide

import java.util.Locale
import kotlin.math.roundToInt

object CacheDisplay {
    fun canCacheLayer(layerName: String): Boolean =
        layerName == "OpenTopo" || layerName == "Satellite"

    fun actionTitle(layerName: String, isDownloading: Boolean = false): String = when {
        isDownloading -> "Downloading…"
        !canCacheLayer(layerName) -> "Offline Save Unavailable"
        else -> "Save Visible Area for Offline Use"
    }

    fun sourceMaxZoom(layerName: String, fallbackMaxZoom: Int): Int = when (layerName) {
        "OpenTopo" -> 17
        "OpenStreetMap", "Satellite" -> 19
        else -> fallbackMaxZoom
    }

    fun areaDetailText(area: CachedOfflineArea, byteFormatter: (Long) -> String): String =
        buildString {
            append("${area.detailLevel.title} • ${area.status.title} • ${byteFormatter(area.byteCount)}")
            if (area.status == CachedAreaStatus.Failed && !area.statusMessage.isNullOrBlank()) {
                append("\n${area.statusMessage}")
            }
        }

    fun progressText(completed: Long, expected: Long, bytes: Long, byteFormatter: (Long) -> String): String =
        if (expected > 0L) {
            val percent = ((completed.toDouble() / expected.toDouble()) * 100).roundToInt().coerceIn(0, 100)
            "$completed of $expected tiles cached ($percent%) • ${byteFormatter(bytes)}"
        } else {
            "Preparing offline cache..."
        }

    fun statusSortOrder(status: CachedAreaStatus): Int = when (status) {
        CachedAreaStatus.Downloading -> 0
        CachedAreaStatus.Failed -> 1
        CachedAreaStatus.Partial -> 2
        CachedAreaStatus.Ready -> 3
    }

    fun normalizedFailureMessage(message: String): String {
        val trimmed = message.trim()
        val lowercase = trimmed.lowercase(Locale.getDefault())
        return when {
            "not connected" in lowercase || "offline" in lowercase -> "No network connection."
            "timed out" in lowercase -> "Download timed out."
            "storage" in lowercase || "space" in lowercase || "disk" in lowercase || "full" in lowercase -> "Not enough storage space."
            "cancel" in lowercase -> "Download was cancelled."
            trimmed.isBlank() -> "Offline download failed."
            else -> trimmed
        }
    }
}
