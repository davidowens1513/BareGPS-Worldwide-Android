package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import kotlin.math.roundToInt

enum class PeakMarkerIconKind {
    Default,
    Logged,
    SelectedDefault,
    SelectedLogged,
}

data class PeakMarkerPresentation(
    val title: String,
    val snippet: String,
    val iconKind: PeakMarkerIconKind,
)

data class StartMarkerPresentation(
    val title: String,
    val snippet: String,
    val selected: Boolean,
)

object MapMarkerDisplay {
    fun peakPresentation(peak: Peak, loggedPeakIds: Set<String>, selectedPeakId: String?): PeakMarkerPresentation {
        val selected = peak.mvIndex == selectedPeakId
        val logged = peak.mvIndex in loggedPeakIds
        val iconKind = when {
            selected && logged -> PeakMarkerIconKind.SelectedLogged
            selected -> PeakMarkerIconKind.SelectedDefault
            logged -> PeakMarkerIconKind.Logged
            else -> PeakMarkerIconKind.Default
        }
        return PeakMarkerPresentation(
            title = peak.name,
            snippet = "${peak.heightM.roundToInt()} m • ${peak.rangeName}",
            iconKind = iconKind,
        )
    }

    fun startPresentation(start: StartPlace, selectedStartPlaceKey: String?, selectionKey: (StartPlace) -> String): StartMarkerPresentation =
        StartMarkerPresentation(
            title = start.displayName,
            snippet = start.provider.title,
            selected = selectionKey(start) == selectedStartPlaceKey,
        )

    fun currentLocationDirectionDegrees(locationBearingDegrees: Double?, mapBearingDegrees: Double): Double? =
        locationBearingDegrees?.let { (it - mapBearingDegrees).floorMod360() }

    private fun Double.floorMod360(): Double =
        ((this % 360.0) + 360.0) % 360.0
}
