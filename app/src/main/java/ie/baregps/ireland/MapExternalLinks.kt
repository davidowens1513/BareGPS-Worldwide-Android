package ie.baregps.ireland

import ie.baregps.ireland.data.Peak
import ie.baregps.ireland.data.StartPlace
import ie.baregps.ireland.data.StartPlaceProvider

object MapExternalLinks {
    private const val MOUNTAIN_VIEWS_HOME = "https://mountainviews.ie"

    fun mountainViewsSummitUrl(peak: Peak): String? {
        val summitId = peak.mvIndex.trim()
        return summitId.takeIf { it.isNotBlank() }?.let { "$MOUNTAIN_VIEWS_HOME/summit/$it/" }
    }

    fun mountainViewsStartUrl(start: StartPlace): String? {
        if (start.provider != StartPlaceProvider.MountainViews) return MOUNTAIN_VIEWS_HOME
        val startNumber = start.startNumber.trim()
        return startNumber.takeIf { it.isNotBlank() }?.let { "$MOUNTAIN_VIEWS_HOME/start/$it" }
    }

    fun googleMapsDirectionsUrl(start: StartPlace): String =
        "https://www.google.com/maps/dir/?api=1&destination=${start.latitude},${start.longitude}&travelmode=driving"
}
