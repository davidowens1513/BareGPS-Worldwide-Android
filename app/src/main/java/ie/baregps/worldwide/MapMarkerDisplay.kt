package ie.baregps.worldwide

object MapMarkerDisplay {
    fun currentLocationDirectionDegrees(locationBearingDegrees: Double?, mapBearingDegrees: Double): Double? =
        locationBearingDegrees?.let { (it - mapBearingDegrees).floorMod360() }

    private fun Double.floorMod360(): Double =
        ((this % 360.0) + 360.0) % 360.0
}
