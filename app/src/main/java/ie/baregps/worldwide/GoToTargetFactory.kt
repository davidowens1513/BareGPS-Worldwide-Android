package ie.baregps.worldwide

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
}
