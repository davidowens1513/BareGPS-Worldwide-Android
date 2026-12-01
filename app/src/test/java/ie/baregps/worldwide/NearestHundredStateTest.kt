package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NearestHundredStateTest {
    @Test
    fun emptyStateIsNotConfigured() {
        val state = NearestHundredState()

        assertFalse(state.isConfigured)
        assertTrue(state.localPeakIds.isEmpty())
        assertEquals(NearestHundredDisplay.statusText(null), state.statusText())
    }

    @Test
    fun setReferenceBuildsLocalPeakIds() {
        val state = NearestHundredState()

        state.setReference(
            configuration = NearestHundredConfiguration(
                latitude = 53.0,
                longitude = -6.0,
                gridReference = "O 00000 00000",
                sourceTitle = "Test",
            ),
            peaks = listOf(
                peak("Near", "near", latitude = 53.0, longitude = -6.0001),
                peak("Far", "far", latitude = 54.0, longitude = -6.0),
            ),
        )

        assertTrue(state.isConfigured)
        assertEquals(setOf("near", "far"), state.localPeakIds)
    }

    private fun peak(
        name: String,
        id: String,
        latitude: Double,
        longitude: Double,
    ): Peak = Peak(
        name = name,
        mvIndex = id,
        latitude = latitude,
        longitude = longitude,
        heightM = 300.0,
        prominenceM = 120.0,
        classification = "",
        administrativeAreaName = "",
        rangeName = "",
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )
}
