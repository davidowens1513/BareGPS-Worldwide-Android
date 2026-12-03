package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import org.maplibre.android.geometry.LatLng

class LocationTrailWorkflowController(
    private val locationManager: () -> LocationManager,
    private val permissionCoordinator: PermissionPromptCoordinator,
    private val mapSettings: MapSettingsState,
    private val recordingSession: RecordingSession,
    private val breadcrumbTrailState: BreadcrumbTrailState,
    private val snailTrailLocationUpdateController: () -> LocationUpdateController,
    private val latestLocation: () -> Location?,
    private val setLatestLocation: (Location) -> Unit,
    private val isFollowingUser: () -> Boolean,
    private val setFollowingUser: (Boolean) -> Unit,
    private val mapZoom: () -> Double?,
    private val isFreshLocation: (Location) -> Boolean,
    private val updateCurrentLocationMarker: (Location) -> Unit,
    private val applyMapOrientationMode: (Location?, Double?) -> Unit,
    private val refreshBreadcrumbTrailOverlay: () -> Unit,
    private val refreshRecordingTrailOverlay: () -> Unit,
    private val updateRecordingUi: () -> Unit,
    private val updateCurrentGridRefOverlay: () -> Unit,
    private val updateGoToOverlay: () -> Unit,
) {
    @Suppress("MissingPermission")
    fun latestFreshLocation(): Location? =
        LocationProviderSupport.latestFreshLocation(locationManager(), isFreshLocation)

    fun hasEnabledLocationProvider(): Boolean =
        LocationProviderSupport.enabledProviders(locationManager()).isNotEmpty()

    fun recenterOnLocation(location: Location) {
        setLatestLocation(location)
        updateCurrentLocationMarker(location)
        appendBreadcrumbLocation(location)
        setFollowingUser(true)
        applyMapOrientationMode(location, 14.0)
        updateCurrentGridRefOverlay()
        updateGoToOverlay()
    }

    @Suppress("MissingPermission")
    fun updateLatestKnownLocation() {
        if (!permissionCoordinator.hasFineLocationPermission()) {
            permissionCoordinator.requestLocation(
                title = "Use Current Position?",
                message = "BareGPS needs location permission to show your position and update distance and bearing.",
                onGranted = {
                    updateLatestKnownLocation()
                    updateGoToOverlay()
                },
            )
            return
        }
        setLatestLocation(latestFreshLocation() ?: latestLocation() ?: return)
        updateCurrentGridRefOverlay()
    }

    @Suppress("MissingPermission")
    fun recenterRecordingOnResumeIfPossible() {
        val hasFineLocationPermission = permissionCoordinator.hasFineLocationPermission()
        if (!recordingSession.isRecording || !hasFineLocationPermission) return
        val location = latestFreshLocation() ?: latestLocation()
        if (!RecordingResumePolicy.shouldRecenterOnResume(
                isRecording = recordingSession.isRecording,
                hasFineLocationPermission = hasFineLocationPermission,
                hasUsableLocation = location != null,
            )
        ) return
        location ?: return
        setLatestLocation(Location(location))
        updateCurrentLocationMarker(location)
        setFollowingUser(true)
        applyMapOrientationMode(location, mapZoom())
        updateCurrentGridRefOverlay()
        updateGoToOverlay()
    }

    @Suppress("MissingPermission")
    fun startSnailTrailUpdatesIfAllowed() {
        val controller = snailTrailLocationUpdateController()
        if (!mapSettings.showsSnailTrail || recordingSession.isRecording || controller.isActive) return
        if (!permissionCoordinator.hasFineLocationPermission()) return
        controller.start()
    }

    fun stopSnailTrailUpdates() {
        snailTrailLocationUpdateController().stop()
    }

    fun updateSnailTrailLocation(location: Location, updateGoTo: Boolean) {
        setLatestLocation(Location(location))
        updateCurrentLocationMarker(location)
        appendBreadcrumbLocation(location)
        if (isFollowingUser()) applyMapOrientationMode(location, null)
        updateCurrentGridRefOverlay()
        if (updateGoTo) updateGoToOverlay()
    }

    fun appendBreadcrumbLocation(location: Location) {
        if (!mapSettings.showsSnailTrail || recordingSession.isRecording) return
        val horizontalAccuracy = location.accuracy.takeIf { location.hasAccuracy() }
        if (!RecordingLocationPolicy.hasUsableBreadcrumbAccuracy(horizontalAccuracy)) return
        val now = location.time.takeIf { it > 0L } ?: System.currentTimeMillis()
        val point = LatLng(location.latitude, location.longitude)
        if (breadcrumbTrailState.append(point, now)) refreshBreadcrumbTrailOverlay()
    }
}
