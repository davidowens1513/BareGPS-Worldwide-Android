package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.maps.WorldwideMapOpeningView

data class MapStartupView(
    val coordinate: GeoPoint,
    val zoom: Double,
)

object MapStartupPolicy {
    val freshInstallView = MapStartupView(GeoPoint(20.0, 0.0), 2.0)

    fun resolve(
        rememberedLocation: GeoPoint?,
        activeRegionOpeningView: WorldwideMapOpeningView?,
    ): MapStartupView {
        rememberedLocation?.takeIf(::isValid)?.let { location ->
            return MapStartupView(location, REMEMBERED_LOCATION_ZOOM)
        }
        activeRegionOpeningView?.let { opening ->
            return MapStartupView(GeoPoint(opening.latitude, opening.longitude), opening.zoom)
        }
        return freshInstallView
    }

    fun isValid(point: GeoPoint): Boolean =
        point.latitude.isFinite() && point.latitude in -85.0..85.0 &&
            point.longitude.isFinite() && point.longitude in -180.0..180.0

    private const val REMEMBERED_LOCATION_ZOOM = 14.0
}
