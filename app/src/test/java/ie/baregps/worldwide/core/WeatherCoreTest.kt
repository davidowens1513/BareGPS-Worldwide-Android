package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class WeatherCoreTest {
    @Test
    fun parsesMetEireannInstantAndPeriodBlocks() {
        val xml = forecastXml()

        val parsed = WeatherCore.parseMetEireannForecast(xml)

        assertEquals(3, parsed.first.size)
        assertEquals(2, parsed.second.size)
        assertEquals(8.0, parsed.first.first().temperatureC, 0.1)
        assertEquals("Rain", parsed.second.first().symbolId)
    }

    @Test
    fun buildsForecastUsingNextAvailableInstant() {
        val (instants, periods) = WeatherCore.parseMetEireannForecast(forecastXml())
        val now = utc("2026-09-29T09:30:00Z")

        val forecast = WeatherCore.buildForecast(instants, periods, now)

        assertEquals(utc("2026-09-29T10:00:00Z"), forecast.current.time)
        assertEquals(8.0, forecast.current.temperatureC, 0.1)
        assertEquals(2, forecast.intervals.size)
        assertTrue(forecast.intervals.first().time.after(forecast.current.time))
    }

    private fun forecastXml(): String = """
        <weatherdata>
          <product>
            <time from="2026-09-29T10:00:00Z" to="2026-09-29T10:00:00Z">
              <location>
                <temperature value="8.0" />
                <windDirection deg="270" name="W" />
                <windSpeed mps="5.0" />
                <windGust mps="9.0" />
                <pressure value="1009" />
                <lowClouds percent="40" />
              </location>
            </time>
            <time from="2026-09-29T10:00:00Z" to="2026-09-29T11:00:00Z">
              <location>
                <precipitation value="1.2" probability="60" />
                <symbol id="Rain" />
              </location>
            </time>
            <time from="2026-09-29T11:00:00Z" to="2026-09-29T11:00:00Z">
              <location>
                <temperature value="9.0" />
                <windDirection deg="280" name="W" />
                <windSpeed mps="6.0" />
              </location>
            </time>
            <time from="2026-09-29T11:00:00Z" to="2026-09-29T12:00:00Z">
              <location>
                <precipitation value="0.4" probability="30" />
                <symbol id="Cloud" />
              </location>
            </time>
            <time from="2026-09-29T12:00:00Z" to="2026-09-29T12:00:00Z">
              <location>
                <temperature value="10.0" />
                <windDirection deg="290" name="WNW" />
                <windSpeed mps="7.0" />
              </location>
            </time>
          </product>
        </weatherdata>
    """.trimIndent()

    private fun utc(raw: String) =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(raw)!!
}
