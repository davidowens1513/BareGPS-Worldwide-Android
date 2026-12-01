package ie.baregps.worldwide

import android.location.Location

class CurrentLocationRecenterController(
    private val permissionCoordinator: PermissionPromptCoordinator,
    private val latestFreshLocation: () -> Location?,
    private val latestKnownLocation: () -> Location?,
    private val onLocation: (Location) -> Unit,
    private val showNoFix: () -> Unit,
) {
    fun requestRecenter() {
        if (permissionCoordinator.hasFineLocationPermission()) {
            recenter()
        } else {
            permissionCoordinator.requestLocation(
                title = "Use Current Position?",
                message = "BareGPS needs location permission to centre the map on your current position.",
                onGranted = ::recenter,
            )
        }
    }

    fun recenter() {
        val location = latestFreshLocation() ?: latestKnownLocation()
        if (location == null) {
            showNoFix()
            return
        }
        onLocation(location)
    }
}
