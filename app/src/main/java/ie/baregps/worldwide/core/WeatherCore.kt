package ie.baregps.worldwide.core

import org.w3c.dom.Element
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource
import kotlin.math.abs

data class WeatherInstant(
    val time: Date,
    val temperatureC: Double,
    val windDirectionDegrees: Double,
    val windDirectionName: String?,
    val windSpeedMps: Double,
    val windGustMps: Double?,
    val pressureHPa: Double?,
    val lowCloudPercent: Double?,
    val mediumCloudPercent: Double?,
    val highCloudPercent: Double?,
)

data class WeatherPeriod(
    val start: Date,
    val end: Date,
    val precipitationMm: Double?,
    val precipitationProbabilityPercent: Double?,
    val symbolId: String?,
)

data class WeatherPoint(
    val time: Date,
    val temperatureC: Double,
    val windDirectionDegrees: Double,
    val windDirectionName: String?,
    val windSpeedMps: Double,
    val windGustMps: Double?,
    val pressureHPa: Double?,
    val lowCloudPercent: Double?,
    val mediumCloudPercent: Double?,
    val highCloudPercent: Double?,
    val precipitationMm: Double?,
    val precipitationProbabilityPercent: Double?,
    val symbolId: String?,
)

data class WeatherForecast(val current: WeatherPoint, val intervals: List<WeatherPoint>)

object WeatherCore {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun parseMetEireannForecast(xml: String): Pair<List<WeatherInstant>, List<WeatherPeriod>> {
        val documentBuilderFactory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            enableFeatureIfSupported("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val document = documentBuilderFactory.newDocumentBuilder()
            .parse(InputSource(StringReader(xml)))

        val instants = mutableListOf<WeatherInstant>()
        val periods = mutableListOf<WeatherPeriod>()
        document.getElementsByTagName("time").asElements().forEach { time ->
            val from = time.getAttribute("from").takeIf { it.isNotBlank() }?.let(isoFormat::parse) ?: return@forEach
            val to = time.getAttribute("to").takeIf { it.isNotBlank() }?.let(isoFormat::parse) ?: return@forEach
            if (from == to) {
                val temperature = time.first("temperature")?.getAttribute("value")?.toDoubleOrNull()
                val windDirection = time.first("windDirection")
                val windSpeed = time.first("windSpeed")?.getAttribute("mps")?.toDoubleOrNull()
                if (temperature != null && windDirection != null && windSpeed != null) {
                    instants += WeatherInstant(
                        time = to,
                        temperatureC = temperature,
                        windDirectionDegrees = windDirection.getAttribute("deg").toDoubleOrNull() ?: 0.0,
                        windDirectionName = windDirection.getAttribute("name").takeIf { it.isNotBlank() },
                        windSpeedMps = windSpeed,
                        windGustMps = time.first("windGust")?.getAttribute("mps")?.toDoubleOrNull(),
                        pressureHPa = time.first("pressure")?.getAttribute("value")?.toDoubleOrNull(),
                        lowCloudPercent = time.first("lowClouds")?.getAttribute("percent")?.toDoubleOrNull(),
                        mediumCloudPercent = time.first("mediumClouds")?.getAttribute("percent")?.toDoubleOrNull(),
                        highCloudPercent = time.first("highClouds")?.getAttribute("percent")?.toDoubleOrNull(),
                    )
                }
            } else if (from.before(to)) {
                val precipitation = time.first("precipitation")
                periods += WeatherPeriod(
                    start = from,
                    end = to,
                    precipitationMm = precipitation?.getAttribute("value")?.toDoubleOrNull(),
                    precipitationProbabilityPercent = precipitation?.getAttribute("probability")?.toDoubleOrNull(),
                    symbolId = time.first("symbol")?.getAttribute("id")?.takeIf { it.isNotBlank() },
                )
            }
        }
        return instants.sortedBy { it.time } to periods.sortedBy { it.end }
    }

    fun buildForecast(instants: List<WeatherInstant>, periods: List<WeatherPeriod>, now: Date = Date()): WeatherForecast {
        require(instants.isNotEmpty()) { "The weather service did not provide enough forecast data." }
        val currentInstant = instants.firstOrNull { !it.time.before(now) } ?: instants.first()
        val current = weatherPoint(currentInstant, periods.periodEndingAt(currentInstant.time))
        val intervals = mutableListOf<WeatherPoint>()
        val calendar = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val targetHours = (1..12).toList() + listOf(15, 18, 21, 24)
        targetHours.forEach { hour ->
            calendar.time = currentInstant.time
            calendar.add(java.util.Calendar.HOUR_OF_DAY, hour)
            val target = calendar.time
            val instant = instants.minByOrNull { abs(it.time.time - target.time) }
            if (instant != null && abs(instant.time.time - target.time) < 1_800_000L) {
                intervals += weatherPoint(instant, periods.periodEndingAt(instant.time))
            }
        }
        return WeatherForecast(current, intervals.distinctBy { it.time })
    }

    private fun weatherPoint(instant: WeatherInstant, period: WeatherPeriod?): WeatherPoint =
        WeatherPoint(
            time = instant.time,
            temperatureC = instant.temperatureC,
            windDirectionDegrees = instant.windDirectionDegrees,
            windDirectionName = instant.windDirectionName,
            windSpeedMps = instant.windSpeedMps,
            windGustMps = instant.windGustMps,
            pressureHPa = instant.pressureHPa,
            lowCloudPercent = instant.lowCloudPercent,
            mediumCloudPercent = instant.mediumCloudPercent,
            highCloudPercent = instant.highCloudPercent,
            precipitationMm = period?.precipitationMm,
            precipitationProbabilityPercent = period?.precipitationProbabilityPercent,
            symbolId = period?.symbolId,
        )

    private fun List<WeatherPeriod>.periodEndingAt(date: Date): WeatherPeriod? =
        firstOrNull { abs(it.end.time - date.time) < 60_000L }

    private fun Element.first(tagName: String): Element? =
        getElementsByTagName(tagName).item(0) as? Element

    private fun org.w3c.dom.NodeList.asElements(): List<Element> =
        (0 until length).mapNotNull { item(it) as? Element }

    private fun DocumentBuilderFactory.enableFeatureIfSupported(feature: String, value: Boolean) {
        runCatching { setFeature(feature, value) }
    }
}
