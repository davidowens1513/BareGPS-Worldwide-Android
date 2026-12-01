package ie.baregps.worldwide

import android.location.Location
import android.os.Build

object LocationAccuracySupport {
    fun hasUsableAltitude(location: Location, maximumVerticalAccuracyMeters: Float): Boolean =
        location.hasAltitude() &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            location.hasVerticalAccuracy() &&
            location.verticalAccuracyMeters <= maximumVerticalAccuracyMeters

    fun verticalAccuracyMetersOrNull(location: Location): Float? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && location.hasVerticalAccuracy()) {
            location.verticalAccuracyMeters
        } else {
            null
        }

    fun setVerticalAccuracyIfSupported(location: Location, verticalAccuracyMeters: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            location.verticalAccuracyMeters = verticalAccuracyMeters
        }
    }
}
