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
    private val endpointExclusionRadiusPx: () -> Float,
    private val updateLatestKnownLocation: () -> Unit,
    private val updateCurrentLocationMarker: (Location) -> Unit,
    private val appendBreadcrumbLocation: (Location) -> Unit,
    private val updateCurrentGridRefOverlay: () -> Unit,
    private val showGoToCompass: () -> Unit,
    private val updateGoToCompass: () -> Unit,
    private val dismissGoToCompass: () -> Unit,
    private val showGoToLineDialog: () -> Unit,
) {
    private var lastLineTapMillis = 0L

    fun start(target: GoToTarget, focus: () -> Unit) {
        if (!permissionCoordinator.hasFineLocationPermission()) {
            permissionCoordinator.requestLocation(
                title = "Location Access Needed",
                message = "Allow location access to show your position and draw the live Go To line to the selected destination.",
                onGranted = { activate(target, focus) },
            )
            return
        }
        activate(target, focus)
    }

    private fun activate(target: GoToTarget, focus: () -> Unit) {
        goToSessionState.start(target)
        focus()
        updateLatestKnownLocation()
        startLocationUpdates()
        updateOverlay()
        showGoToCompass()
    }

    fun updateOverlay() {
        goToLineController.update(map(), latestLocation(), goToSessionState.target, goToColor())
        updateGoToCompass()
    }

    fun handleLineTap(coordinate: LatLng): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastLineTapMillis < 350L) return false
        if (!goToLineController.isTapOnLine(
                map(),
                coordinate,
                latestLocation(),
                goToSessionState.target,
                lineTapThresholdPx(),
                endpointExclusionRadiusPx(),
            )
        ) return false
        lastLineTapMillis = now
        showGoToLineDialog()
        return true
    }

    fun clearTarget() {
        goToSessionState.clear()
        stopLocationUpdates()
        dismissGoToCompass()
        updateOverlay()
    }

    @Suppress("MissingPermission")
    fun startLocationUpdates() {
        if (goToLocationUpdateController.isActive) return
        if (!permissionCoordinator.hasFineLocationPermission()) return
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
