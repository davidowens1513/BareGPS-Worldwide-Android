package ie.baregps.worldwide

import android.content.Context
import android.location.Geocoder
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import org.maplibre.android.geometry.LatLng
import java.io.IOException
import java.net.HttpURLConnection
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.net.URL
import javax.net.ssl.SSLException
import java.nio.charset.StandardCharsets
import java.util.LinkedHashMap
import java.util.Locale
import java.util.concurrent.Executors

class SearchSuggestionProvider(
    context: Context,
    private val apiKey: String = BuildConfig.GEOAPIFY_API_KEY,
) {
    private val androidGeocoder = Geocoder(context.applicationContext, Locale.getDefault())
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val cache = object : LinkedHashMap<String, List<SearchSuggestion>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<SearchSuggestion>>?): Boolean = size > 64
    }

    fun search(rawQuery: String, limit: Int, completion: (List<SearchSuggestion>, String?) -> Unit) =
        request(rawQuery, limit, GeoapifyRequestKind.Search, completion)

    fun autocomplete(rawQuery: String, limit: Int, completion: (List<SearchSuggestion>, String?) -> Unit) =
        request(rawQuery, limit, GeoapifyRequestKind.Autocomplete, completion)

    private fun request(
        rawQuery: String,
        limit: Int,
        requestKind: GeoapifyRequestKind,
        completion: (List<SearchSuggestion>, String?) -> Unit,
    ) {
        val query = rawQuery.trim()
        if (query.length < 2) {
            completion(emptyList(), null)
            return
        }
        if (apiKey.isBlank()) {
            completion(emptyList(), "Place search is not configured.")
            return
        }
        val cacheKey = "${requestKind.path}|${query.lowercase(Locale.ROOT)}"
        synchronized(cache) { cache[cacheKey] }?.let { cached ->
            completion(cached.take(limit), null)
            return
        }

        executor.execute {
            val result = runCatching { requestWithFallback(query, limit.coerceIn(1, 20), requestKind) }
            mainHandler.post {
                result.fold(
                    onSuccess = { suggestions ->
                        synchronized(cache) { cache[cacheKey] = suggestions }
                        completion(suggestions, null)
                    },
                    onFailure = { failure -> completion(emptyList(), SearchFailureMessage.forThrowable(failure)) },
                )
            }
        }
    }

    private fun requestWithFallback(
        query: String,
        limit: Int,
        requestKind: GeoapifyRequestKind,
    ): List<SearchSuggestion> =
        try {
            requestGeoapify(query, limit, requestKind)
        } catch (failure: SearchProviderException) {
            if (failure.failure != SearchProviderFailure.DailyLimit) throw failure
            androidGeocoderSearch(query, limit).ifEmpty { throw failure }
        }

    private fun requestGeoapify(
        query: String,
        limit: Int,
        requestKind: GeoapifyRequestKind,
    ): List<SearchSuggestion> {
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        val encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8.name())
        val language = Locale.getDefault().language.takeIf { it.isNotBlank() } ?: "en"
        val endpoint = "https://api.geoapify.com/v1/geocode/${requestKind.path}" +
            "?text=$encodedQuery&format=json&limit=$limit&lang=$language&apiKey=$encodedKey"
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "BareGPS-Worldwide-Android/${BuildConfig.VERSION_NAME}")
            when (val status = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> connection.inputStream.bufferedReader().use { reader ->
                    GeoapifySearchParser.parse(reader.readText(), query)
                }
                429 -> throw SearchProviderException(SearchProviderFailure.DailyLimit)
                HttpURLConnection.HTTP_CLIENT_TIMEOUT ->
                    throw SearchProviderException(SearchProviderFailure.Network)
                HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN ->
                    throw SearchProviderException(SearchProviderFailure.Configuration)
                in 500..599 -> throw SearchProviderException(SearchProviderFailure.Service, "HTTP $status")
                else -> throw SearchProviderException(SearchProviderFailure.Service, "HTTP $status")
            }
        } finally {
            connection.disconnect()
        }
    }

    @Suppress("DEPRECATION")
    private fun androidGeocoderSearch(query: String, limit: Int): List<SearchSuggestion> =
        androidGeocoder.getFromLocationName(query, limit).orEmpty().mapNotNull { address ->
            if (!address.hasLatitude() || !address.hasLongitude()) return@mapNotNull null
            val title = listOf(address.featureName, address.locality, address.subAdminArea, address.adminArea, address.countryName)
                .firstOrNull { !it.isNullOrBlank() } ?: query
            val subtitle = listOf(address.locality, address.adminArea, address.countryName)
                .filterNotNull()
                .filter { it.isNotBlank() && !it.equals(title, ignoreCase = true) }
                .distinct()
                .joinToString(", ")
            SearchSuggestion(
                title = title,
                subtitle = subtitle.ifBlank { "Place" },
                coordinate = LatLng(address.latitude, address.longitude),
                source = SearchSuggestionSource.AndroidGeocoder,
            )
        }.distinctBy { "${it.title}|${it.coordinate.latitude}|${it.coordinate.longitude}" }

    fun close() {
        executor.shutdownNow()
    }
}

