package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class AppFormattersTest {
    @Test
    fun durationUsesMinutesThenHours() {
        assertEquals("59:59", AppFormatters.duration(3_599_000L))
        assertEquals("01:00", AppFormatters.duration(3_600_000L))
        assertEquals("02:07", AppFormatters.duration(7_620_000L))
    }

    @Test
    fun distanceAndRecordingAscentSwitchToKilometresAtOneThousandMetres() {
        assertEquals("999 m", AppFormatters.distance(999.0))
        assertEquals("1.0 km", AppFormatters.distance(1000.0))
        assertEquals("1.2 km", AppFormatters.recordingAscent(1200.0))
    }

    @Test
    fun scaleDistanceUsesIntegerKilometresWherePossible() {
        assertEquals("500 m", AppFormatters.scaleDistance(500.0))
        assertEquals("1 km", AppFormatters.scaleDistance(1000.0))
        assertEquals("1.5 km", AppFormatters.scaleDistance(1500.0))
        assertEquals("12 km", AppFormatters.scaleDistance(12_000.0))
    }

}
