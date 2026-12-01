package ie.baregps.worldwide

import ie.baregps.worldwide.data.BareGpsData
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview

class StartPlaceRouteQueryController(
    private val data: () -> BareGpsData,
    private val visibleProviders: () -> Set<StartPlaceProvider>,
    private val minimumRouteLengthMeters: () -> Double?,
) {
    fun nearestStartPlaces(peak: Peak): List<StartPlace> =
        StartPlaceRouteMatcher.nearestStartPlaces(
            peak = peak,
            data = data(),
            visibleProviders = visibleProviders(),
            minimumRouteLengthMeters = minimumRouteLengthMeters(),
        )

    fun nearestPeaks(start: StartPlace): List<Peak> =
        StartPlaceRouteMatcher.nearestPeaks(start, data().peaks)

    fun visibleStartPlaceCount(provider: StartPlaceProvider): Int =
        data().startPlaces.count { it.provider == provider && startPlacePassesRouteLengthFilter(it) }

    fun startPlacePassesRouteLengthFilter(start: StartPlace): Boolean =
        StartPlaceRouteMatcher.startPlacePassesRouteLengthFilter(
            start = start,
            data = data(),
            minimumRouteLengthMeters = minimumRouteLengthMeters(),
        )

    fun providerTrailsForStart(start: StartPlace, applyRouteLengthFilter: Boolean = true): List<TrailOverview> =
        StartPlaceRouteMatcher.providerTrailsForStart(
            start = start,
            data = data(),
            minimumRouteLengthMeters = minimumRouteLengthMeters().takeIf { applyRouteLengthFilter },
        )
}
