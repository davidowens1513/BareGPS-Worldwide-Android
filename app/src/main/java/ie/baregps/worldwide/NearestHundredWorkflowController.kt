package ie.baregps.worldwide

import android.location.Location
import ie.baregps.worldwide.data.Peak
import org.maplibre.android.geometry.LatLng
import java.util.Locale

class NearestHundredWorkflowController(
    private val permissionCoordinator: PermissionPromptCoordinator,
    private val nearestHundredState: NearestHundredState,
    private val hillFilterState: HillFilterState,
    private val appPreferences: AppPreferences,
    private val nearestHundredDialogBuilder: NearestHundredDialogBuilder,
    private val panelDialogHost: PanelDialogHost,
    private val peaks: () -> List<Peak>,
    private val latestLocation: () -> Location?,
    private val refreshLatestLocation: () -> Unit,
    private val mapCenter: () -> LatLng,
    private val coordinateForIrishGridReference: (String) -> LatLng?,
    private val irishGridReferenceForCoordinate: (Double, Double) -> String?,
    private val refreshPeakMarkers: () -> Unit,
    private val saveCurrentFilterSelections: () -> Unit,
    private val updateStatusView: () -> Unit,
    private val showAppDialog: (String, String, List<String>) -> Unit,
) {
    fun configureFromCurrentPosition() {
        if (!permissionCoordinator.hasFineLocationPermission()) {
            permissionCoordinator.requestLocation(
                title = "Use Current Position?",
                message = "BareGPS needs location permission to build Nearest 100 from where you are now.",
                onGranted = { configureFromCurrentPosition() },
            )
            return
        }
        refreshLatestLocation()
        val location = latestLocation()
        if (location == null) {
            showAppDialog(
                "Nearest 100",
                "No current GPS fix is available yet.",
                listOf("Use Map Centre or enter a grid reference, or try current position again after Android has a location fix."),
            )
            return
        }
        confirmSetReference(LatLng(location.latitude, location.longitude), "Current Position")
    }

    fun configureFromMapCenter() {
        confirmSetReference(mapCenter(), "Map Centre")
    }

    fun promptGridReference() {
        nearestHundredDialogBuilder.promptGridReference(
            coordinateForIrishGridReference = coordinateForIrishGridReference,
            onInvalidReference = {
                showAppDialog(
                    "Nearest 100",
                    "Grid reference not recognised.",
                    listOf("Use an Irish grid reference such as V 80300 84400."),
                )
            },
            onSetReference = { coordinate -> confirmSetReference(coordinate, "Grid Reference") },
        )
    }

    fun confirmClear() {
        panelDialogHost.showActionDialog(
            title = "Unset Nearest 100?",
            message = "Remove the current Nearest 100 reference?",
            actions = listOf(
                PanelDialogAction("Unset Nearest 100", PanelDialogActionRole.Destructive) { clear() },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun confirmSetReference(coordinate: LatLng, sourceTitle: String) {
        val gridReference = gridReference(coordinate)
        panelDialogHost.showActionDialog(
            title = "Confirm",
            message = "You are about to change Nearest 100 to $gridReference",
            actions = listOf(
                PanelDialogAction("Confirm") { setReference(coordinate, sourceTitle) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun setReference(coordinate: LatLng, sourceTitle: String) {
        val gridReference = gridReference(coordinate)
        nearestHundredState.setReference(
            latitude = coordinate.latitude,
            longitude = coordinate.longitude,
            gridReference = gridReference,
            sourceTitle = sourceTitle,
            peaks = peaks(),
            preferences = appPreferences,
        )
        refreshPeakMarkers()
        updateStatusView()
    }

    private fun clear() {
        nearestHundredState.clear(appPreferences)
        hillFilterState.removeClassification("L100")
        saveCurrentFilterSelections()
        refreshPeakMarkers()
        updateStatusView()
    }

    private fun gridReference(coordinate: LatLng): String =
        irishGridReferenceForCoordinate(coordinate.latitude, coordinate.longitude)
            ?: "%.5f, %.5f".format(Locale.getDefault(), coordinate.latitude, coordinate.longitude)
}
