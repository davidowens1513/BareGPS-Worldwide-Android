package ie.baregps.worldwide.core

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import java.util.Locale

enum class SearchResultKind { Hill, Start, Place }

data class PlaceSearchItem(
    val name: String,
    val irishName: String,
    val county: String,
    val coordinate: GeoPoint,
) {
    val searchableText: String =
        listOf(name, irishName, county).joinToString(" ").lowercase(Locale.getDefault())
}

data class SearchResult(
    val title: String,
    val subtitle: String,
    val kind: SearchResultKind,
    val coordinate: GeoPoint,
)

object SearchCore {
    fun suggestions(
        rawQuery: String,
        filteredPeaks: List<Peak>,
        startPlaces: List<StartPlace>,
        places: List<PlaceSearchItem>,
        visibleProviders: Set<StartPlaceProvider>,
        startPlacePassesRouteLengthFilter: (StartPlace) -> Boolean = { true },
        limit: Int = 8,
    ): List<SearchResult> {
        val query = rawQuery.trim().lowercase(Locale.getDefault())
        if (query.length < 2) return emptyList()
        val hillMatches = filteredPeaks.asSequence()
            .filter { query in it.searchableText }
            .take(limit)
            .map {
                SearchResult(
                    title = it.name,
                    subtitle = "Hill",
                    kind = SearchResultKind.Hill,
                    coordinate = GeoPoint(it.latitude, it.longitude),
                )
            }
        val startMatches = startPlaces.asSequence()
            .filter { query in it.searchableText && it.provider in visibleProviders && startPlacePassesRouteLengthFilter(it) }
            .take(limit)
            .map {
                SearchResult(
                    title = it.displayName,
                    subtitle = "Start • ${it.provider.title}",
                    kind = SearchResultKind.Start,
                    coordinate = GeoPoint(it.latitude, it.longitude),
                )
            }
        val placeMatches = places.asSequence()
            .filter { query in it.searchableText }
            .take(limit)
            .map {
                SearchResult(
                    title = it.name,
                    subtitle = listOf("Place", it.county).filter { part -> part.isNotBlank() }.joinToString(" • "),
                    kind = SearchResultKind.Place,
                    coordinate = it.coordinate,
                )
            }
        return (hillMatches + startMatches + placeMatches)
            .sortedWith(compareBy<SearchResult> {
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
}
