package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.GridCoordinateFormatter
import ie.baregps.worldwide.core.GridCoordinateSystem

object WorldwideCoordinates {
    fun selectedSystem(preferences: AppPreferences): GridCoordinateSystem? = preferences.loadCoordinateSystem()

    fun selectedTitle(preferences: AppPreferences): String = selectedSystem(preferences)?.title ?: "Automatic"

    fun reference(latitude: Double, longitude: Double, preferences: AppPreferences): String? {
        val coordinate = GeoPoint(latitude, longitude)
        val context = GridCoordinateFormatter.usageContext(coordinate)
        val selected = selectedSystem(preferences)
        val system = selected?.takeIf { it in context.validSystems } ?: if (selected == null) context.preferredSystem else GridCoordinateSystem.LatitudeLongitude
        return GridCoordinateFormatter.format(coordinate, system)
    }
}