internal enum class GeoapifyRequestKind(val path: String) {
    Search("search"),
    Autocomplete("autocomplete"),
}

internal enum class SearchProviderFailure { DailyLimit, Configuration, Network, Service }

internal class SearchProviderException(
    val failure: SearchProviderFailure,
    message: String? = null,
) : IOException(message)

internal object SearchFailureMessage {
    fun forThrowable(throwable: Throwable): String {
        val failure = when (throwable) {
            is SearchProviderException -> throwable.failure
            is UnknownHostException,
            is SocketTimeoutException,
            is ConnectException,
            is NoRouteToHostException,
            is SSLException -> SearchProviderFailure.Network
            is IOException -> SearchProviderFailure.Network
            else -> SearchProviderFailure.Service
        }
        return when (failure) {
            SearchProviderFailure.DailyLimit ->
                "Place search has reached today's free limit and Android search is unavailable. Enter coordinates or try again tomorrow."
            SearchProviderFailure.Configuration ->
                "Place search is not configured correctly."
            SearchProviderFailure.Network ->
                "Place search needs an internet connection. Enter coordinates or try again when connected."
            SearchProviderFailure.Service ->
                "Place search is temporarily unavailable. Enter coordinates or try again later."
        }
    }
}

internal object GeoapifySearchParser {
    fun parse(payload: String, fallbackQuery: String): List<SearchSuggestion> {
        val results = JSONObject(payload).optJSONArray("results") ?: return emptyList()
        return buildList {
            for (index in 0 until results.length()) {
                val result = results.optJSONObject(index) ?: continue
                val latitude = result.optDouble("lat", Double.NaN)
                val longitude = result.optDouble("lon", Double.NaN)
                if (!latitude.isFinite() || !longitude.isFinite()) continue

                val title = firstNonBlank(
                    result.optString("name"),
                    result.optString("address_line1"),
                    result.optString("city"),
                    result.optString("town"),
                    result.optString("village"),
                    result.optString("formatted"),
                    fallbackQuery,
                )
                val subtitle = listOf(
                    result.optString("city"),
                    result.optString("town"),
                    result.optString("village"),
                    result.optString("county"),
                    result.optString("state"),
                    result.optString("country"),
                ).filter { it.isNotBlank() && !it.equals(title, ignoreCase = true) }
                    .distinctBy { it.lowercase(Locale.ROOT) }
                    .joinToString(", ")
                    .ifBlank { result.optString("address_line2").ifBlank { "Place" } }

                add(
                    SearchSuggestion(
                        title = title,
                        subtitle = subtitle,
                        coordinate = LatLng(latitude, longitude),
                        source = SearchSuggestionSource.Geoapify,
                    ),
                )
            }
        }.distinctBy { "${it.title.lowercase(Locale.ROOT)}|${it.coordinate.latitude}|${it.coordinate.longitude}" }
    }

    private fun firstNonBlank(vararg values: String): String = values.first { it.isNotBlank() }
}
