package ie.baregps.worldwide

import android.content.Context
import android.location.Geocoder
import android.os.Handler
import android.os.Looper
import org.maplibre.android.geometry.LatLng
import java.util.Locale
import java.util.concurrent.Executors

class SearchSuggestionProvider(context: Context) {
    private val geocoder = Geocoder(context.applicationContext, Locale.getDefault())
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun search(rawQuery: String, limit: Int, completion: (List<SearchSuggestion>, String?) -> Unit) {
        val query = rawQuery.trim()
        if (query.length < 2) {
            completion(emptyList(), null)
            return
        }
        executor.execute {
            val result = runCatching {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, limit).orEmpty().mapNotNull { address ->
                    if (!address.hasLatitude() || !address.hasLongitude()) return@mapNotNull null
                    val title = listOf(address.featureName, address.locality, address.subAdminArea, address.adminArea, address.countryName)
                        .firstOrNull { !it.isNullOrBlank() } ?: query
                    val subtitle = listOf(address.locality, address.adminArea, address.countryName)
                        .filterNotNull().filter { it.isNotBlank() && !it.equals(title, ignoreCase = true) }.distinct().joinToString(", ")
                    SearchSuggestion(
                        title = title,
                        subtitle = subtitle.ifBlank { "Place" },
                        kind = SearchKind.Place,
                        coordinate = LatLng(address.latitude, address.longitude),
                    )
                }.distinctBy { "${it.title}|${it.coordinate.latitude}|${it.coordinate.longitude}" }
            }
            mainHandler.post {
                result.fold(
                    onSuccess = { completion(it, null) },
                    onFailure = { completion(emptyList(), "Place search needs an internet connection. Try again when connected.") },
                )
            }
        }
    }

    fun close() {
        executor.shutdownNow()
    }
}
