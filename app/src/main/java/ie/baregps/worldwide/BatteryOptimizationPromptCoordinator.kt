package ie.baregps.worldwide

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

object BatteryOptimizationWarningPolicy {
    fun shouldShow(warningWasShown: Boolean, ignoresBatteryOptimizations: Boolean): Boolean =
        !warningWasShown && !ignoresBatteryOptimizations
}

object BatteryOptimizationSettingsIntentFactory {
    fun resolvedIntent(context: Context): Intent {
        val packageUri = Uri.parse("package:${context.packageName}")
        val candidates = listOf(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri),
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri),
        )
        return candidates.firstOrNull { intent ->
            intent.resolveActivity(context.packageManager) != null
        } ?: candidates.last()
    }
}

class BatteryOptimizationPromptCoordinator(
    private val context: Context,
    private val panelDialogHost: PanelDialogHost,
    private val launchBatterySettings: (Intent) -> Unit,
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private var continueAfterSettings: (() -> Unit)? = null

    fun continueAfterWarning(onContinue: () -> Unit) {
        val warningWasShown = preferences.getBoolean(KEY_WARNING_WAS_SHOWN, false)
        val powerManager = context.getSystemService(PowerManager::class.java)
        val ignoresBatteryOptimizations = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        if (!BatteryOptimizationWarningPolicy.shouldShow(warningWasShown, ignoresBatteryOptimizations)) {
            onContinue()
            return
        }

        continueAfterSettings = onContinue
        panelDialogHost.showActionDialog(
            title = "Keep Recording with Screen Off",
            message = "Some Android phones may stop BareGPS while the screen is off. To prevent gaps in your recording, allow BareGPS to run without battery restrictions.",
            actions = listOf(
                PanelDialogAction("Open Battery Settings") {
                    markWarningShown()
                    launchBatterySettings(BatteryOptimizationSettingsIntentFactory.resolvedIntent(context))
                },
                PanelDialogAction("Not Now", PanelDialogActionRole.Cancel) {
                    markWarningShown()
                    continueNow()
                },
            ),
        )
    }

    fun handleSettingsReturn() {
        continueNow()
    }

    private fun continueNow() {
        val action = continueAfterSettings
        continueAfterSettings = null
        action?.invoke()
    }

    private fun markWarningShown() {
        preferences.edit().putBoolean(KEY_WARNING_WAS_SHOWN, true).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "battery_optimization_prompt"
        const val KEY_WARNING_WAS_SHOWN = "warningWasShown"
    }
}
