package ie.baregps.worldwide

import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionStatus
import kotlin.math.max

class CacheProgressOverlayController(
    private val mainHandler: Handler = Handler(Looper.getMainLooper()),
) {
    private var label: TextView? = null

    fun bind(label: TextView) {
        this.label = label
    }

    fun showTransient(text: String, hasActiveDownload: () -> Boolean) {
        showText(text)
        mainHandler.postDelayed({
            if (!hasActiveDownload()) {
                hide()
            }
        }, 3500)
    }

    fun update(area: CachedOfflineArea?, byteFormatter: (Long) -> String) {
        if (area?.status == CachedAreaStatus.Downloading) {
            area.region?.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                override fun onStatus(status: OfflineRegionStatus?) {
                    if (status == null) {
                        showText("Downloading ${area.name}...")
                    } else {
                        val bytes = max(status.completedResourceSize, status.completedTileSize)
                        showText(
                            CacheDisplay.progressText(
                                status.completedResourceCount,
                                status.requiredResourceCount,
                                bytes,
                                byteFormatter,
                            )
                        )
                    }
                }

                override fun onError(error: String?) {
                    showText("Downloading ${area.name}...")
                }
            }) ?: showText("Downloading ${area.name}...")
        } else {
            hide()
        }
    }

    fun showText(text: String) {
        label?.apply {
            this.text = "  $text  "
            visibility = View.VISIBLE
        }
    }

    fun hide() {
        label?.visibility = View.GONE
    }
}
