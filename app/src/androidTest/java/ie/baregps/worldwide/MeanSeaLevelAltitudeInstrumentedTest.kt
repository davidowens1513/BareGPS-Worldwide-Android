package ie.baregps.worldwide

import android.location.Location
import androidx.core.location.LocationCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MeanSeaLevelAltitudeInstrumentedTest {
    @Test
    fun altitudeSubtractsGeoidHeightFromRawWgs84Altitude() {
        val location = location(latitude = 53.3498, longitude = -6.2603, altitude = 100.0)

        assertEquals(43.98, MeanSeaLevelAltitude.altitudeMeters(location)!!, 0.05)
    }

    @Test
    fun platformOrCompatMslAltitudeWinsOverFallbackConversion() {
        val location = location(latitude = 53.3498, longitude = -6.2603, altitude = 100.0)
        LocationCompat.setMslAltitudeMeters(location, 47.5)

        assertEquals(47.5, MeanSeaLevelAltitude.altitudeMeters(location)!!, 0.0)
    }

    @Test
    fun convertedLocationCarriesMslAltitudeCompatibly() {
        val converted = MeanSeaLevelAltitude.locationWithMslAltitude(
            location(latitude = 53.3498, longitude = -6.2603, altitude = 100.0),
        )

        assertTrue(converted.hasAltitude())
        assertEquals(43.98, converted.altitude, 0.05)
        assertTrue(LocationCompat.hasMslAltitude(converted))
        assertEquals(converted.altitude, LocationCompat.getMslAltitudeMeters(converted), 0.0)
    }

    @Test
    fun locationWithoutAltitudeRemainsWithoutAltitude() {
        val converted = MeanSeaLevelAltitude.locationWithMslAltitude(
            Location("gps").apply {
                latitude = 53.0
                longitude = -8.0
            },
        )

        assertFalse(converted.hasAltitude())
    }

    @Test
    fun fallbackDoesNotExposeRawAltitudeOutsideIrelandGrid() {
        val converted = MeanSeaLevelAltitude.locationWithMslAltitude(
            location(latitude = 48.0, longitude = -8.0, altitude = 100.0),
        )

        assertFalse(converted.hasAltitude())
    }

    @Test
    fun trackXmlWritesMeanSeaLevelElevationInsteadOfRawWgs84Altitude() {
        val location = location(latitude = 53.3498, longitude = -6.2603, altitude = 100.0).apply {
            time = 1_000L
        }

        val xml = GpxAndroidAdapter.trackXml("Track", listOf(location), fallbackTimeMillis = 0L)

        assertTrue(xml.contains("<ele>44.0</ele>"))
    }

    @Test
    fun summaryUsesMeanSeaLevelElevationForCurrentDisplay() {
        val corrected = MeanSeaLevelAltitude.locationWithMslAltitude(
            location(latitude = 53.3498, longitude = -6.2603, altitude = 100.0).apply {
                time = 1_000L
            },
        )

        val summary = RecordingSummaryMapper.summary(
            points = listOf(corrected),
            currentElevationMeters = null,
            smoothingWindow = 1,
            ascentThresholdMeters = 4.0,
        )

        assertEquals(43.98, summary!!.currentElevationMeters!!, 0.05)
    }

    private fun location(latitude: Double, longitude: Double, altitude: Double): Location =
        Location("gps").apply {
            this.latitude = latitude
            this.longitude = longitude
            this.altitude = altitude
        }
}
