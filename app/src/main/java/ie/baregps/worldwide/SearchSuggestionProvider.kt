package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider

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
