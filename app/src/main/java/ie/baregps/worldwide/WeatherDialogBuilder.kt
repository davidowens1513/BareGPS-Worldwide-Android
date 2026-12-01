package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import ie.baregps.worldwide.core.WeatherForecast
import java.util.Locale
import kotlin.math.roundToInt

class WeatherDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val weatherGridBuilder: WeatherGridBuilder,
    private val blue: Int,
    private val openUri: (String) -> Unit,
) {
    fun build(parent: LinearLayout, forecast: WeatherForecast) {
        parent.card {
            weatherCurrentHeading("${WeatherDisplay.symbol(forecast.current.symbolId)}  ${"%.1f".format(Locale.getDefault(), forecast.current.temperatureC)}°C")
            weatherConditionText(WeatherDisplay.conditionDescription(forecast.current.symbolId))
            muted(
                "Wind ${WeatherDisplay.metersPerSecondToKnots(forecast.current.windSpeedMps)} kts ${forecast.current.windDirectionDegrees.roundToInt()}° ${forecast.current.windDirectionName ?: WeatherDisplay.compassDirection(forecast.current.windDirectionDegrees)}",
                11.5f,
                bold = true,
            )
            forecast.current.pressureHPa?.let { muted("Pressure ${it.roundToInt()} hPa", 11.5f, bold = true) }
            forecast.current.precipitationMm?.let { muted("Rain next hour ${"%.1f".format(Locale.getDefault(), it)} mm", 11.5f, bold = true) }
        }
        parent.heading("Next 24 Hours")
        parent.card {
            weatherGridBuilder.build(forecast.intervals)?.let { grid ->
                addView(grid, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            } ?: bodyText("No interval forecast supplied.")
        }
        parent.addView(
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(8))
                addView(TextView(context).apply {
                    text = "Data from Met Éireann."
                    textSize = 13f
                    setTextColor(Color.rgb(140, 140, 145))
                    gravity = Gravity.CENTER_VERTICAL
                })
                addView(TextView(context).apply {
                    text = "License"
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(blue)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(8), 0, 0, 0)
                    setOnClickListener { openUri("https://www.met.ie/about-us/specialised-services/open-data") }
                })
            }
        )
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, dp(12))
        }
    }

    private fun LinearLayout.heading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setPadding(0, dp(10), 0, dp(6))
        })
    }

    private fun LinearLayout.weatherCurrentHeading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(4), 0, dp(2))
        })
    }

    private fun LinearLayout.weatherConditionText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_HORIZONTAL
            includeFontPadding = false
            setPadding(0, dp(1), 0, dp(3))
        })
    }

    private fun LinearLayout.muted(text: String, size: Float, bold: Boolean) {
        addView(TextView(context).apply {
            this.text = text
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(Color.rgb(90, 90, 96))
            gravity = Gravity.CENTER_HORIZONTAL
            includeFontPadding = false
            setPadding(0, dp(1), 0, dp(1))
        })
    }

    private fun LinearLayout.bodyText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(80, 80, 86))
            gravity = Gravity.START
            setLineSpacing(dp(1).toFloat(), 1.0f)
            setPadding(0, dp(2), 0, dp(4))
        })
    }
}
