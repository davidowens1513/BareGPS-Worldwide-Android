package ie.baregps.worldwide

import android.graphics.PointF
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class CalloutCameraController(
    private val dp: (Int) -> Int,
    private val density: () -> Float,
    private val screenHeightPx: () -> Int,
) {
    fun focusCoordinate(map: MapLibreMap?, coordinate: LatLng) {
        val mapLibre = map ?: return
        val screenHeight = screenHeightPx()
        val markerScreenPoint = mapLibre.projection.toScreenLocation(coordinate)
        val centerY = screenHeight / 2f
        val targetY = anchorYPx().toFloat()
        val newCenterScreenPoint = PointF(markerScreenPoint.x, markerScreenPoint.y + centerY - targetY)
        val newCenter = runCatching {
            mapLibre.projection.fromScreenLocation(newCenterScreenPoint)
        }.getOrNull() ?: coordinate
        val currentCamera = mapLibre.cameraPosition
        mapLibre.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder(currentCamera)
                    .target(newCenter)
                    .build()
            )
        )
    }

    fun anchoredTopDp(): Int =
        CalloutLayoutMath.anchoredTopDp(
            screenHeightPx = screenHeightPx(),
            density = density(),
            markerOffsetPx = dp(38),
        )

    private fun anchorYPx(): Int =
        CalloutLayoutMath.anchorY(screenHeightPx())
}
