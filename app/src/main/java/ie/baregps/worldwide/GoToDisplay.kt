package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters

object GoToDisplay {
    fun lineTitle(target: GoToTarget): String =
        if (target.showsMapMarker) target.subtitle.removePrefix("Grid Ref: ").trim() else target.title

    fun lineDetail(
        current: GeoPoint?,
        target: GoToTarget,
        distanceText: (Double) -> String,
        bearingText: (Double, Double, Double, Double) -> String,
    ): String {
        return current?.let {
            val targetCoordinate = target.coordinate
            val distance = distanceText(distanceMeters(it, GeoPoint(targetCoordinate.latitude, targetCoordinate.longitude)))
            val bearing = bearingText(it.latitude, it.longitude, targetCoordinate.latitude, targetCoordinate.longitude)
            "$distance • $bearing"
        } ?: target.subtitle
    }

    fun pointPillText(
        current: GeoPoint?,
        target: GoToTarget,
        distanceText: (Double) -> String,
        bearingText: (Double, Double, Double, Double) -> String,
    ): String {
        val gridReference = target.subtitle.removePrefix("Grid Ref: ").trim()
        val detail = current?.let {
            val targetCoordinate = target.coordinate
            val distance = distanceText(distanceMeters(it, GeoPoint(targetCoordinate.latitude, targetCoordinate.longitude)))
            val bearing = bearingText(it.latitude, it.longitude, targetCoordinate.latitude, targetCoordinate.longitude)
            " $distance $bearing"
        }.orEmpty()
        return "$gridReference$detail"
    }
}
