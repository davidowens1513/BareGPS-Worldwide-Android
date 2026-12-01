package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.WeatherCore
import ie.baregps.worldwide.core.WeatherForecast
import ie.baregps.worldwide.data.Peak
import org.maplibre.android.geometry.LatLng
import java.net.HttpURLConnection
import java.net.URL
import java.util.Date
import java.util.Locale

data class WeatherTarget(val title: String, val coordinate: LatLng)

class WeatherService {
    fun targetFor(center: LatLng, peaks: List<Peak>): WeatherTarget {
        val eastingNorthing = tm65IrishGridEastingNorthing(center.latitude, center.longitude)
        val gridReference = gridReferenceText(eastingNorthing?.first, eastingNorthing?.second)
        val title = WeatherTargetDisplay.titleForCenter(
            center = GeoPoint(center.latitude, center.longitude),
            peaks = peaks,
            gridReference = gridReference,
        )
        return WeatherTarget(title, center)
    }

    fun fetchForecast(latitude: Double, longitude: Double): WeatherForecast {
        val url = URL("http://openaccess.pf.api.met.ie/metno-wdb2ts/locationforecast?lat=${"%.6f".format(Locale.US, latitude)}&long=${"%.6f".format(Locale.US, longitude)}")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/xml,text/xml;q=0.9,*/*;q=0.8")
            setRequestProperty("User-Agent", "BareGPS-Worldwide-Android/1.0")
            connectTimeout = 20_000
            readTimeout = 20_000
        }
        connection.inputStream.use { input ->
            val parsed = WeatherCore.parseMetEireannForecast(input.bufferedReader().readText())
            return WeatherCore.buildForecast(parsed.first, parsed.second, now = Date())
        }
    }
}
