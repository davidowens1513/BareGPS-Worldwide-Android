package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.IrishGrid
import org.maplibre.android.geometry.LatLng

internal fun formattedDistance(distanceMeters: Double): String =
    AppFormatters.distance(distanceMeters)

internal fun formattedRecordingAscent(ascentMeters: Double): String =
    AppFormatters.recordingAscent(ascentMeters)

internal fun formattedElevation(elevationMeters: Double): String =
    AppFormatters.elevation(elevationMeters)

internal fun formattedProminence(prominenceMeters: Double): String =
    AppFormatters.prominence(prominenceMeters)

internal fun formattedCompactElevation(elevationMeters: Double): String =
    AppFormatters.compactElevation(elevationMeters)

internal fun formattedBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): String =
    AppFormatters.bearing(lat1, lon1, lat2, lon2)

internal fun gridReferenceText(easting: Double?, northing: Double?): String =
    IrishGrid.referenceForEastingNorthing(easting, northing)

internal fun irishGridReferenceForCoordinate(latitude: Double, longitude: Double): String? =
    IrishGrid.referenceForCoordinate(latitude, longitude)

internal fun coordinateForIrishGridReference(raw: String): LatLng? =
    IrishGrid.coordinateForReference(raw)?.toLatLng()

internal fun coordinateForIrishGridEastingNorthing(easting: Double, northing: Double): LatLng? =
    IrishGrid.coordinateForEastingNorthing(easting, northing)?.toLatLng()

internal fun tm65IrishGridEastingNorthing(latitude: Double, longitude: Double): Pair<Double, Double>? =
    IrishGrid.eastingNorthing(latitude, longitude)

internal fun GeoPoint.toLatLng(): LatLng =
    LatLng(latitude, longitude)
