package ie.baregps.worldwide

import android.location.Location
import android.location.LocationListener
import android.location.LocationManager

class LocationUpdateController(
    private val locationManager: LocationManager,
    private val isFreshLocation: (Location) -> Boolean,
    private val minimumTimeMillis: Long,
    private val minimumDistanceMeters: Float,
    private val onLocation: (Location, Boolean) -> Unit,
) {
    private var listener: LocationListener? = null

    val isActive: Boolean
        get() = listener != null

    @Suppress("MissingPermission")
    fun start() {
        if (isActive) return
        val enabledProviders = LocationProviderSupport.enabledProviders(locationManager)
        if (enabledProviders.isEmpty()) return
        val updates = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onLocation(location, true)
            }
        }
        listener = updates
        enabledProviders.forEach { provider ->
            runCatching {
                locationManager.requestLocationUpdates(provider, minimumTimeMillis, minimumDistanceMeters, updates)
            }
        }
        LocationProviderSupport.latestFreshLocation(locationManager, isFreshLocation)?.let { location ->
            onLocation(location, false)
        }
    }

    fun stop() {
        val updates = listener ?: return
        runCatching { locationManager.removeUpdates(updates) }
        listener = null
    }
}
