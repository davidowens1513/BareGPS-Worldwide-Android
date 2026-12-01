package ie.baregps.worldwide

import ie.baregps.worldwide.core.WeatherPoint
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class WeatherDisplayTest {
    @Test
    fun convertsWindSpeedToKnots() {
        assertEquals(10, WeatherDisplay.metersPerSecondToKnots(5.144))
    }

    @Test
    fun normalizesSymbolsAndDescriptions() {
        assertEquals("☔", WeatherDisplay.symbol("LightRain"))
        assertEquals("☀", WeatherDisplay.symbol("Fair"))
        assertEquals("Light Rain", WeatherDisplay.conditionDescription("Dark_LightRain"))
        assertEquals("Forecast", WeatherDisplay.conditionDescription(null))
    }

    @Test
    fun formatsCompassDirection() {
        assertEquals("N", WeatherDisplay.compassDirection(0.0))
        assertEquals("E", WeatherDisplay.compassDirection(90.0))
        assertEquals("W", WeatherDisplay.compassDirection(-90.0))
    }

    @Test
    fun gridRowsIncludeDateMarkersAndWeatherMetrics() {
        val rows = WeatherDisplay.gridRows(
            intervals = listOf(
                point("2026-02-16T23:00:00Z", symbolId = "Fair", windDirectionName = null),
                point("2026-02-17T00:00:00Z", symbolId = "LightRain", windDirectionName = "SW"),
            ),
            locale = Locale.US,
        ).associateBy { it.title }

        assertEquals(listOf("Mon 16", "Tue 17"), rows.getValue("").values)
        assertEquals(listOf("23:00", "00:00"), rows.getValue("Hour").values)
        assertEquals(listOf("☀", "☔"), rows.getValue("Symbol").values)
        assertEquals(listOf("1.2", "-"), rows.getValue("Rain (mm)").values)
        assertEquals(listOf("41%", "-"), rows.getValue("Rain %").values)
        assertEquals(listOf("10", "10"), rows.getValue("Wind (kts)").values)
        assertEquals(listOf("E", "SW"), rows.getValue("Wind Dir").values)
        assertEquals(listOf("20%", "-"), rows.getValue("Low cld %").values)
    }

    private fun point(timestamp: String, symbolId: String?, windDirectionName: String?): WeatherPoint =
        WeatherPoint(
            time = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(timestamp)!!,
            temperatureC = 6.4,
            windDirectionDegrees = 90.0,
            windDirectionName = windDirectionName,
            windSpeedMps = 5.144,
            windGustMps = null,
            pressureHPa = 1008.0,
            lowCloudPercent = if (symbolId == "Fair") 20.0 else null,
            mediumCloudPercent = null,
            highCloudPercent = null,
            precipitationMm = if (symbolId == "Fair") 1.2 else null,
            precipitationProbabilityPercent = if (symbolId == "Fair") 40.6 else null,
            symbolId = symbolId,
        )
}
