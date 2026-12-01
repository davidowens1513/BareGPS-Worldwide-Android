package ie.baregps.worldwide

import ie.baregps.worldwide.core.WeatherPoint
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

data class WeatherGridRow(val title: String, val values: List<String>)

object WeatherDisplay {
    fun metersPerSecondToKnots(mps: Double): Int = (mps * 1.943844).roundToInt()

    fun symbol(symbolId: String?): String {
        val normalized = symbolId.orEmpty().lowercase(Locale.getDefault())
        return when {
            "thunder" in normalized -> "⛈"
            "snow" in normalized -> "☃"
            "sleet" in normalized -> "🌨"
            "rain" in normalized || "drizzle" in normalized -> "☔"
            "sun" in normalized || "clear" in normalized || "fair" in normalized -> "☀"
            "cloud" in normalized -> "☁"
            else -> "☁"
        }
    }

    fun conditionDescription(symbolId: String?): String {
        val cleaned = symbolId.orEmpty()
            .replace("Dark_", "")
            .replace("_", " ")
        if (cleaned.isBlank()) return "Forecast"
        return cleaned.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.lowercase(Locale.getDefault()).replaceFirstChar { it.uppercase(Locale.getDefault()) }
            }
    }

    fun compassDirection(degrees: Double): String {
        val directions = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val index = ((normalized + 11.25) / 22.5).toInt() % directions.size
        return directions[index]
    }

    fun gridRows(intervals: List<WeatherPoint>, locale: Locale = Locale.getDefault()): List<WeatherGridRow> {
        val hourFormat = SimpleDateFormat("HH:mm", locale)
        val dateFormat = SimpleDateFormat("EEE d", locale)
        val dayKeyFormat = SimpleDateFormat("yyyyMMdd", locale)
        var previousDayKey: String? = null
        val dateMarkers = intervals.map { point ->
            val dayKey = dayKeyFormat.format(point.time)
            if (previousDayKey == null || previousDayKey != dayKey) {
                previousDayKey = dayKey
                dateFormat.format(point.time)
            } else {
                ""
            }
        }
        return listOf(
            WeatherGridRow("", dateMarkers),
            WeatherGridRow("Hour", intervals.map { hourFormat.format(it.time) }),
            WeatherGridRow("Symbol", intervals.map { symbol(it.symbolId) }),
            WeatherGridRow("Rain (mm)", intervals.map { it.precipitationMm?.let { rain -> "%.1f".format(locale, rain) } ?: "-" }),
            WeatherGridRow("Rain %", intervals.map { it.precipitationProbabilityPercent?.roundToInt()?.let { pct -> "$pct%" } ?: "-" }),
            WeatherGridRow("Temp (C)", intervals.map { it.temperatureC.roundToInt().toString() }),
            WeatherGridRow("Pressure", intervals.map { it.pressureHPa?.roundToInt()?.toString() ?: "-" }),
            WeatherGridRow("Wind (kts)", intervals.map { metersPerSecondToKnots(it.windSpeedMps).toString() }),
            WeatherGridRow("Gust (kts)", intervals.map { it.windGustMps?.let { gust -> metersPerSecondToKnots(gust).toString() } ?: "-" }),
            WeatherGridRow("Wind Dir", intervals.map { it.windDirectionName ?: compassDirection(it.windDirectionDegrees) }),
            WeatherGridRow("Low cld %", intervals.map { it.lowCloudPercent?.roundToInt()?.let { pct -> "$pct%" } ?: "-" }),
            WeatherGridRow("Mid cld %", intervals.map { it.mediumCloudPercent?.roundToInt()?.let { pct -> "$pct%" } ?: "-" }),
            WeatherGridRow("High cld %", intervals.map { it.highCloudPercent?.roundToInt()?.let { pct -> "$pct%" } ?: "-" }),
        )
    }
}
