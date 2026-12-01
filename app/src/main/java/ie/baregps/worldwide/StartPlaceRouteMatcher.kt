package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters
import ie.baregps.worldwide.data.BareGpsData
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview
import java.util.Locale

object StartPlaceRouteMatcher {
    fun nearestStartPlaces(
        peak: Peak,
        data: BareGpsData,
        visibleProviders: Set<StartPlaceProvider>,
        minimumRouteLengthMeters: Double?,
    ): List<StartPlace> =
        data.startPlaces
            .filter { start ->
                start.provider in visibleProviders &&
                    startPlacePassesRouteLengthFilter(start, data, minimumRouteLengthMeters) &&
                    distanceMeters(peak.latitude, peak.longitude, start.latitude, start.longitude) <= 6_000.0
            }
            .sortedWith(compareBy<StartPlace> {
                distanceMeters(peak.latitude, peak.longitude, it.latitude, it.longitude)
            }.thenBy { shortDisplayName(it).lowercase(Locale.getDefault()) })
            .take(8)

    fun nearestPeaks(start: StartPlace, peaks: List<Peak>): List<Peak> =
        peaks
            .map { peak -> peak to distanceMeters(start.latitude, start.longitude, peak.latitude, peak.longitude) }
            .filter { (_, distance) -> distance <= 6_000.0 }
            .sortedWith(compareBy<Pair<Peak, Double>> { it.second }.thenBy { it.first.name.lowercase(Locale.getDefault()) })
            .take(6)
            .map { it.first }

    fun startPlacePassesRouteLengthFilter(
        start: StartPlace,
        data: BareGpsData,
        minimumRouteLengthMeters: Double?,
    ): Boolean {
        if (minimumRouteLengthMeters == null) return true
        if (start.provider == StartPlaceProvider.MountainViews) return true
        val trails = providerTrailsForStart(start, data, minimumRouteLengthMeters = null)
        if (trails.isEmpty()) return true
        return trails.any { routeLengthPassesFilter(it.lengthMeters, minimumRouteLengthMeters) }
    }

    fun providerTrailsForStart(
        start: StartPlace,
        data: BareGpsData,
        minimumRouteLengthMeters: Double?,
    ): List<TrailOverview> {
        val trails = when (start.provider) {
            StartPlaceProvider.Coillte -> data.trails
                .asSequence()
                .filter { it.provider == StartPlaceProvider.Coillte }
                .filter { trail -> routeEndpointNear(start, trail, maxMeters = 20.0) }
                .sortedBy { it.name.lowercase(Locale.getDefault()) }
                .toList()
            StartPlaceProvider.SportIreland -> {
                val mappedTrailID = data.sportIrelandTrailIDByStartPlaceID[start.startNumber]
                val exact = sportIrelandRouteIDCandidates(mappedTrailID).let { candidates ->
                    data.trails.filter { it.provider == StartPlaceProvider.SportIreland && it.id in candidates }
                }
                if (exact.isNotEmpty()) {
                    exact
                } else {
                    data.trails
                        .asSequence()
                        .filter { it.provider == StartPlaceProvider.SportIreland }
                        .filter { trail -> routeEndpointNear(start, trail, maxMeters = 120.0) }
                        .sortedBy { it.name.lowercase(Locale.getDefault()) }
                        .toList()
                }
            }
            StartPlaceProvider.Outscape -> data.trails.filter {
                it.provider == StartPlaceProvider.Outscape && it.id == start.startNumber
            }
            StartPlaceProvider.MountainViews,
            StartPlaceProvider.Unknown -> emptyList()
        }
        return minimumRouteLengthMeters?.let { minimum ->
            trails.filter { routeLengthPassesFilter(it.lengthMeters, minimum) }
        } ?: trails
    }

    fun sportIrelandRouteIDCandidates(rawID: String?): Set<String> {
        val id = rawID?.trim().orEmpty()
        if (id.isBlank()) return emptySet()
        val bare = id.removePrefix("sportireland-")
        return setOf(id, bare, "sportireland-$bare")
    }

    fun shortDisplayName(start: StartPlace): String {
        if (start.provider == StartPlaceProvider.Coillte) {
            val trimmed = start.longName.trim()
            listOf(" (Start)", " (Finish)").firstOrNull { trimmed.endsWith(it) }?.let { suffix ->
                return trimmed.dropLast(suffix.length).trim()
            }
        }
        return start.nameOnMap.ifBlank { start.longName }
    }

    fun fullDisplayName(start: StartPlace): String =
        start.longName.ifBlank { shortDisplayName(start) }

    private fun routeEndpointNear(start: StartPlace, trail: TrailOverview, maxMeters: Double): Boolean {
        val startDistance = if (trail.startLatitude != null && trail.startLongitude != null) {
            distanceMeters(start.latitude, start.longitude, trail.startLatitude, trail.startLongitude)
        } else {
            Double.MAX_VALUE
        }
        val finishDistance = if (trail.finishLatitude != null && trail.finishLongitude != null) {
            distanceMeters(start.latitude, start.longitude, trail.finishLatitude, trail.finishLongitude)
        } else {
            Double.MAX_VALUE
        }
        return startDistance <= maxMeters || finishDistance <= maxMeters
    }

    private fun routeLengthPassesFilter(lengthMeters: Double?, minimumRouteLengthMeters: Double): Boolean =
        lengthMeters?.let { it >= minimumRouteLengthMeters } ?: true

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double =
        distanceMeters(GeoPoint(lat1, lon1), GeoPoint(lat2, lon2))
}
