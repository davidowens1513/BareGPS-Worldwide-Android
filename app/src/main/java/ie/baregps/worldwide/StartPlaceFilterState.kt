package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider

class StartPlaceFilterState {
    private val mutableVisibleProviders = mutableSetOf(StartPlaceProvider.MountainViews)

    val visibleProviders: Set<StartPlaceProvider>
        get() = mutableVisibleProviders

    var routeLengthFilter: StartPlaceRouteLengthFilter = StartPlaceRouteLengthFilter.Off
        private set

    val minimumRouteLengthMeters: Double?
        get() = routeLengthFilter.minimumLengthMeters

    fun load(preferences: AppPreferences) {
        mutableVisibleProviders.replaceWith(preferences.loadVisibleStartPlaceProviders())
        routeLengthFilter = preferences.loadStartPlaceRouteLengthFilter()
    }

    fun toggleProvider(provider: StartPlaceProvider) {
        if (provider in mutableVisibleProviders) {
            mutableVisibleProviders.remove(provider)
        } else {
            mutableVisibleProviders.add(provider)
        }
    }

    fun selectRouteLengthFilter(filter: StartPlaceRouteLengthFilter) {
        routeLengthFilter = filter
    }

    fun isProviderVisible(provider: StartPlaceProvider): Boolean =
        provider in mutableVisibleProviders

    fun saveVisibleProviders(preferences: AppPreferences) {
        preferences.saveVisibleStartPlaceProviders(mutableVisibleProviders.toSet())
    }

    fun saveRouteLengthFilter(preferences: AppPreferences) {
        preferences.saveStartPlaceRouteLengthFilter(routeLengthFilter)
    }

    private fun <T> MutableSet<T>.replaceWith(values: Set<T>) {
        clear()
        addAll(values)
    }
}
