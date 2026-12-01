package ie.baregps.ireland

import ie.baregps.ireland.data.Peak
import ie.baregps.ireland.data.StartPlace
import ie.baregps.ireland.data.StartPlaceProvider

class SearchSuggestionProvider(
    private val filteredPeaks: () -> List<Peak>,
    private val startPlaces: () -> List<StartPlace>,
    private val irelandPlaces: () -> List<IrelandPlace>,
    private val visibleStartPlaceProviders: () -> Set<StartPlaceProvider>,
    private val startPlacePassesRouteLengthFilter: (StartPlace) -> Boolean,
) {
    fun suggestions(rawQuery: String, limit: Int): List<SearchSuggestion> =
        SearchSuggestionBuilder.suggestions(
            rawQuery = rawQuery,
            filteredPeaks = filteredPeaks(),
            startPlaces = startPlaces(),
            irelandPlaces = irelandPlaces(),
            visibleStartPlaceProviders = visibleStartPlaceProviders(),
            startPlacePassesRouteLengthFilter = startPlacePassesRouteLengthFilter,
            limit = limit,
        )
}
