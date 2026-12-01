package ie.baregps.worldwide

import ie.baregps.worldwide.core.WeatherForecast
import ie.baregps.worldwide.data.Peak
import org.maplibre.android.geometry.LatLng

class WeatherDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val weatherService: WeatherService,
    private val weatherDialogBuilder: WeatherDialogBuilder,
    private val mapCenter: () -> LatLng,
    private val peaks: () -> List<Peak>,
    private val runOnUiThread: (() -> Unit) -> Unit,
    private val showPanelDialog: (String, android.widget.LinearLayout.() -> Unit) -> Unit,
    private val showErrorDialog: (String, String, List<String>) -> Unit,
) {
    fun show() {
        val target = weatherService.targetFor(mapCenter(), peaks())
        val loadingDialog = panelDialogHost.showLoadingDialog(
            title = title(target.title),
            message = "Loading forecast...",
        )

        Thread {
            val result = runCatching {
                weatherService.fetchForecast(target.coordinate.latitude, target.coordinate.longitude)
            }
            runOnUiThread {
                loadingDialog.dismiss()
                result.onSuccess { forecast ->
                    showForecast(target.title, forecast)
                }.onFailure { error ->
                    showErrorDialog(
                        title(target.title),
                        "Unable to load forecast.",
                        listOf(error.localizedMessage ?: "The weather service did not return usable data."),
                    )
                }
            }
        }.start()
    }

    private fun showForecast(locationTitle: String, forecast: WeatherForecast) {
        showPanelDialog(title(locationTitle)) {
            weatherDialogBuilder.build(this, forecast)
        }
    }

    private fun title(locationTitle: String): String =
        "Weather\nVicinity of $locationTitle"
}
