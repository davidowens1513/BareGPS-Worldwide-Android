package ie.baregps.worldwide

import android.location.Location
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class GoToWorkflowController(
    private val permissionCoordinator: PermissionPromptCoordinator,
    private val goToSessionState: GoToSessionState,
    private val goToLineController: GoToLineController,
    private val goToLocationUpdateController: LocationUpdateController,
    private val map: () -> MapLibreMap?,
    private val latestLocation: () -> Location?,
    private val setLatestLocation: (Location) -> Unit,
    private val goToColor: () -> Int,
    private val lineTapThresholdPx: () -> Float,
    private val updateLatestKnownLocation: () -> Unit,
    private val updateCurrentLocationMarker: (Location) -> Unit,
    private val appendBreadcrumbLocation: (Location) -> Unit,
    private val updateCurrentGridRefOverlay: () -> Unit,
    private val updateGoToPointPill: (GoToTarget?, Location?) -> Unit,
    private val showGoToLineDialog: () -> Unit,
) {
    fun start(target: GoToTarget, focus: () -> Unit) {
        goToSessionState.start(target)
        focus()
        updateLatestKnownLocation()
        startLocationUpdates()
        updateOverlay()
    }

    fun updateOverlay() {
        goToLineController.update(map(), latestLocation(), goToSessionState.target, goToColor())
        updateGoToPointPill(goToSessionState.target, latestLocation())
    }

    fun handleLineTap(coordinate: LatLng): Boolean {
        if (!goToLineController.isTapOnLine(map(), coordinate, latestLocation(), goToSessionState.target, lineTapThresholdPx())) return false
        showGoToLineDialog()
        return true
    }

    fun clearTarget() {
        goToSessionState.clear()
        stopLocationUpdates()
        updateGoToPointPill(null, null)
        updateOverlay()
    }

    @Suppress("MissingPermission")
    fun startLocationUpdates() {
        if (goToLocationUpdateController.isActive) return
        if (!permissionCoordinator.hasFineLocationPermission()) {
            permissionCoordinator.requestLocation(
                title = "Use Current Position?",
                message = "BareGPS needs location permission for Go To direction and distance.",
                onGranted = { startLocationUpdates() },
            )
            return
        }
        goToLocationUpdateController.start()
    }

    fun stopLocationUpdates() {
        goToLocationUpdateController.stop()
    }

    fun updateLocation(location: Location, appendBreadcrumb: Boolean) {
        val latest = Location(location)
        setLatestLocation(latest)
        updateCurrentLocationMarker(location)
        if (appendBreadcrumb) appendBreadcrumbLocation(location)
        updateCurrentGridRefOverlay()
        updateOverlay()
    }
}
