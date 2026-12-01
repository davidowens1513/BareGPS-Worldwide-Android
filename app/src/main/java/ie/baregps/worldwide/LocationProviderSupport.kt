package ie.baregps.worldwide

import android.Manifest
import android.location.Location
import android.location.LocationManager
import androidx.annotation.RequiresPermission

object LocationProviderSupport {
    private val providerPreference = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)

    fun enabledProviders(locationManager: LocationManager): List<String> =
        providerPreference.filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun latestFreshLocation(locationManager: LocationManager, isFresh: (Location) -> Boolean): Location? =
        enabledProviders(locationManager)
            .firstNotNullOfOrNull { provider ->
                runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
            }
            ?.takeIf(isFresh)
}
