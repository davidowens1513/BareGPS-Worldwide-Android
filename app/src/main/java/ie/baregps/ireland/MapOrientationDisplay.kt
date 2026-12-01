package ie.baregps.ireland

object MapOrientationDisplay {
    fun cameraBearing(
        mode: MapOrientationMode,
        hasLocationBearing: Boolean,
        locationBearingDegrees: Float,
    ): Double =
        if (mode == MapOrientationMode.HeadsUp && hasLocationBearing) {
            locationBearingDegrees.toDouble()
        } else {
            0.0
        }
}
