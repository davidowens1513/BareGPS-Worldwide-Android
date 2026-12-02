package ie.baregps.worldwide

internal fun formattedDistance(distanceMeters: Double): String =
    AppFormatters.distance(distanceMeters)

internal fun formattedRecordingAscent(ascentMeters: Double): String =
    AppFormatters.recordingAscent(ascentMeters)

internal fun formattedElevation(elevationMeters: Double): String =
    AppFormatters.elevation(elevationMeters)

internal fun formattedBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): String =
    AppFormatters.bearing(lat1, lon1, lat2, lon2)
