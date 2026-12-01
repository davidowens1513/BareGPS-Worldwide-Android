package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import org.maplibre.android.geometry.LatLng
import java.util.Locale

object SearchSuggestionBuilder {
    fun suggestions(
        rawQuery: String,
        filteredPeaks: List<Peak>,
        startPlaces: List<StartPlace>,
        irelandPlaces: List<IrelandPlace>,
        visibleStartPlaceProviders: Set<StartPlaceProvider>,
        startPlacePassesRouteLengthFilter: (StartPlace) -> Boolean,
        limit: Int,
    ): List<SearchSuggestion> {
        val query = rawQuery.trim().lowercase(Locale.getDefault())
        if (query.length < 2) return emptyList()
        val hillMatches = filteredPeaks
            .asSequence()
            .filter { query in it.searchableText }
            .take(limit)
            .map {
                SearchSuggestion(
                    title = it.name,
                    subtitle = "Hill • ${AppFormatters.compactElevation(it.heightM)} • ${it.rangeName}",
                    kind = SearchKind.Hill,
                    coordinate = LatLng(it.latitude, it.longitude),
                    peak = it,
                )
            }
        val startMatches = startPlaces
            .asSequence()
            .filter {
                query in it.searchableText &&
                    it.provider in visibleStartPlaceProviders &&
                    startPlacePassesRouteLengthFilter(it)
            }
            .take(limit)
            .map {
                SearchSuggestion(
                    title = startPlaceDisplayTitle(it),
                    subtitle = "Start • ${AppFormatters.placeDataSourceName(it.provider)}",
                    kind = SearchKind.Start,
                    coordinate = LatLng(it.latitude, it.longitude),
                    start = it,
                )
            }
        val placeMatches = irelandPlaces
            .asSequence()
            .filter { query in it.searchableText }
            .take(limit)
            .map {
                SearchSuggestion(
                    title = it.name,
                    subtitle = it.subtitle,
                    kind = SearchKind.Place,
                    coordinate = it.coordinate,
                    place = it,
                )
            }
        return (hillMatches + startMatches + placeMatches)
            .sortedWith(compareBy<SearchSuggestion> {
                val name = it.title.lowercase(Locale.getDefault())
                when {
                    name == query -> 0
                    name.startsWith(query) -> 1
                    else -> 2
                }
            }.thenBy { it.title })
            .take(limit)
            .toList()
    }

    fun startPlaceDisplayTitle(start: StartPlace): String {
        val title = start.longName.ifBlank { shortDisplayName(start) }.trim()
        val suffix = " (Secondary)"
        if (!title.endsWith(suffix)) return title
        val beforeSuffix = title.dropLast(suffix.length).trim()
        return if (beforeSuffix.contains("Secondary", ignoreCase = true)) beforeSuffix else title
    }

    private fun shortDisplayName(start: StartPlace): String {
        if (start.provider == StartPlaceProvider.Coillte) {
            val trimmed = start.longName.trim()
            listOf(" (Start)", " (Finish)").firstOrNull { trimmed.endsWith(it) }?.let { suffix ->
                return trimmed.dropLast(suffix.length).trim()
            }
        }
        return start.nameOnMap.ifBlank { start.longName }
    }
}

data class SearchSelectionPresentation(
    val zoom: Double,
    val opensCallout: Boolean,
    val clearsActiveCallout: Boolean,
)

object SearchSelectionDisplay {
    fun presentation(kind: SearchKind, maximumUsableZoom: Double): SearchSelectionPresentation =
        when (kind) {
            SearchKind.Hill,
            SearchKind.Start -> SearchSelectionPresentation(
                zoom = 14.0.coerceAtMost(maximumUsableZoom),
                opensCallout = true,
                clearsActiveCallout = false,
            )
            SearchKind.Place -> SearchSelectionPresentation(
                zoom = 13.0.coerceAtMost(maximumUsableZoom),
                opensCallout = false,
                clearsActiveCallout = true,
            )
        }
}
