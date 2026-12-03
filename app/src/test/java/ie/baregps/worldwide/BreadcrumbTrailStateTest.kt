package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.maplibre.android.geometry.LatLng

class BreadcrumbTrailStateTest {
    @Test
    fun appendKeepsRecentPoints() {
        val state = BreadcrumbTrailState(durationMillis = 1_000L)

        assertTrue(state.append(LatLng(53.0, -6.0), 1_000L))
        assertTrue(state.append(LatLng(53.001, -6.0), 1_500L))

        assertEquals(2, state.size)
    }

    @Test
    fun appendPrunesExpiredPoints() {
        val state = BreadcrumbTrailState(durationMillis = 1_000L)

        state.append(LatLng(53.0, -6.0), 1_000L)
        state.append(LatLng(53.001, -6.0), 2_100L)

        assertEquals(listOf(LatLng(53.001, -6.0)), state.coordinates)
    }

    @Test
    fun appendIgnoresTinyMovement() {
        val state = BreadcrumbTrailState(minimumDistanceMeters = 3.0)

        assertTrue(state.append(LatLng(53.0, -6.0), 1_000L))
        assertFalse(state.append(LatLng(53.000001, -6.0), 1_500L))

        assertEquals(1, state.size)
    }

    @Test
    fun appendRejectsOutOfOrderAndDuplicateTimestamps() {
        val state = BreadcrumbTrailState()
        val first = LatLng(53.0, -6.0)

        assertTrue(state.append(first, 2_000L))
        assertFalse(state.append(LatLng(53.001, -6.0), 2_000L))
        assertFalse(state.append(LatLng(53.002, -6.0), 1_999L))

        assertEquals(listOf(first), state.coordinates)
    }

    @Test
    fun appendResetsAfterStaleDistantSample() {
        val state = BreadcrumbTrailState()
        val newPosition = LatLng(53.002, -6.0)

        state.append(LatLng(53.0, -6.0), 1_000L)
        assertTrue(state.append(newPosition, 62_000L))

        assertEquals(listOf(newPosition), state.coordinates)
    }

    @Test
    fun appendKeepsNearbySampleAfterLongGap() {
        val state = BreadcrumbTrailState()

        state.append(LatLng(53.0, -6.0), 1_000L)
        state.append(LatLng(53.0001, -6.0), 62_000L)

        assertEquals(2, state.size)
    }

    @Test
    fun appendPrunesOldestPointsBeyondMaximumTrailLength() {
        val state = BreadcrumbTrailState(
            durationMillis = 10_000L,
            maximumLengthMeters = 150.0,
        )
        val second = LatLng(0.0, 0.0009)
        val third = LatLng(0.0, 0.0018)

        state.append(LatLng(0.0, 0.0), 1_000L)
        state.append(second, 2_000L)
        state.append(third, 3_000L)

        assertEquals(listOf(second, third), state.coordinates)
    }

    @Test
    fun clearRemovesAllPoints() {
        val state = BreadcrumbTrailState()
        state.append(LatLng(53.0, -6.0), 1_000L)

        state.clear()

        assertTrue(state.coordinates.isEmpty())
    }
}
