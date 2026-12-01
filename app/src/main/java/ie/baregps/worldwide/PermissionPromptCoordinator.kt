package ie.baregps.worldwide

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

class PermissionPromptCoordinator(
    private val context: Context,
    private val panelDialogHost: PanelDialogHost,
    private val launchLocationPermission: () -> Unit,
    private val launchNotificationPermission: () -> Unit,
    private val onDefaultLocationGranted: () -> Unit,
    private val onLocationPermissionGranted: () -> Unit,
) {
    private var locationPermissionAction: (() -> Unit)? = null
    private var notificationPermissionAction: (() -> Unit)? = null

    fun hasFineLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun hasRecordingNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun requestLocation(title: String, message: String, onGranted: () -> Unit) {
        locationPermissionAction = onGranted
        panelDialogHost.showActionDialog(
            title = title,
            message = message,
            actions = listOf(
                PanelDialogAction("Continue") {
                    launchLocationPermission()
                },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {
                    locationPermissionAction = null
                },
            ),
        )
    }

    fun requestRecordingNotification(title: String, message: String, onGranted: () -> Unit) {
        notificationPermissionAction = onGranted
        panelDialogHost.showActionDialog(
            title = title,
            message = message,
            actions = listOf(
                PanelDialogAction("Continue") {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launchNotificationPermission()
                    } else {
                        invokeNotificationAction()
                    }
                },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {
                    notificationPermissionAction = null
                },
            ),
        )
    }

    fun handleLocationPermissionResult(granted: Boolean) {
        if (granted) {
            val action = locationPermissionAction
            locationPermissionAction = null
            onLocationPermissionGranted()
            action?.invoke() ?: onDefaultLocationGranted()
        } else {
            locationPermissionAction = null
            panelDialogHost.showMessageDialog(
                title = "Location Off",
                message = "Location permission was not granted.",
                body = listOf("The offline map, search, hill lists, waypoints, GPX import, and saved GPX files still work. Enable location in Android Settings to use current position, Go To, Nearest 100 from current position, and GPX recording."),
            )
        }
    }

    fun handleNotificationPermissionResult(granted: Boolean) {
        if (granted) {
            invokeNotificationAction()
        } else {
            notificationPermissionAction = null
            panelDialogHost.showMessageDialog(
                title = "Notifications Off",
                message = "Notification permission was not granted.",
                body = listOf("Android needs the recording notification so BareGPS can keep GPX recording running while the app is in the background. Enable notifications in Android Settings, then start recording again."),
            )
        }
    }

    private fun invokeNotificationAction() {
        val action = notificationPermissionAction
        notificationPermissionAction = null
        action?.invoke()
    }
}
