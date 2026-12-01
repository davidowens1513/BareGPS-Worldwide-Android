package ie.baregps.worldwide

import android.graphics.Color
import ie.baregps.worldwide.data.StartPlaceProvider

object AppPalette {
    fun markerColorOptions(): List<MarkerColorOption> = listOf(
        MarkerColorOption("hills", "Hills"),
        MarkerColorOption("logged", "Logged Hills"),
        MarkerColorOption("waypoints", "Waypoints"),
        MarkerColorOption("importedWaypoints", "Imported Waypoints"),
        MarkerColorOption("mvStartPoints", "MountainViews"),
        MarkerColorOption("coillteStartPoints", "Coillte"),
        MarkerColorOption("sportIrelandStartPoints", "Sport Ireland"),
        MarkerColorOption("outscapeStartPoints", "Outscape"),
    )

    fun trackColorOptions(): List<MarkerColorOption> = listOf(
        MarkerColorOption("snailTrail", "Snail Trail"),
        MarkerColorOption("goToLine", "Go To Line"),
        MarkerColorOption("recordedTrack", "Recorded Tracks"),
        MarkerColorOption("importedTrack", "Imported GPX"),
    )

    fun defaultMarkerColor(optionID: String, blue: Int, green: Int, orange: Int): Int = when (optionID) {
        "hills" -> orange
        "logged" -> blue
        "waypoints" -> blue
        "importedWaypoints" -> green
        "mvStartPoints" -> green
        "coillteStartPoints" -> Color.rgb(121, 85, 72)
        "sportIrelandStartPoints" -> Color.rgb(142, 68, 173)
        "outscapeStartPoints" -> orange
        "snailTrail" -> Color.rgb(255, 59, 48)
        "goToLine" -> Color.rgb(0, 150, 136)
        "recordedTrack" -> Color.rgb(255, 59, 48)
        "importedTrack" -> Color.rgb(0, 150, 136)
        else -> orange
    }

    fun markerOptionIdForProvider(provider: StartPlaceProvider): String? = when (provider) {
        StartPlaceProvider.MountainViews -> "mvStartPoints"
        StartPlaceProvider.SportIreland -> "sportIrelandStartPoints"
        StartPlaceProvider.Coillte -> "coillteStartPoints"
        StartPlaceProvider.Outscape -> "outscapeStartPoints"
        StartPlaceProvider.Unknown -> null
    }

    fun markerColorPalette(): List<Int> = listOf(
        Color.rgb(255, 132, 28),
        Color.rgb(0, 122, 255),
        Color.rgb(0, 166, 90),
        Color.rgb(142, 68, 173),
        Color.rgb(121, 85, 72),
        Color.rgb(218, 55, 48),
        Color.rgb(90, 200, 250),
        Color.rgb(255, 204, 0),
        Color.rgb(52, 199, 89),
        Color.rgb(0, 150, 136),
        Color.rgb(88, 86, 214),
        Color.rgb(255, 45, 85),
        Color.rgb(255, 149, 0),
        Color.rgb(175, 82, 222),
        Color.rgb(100, 210, 255),
        Color.rgb(48, 176, 199),
        Color.rgb(174, 174, 178),
        Color.rgb(99, 99, 102),
        Color.rgb(44, 44, 46),
        Color.rgb(162, 132, 94),
    )
}
