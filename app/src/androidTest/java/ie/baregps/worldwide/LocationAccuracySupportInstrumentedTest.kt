package ie.baregps.worldwide

import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationAccuracySupportInstrumentedTest {
    @Test
    fun usableAltitudeRequiresAltitudeAndAcceptableVerticalAccuracy() {
        val location = locationWithAltitude(verticalAccuracy = 3f)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertTrue(LocationAccuracySupport.hasUsableAltitude(location, maximumVerticalAccuracyMeters = 12f))
        } else {
            assertFalse(LocationAccuracySupport.hasUsableAltitude(location, maximumVerticalAccuracyMeters = 12f))
        }

        LocationAccuracySupport.setVerticalAccuracyIfSupported(location, verticalAccuracyMeters = 20f)
        assertFalse(LocationAccuracySupport.hasUsableAltitude(location, maximumVerticalAccuracyMeters = 12f))
    }

    @Test
    fun verticalAccuracyIsNullWhenUnavailable() {
        val location = Location(LocationManager.GPS_PROVIDER)

        assertNull(LocationAccuracySupport.verticalAccuracyMetersOrNull(location))
    }

    @Test
    fun setVerticalAccuracyNoopsBelowAndroidOAndSetsOnSupportedDevices() {
        val location = Location(LocationManager.GPS_PROVIDER)

        LocationAccuracySupport.setVerticalAccuracyIfSupported(location, verticalAccuracyMeters = 4f)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertEquals(4f, LocationAccuracySupport.verticalAccuracyMetersOrNull(location) ?: -1f, 0f)
        } else {
            assertNull(LocationAccuracySupport.verticalAccuracyMetersOrNull(location))
        }
    }

    private fun locationWithAltitude(verticalAccuracy: Float): Location =
        Location(LocationManager.GPS_PROVIDER).apply {
            altitude = 100.0
            LocationAccuracySupport.setVerticalAccuracyIfSupported(this, verticalAccuracy)
        }
}
