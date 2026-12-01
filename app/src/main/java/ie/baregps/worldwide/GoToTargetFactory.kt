package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.maplibre.android.geometry.LatLng

object GoToTargetFactory {
    fun waypointTarget(waypoint: SavedWaypoint, subtitle: String): GoToTarget =
        GoToTarget(
            title = waypoint.name,
            subtitle = subtitle,
            coordinate = waypoint.coordinate,
        )

    fun selectedMapPointTarget(coordinate: LatLng, referenceText: String): GoToTarget =
        GoToTarget(
            title = "Selected Map Point",
            subtitle = MapPointDisplay.goToSubtitle(referenceText),
            coordinate = coordinate,
            showsMapMarker = true,
        )

    fun peakTarget(
        peak: Peak,
        compactElevation: (Double) -> String,
        gridReferenceText: (Double?, Double?) -> String,
    ): GoToTarget =
        GoToTarget(
            title = peak.name,
            subtitle = "${compactElevation(peak.heightM)} • Grid Ref: ${gridReferenceText(peak.projectedEastingMeters, peak.projectedNorthingMeters)}",
            coordinate = LatLng(peak.latitude, peak.longitude),
        )
}
