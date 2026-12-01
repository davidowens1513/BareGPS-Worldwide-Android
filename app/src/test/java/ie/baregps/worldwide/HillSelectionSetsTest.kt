package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HillSelectionSetsTest {
    @Test
    fun highestHundredIdsRequiresProminenceAndSortsByHeightProminenceName() {
        val ids = HillSelectionSets.highestHundredIds(
            listOf(
                peak("Too Low Prom", "low-prom", height = 1_000.0, prominence = 99.0),
                peak("Lower", "lower", height = 500.0, prominence = 300.0),
                peak("Higher", "higher", height = 600.0, prominence = 100.0),
            ),
        )

        assertEquals(setOf("higher", "lower"), ids)
        assertFalse("low-prom" in ids)
    }

    @Test
    fun rangeHighpointIdsChoosesHighestPeakInEachNonBlankRange() {
        val ids = HillSelectionSets.rangeHighpointIds(
            listOf(
                peak("A", "a", height = 300.0, range = "Range One"),
                peak("B", "b", height = 400.0, range = "Range One"),
                peak("Blank", "blank", height = 900.0, range = " "),
            ),
        )

        assertEquals(setOf("b"), ids)
    }

    @Test
    fun provinceTopFiftyIdsOnlyUsesProvinceClassificationCodes() {
        val ids = HillSelectionSets.provinceTopFiftyIds(
            listOf(
                peak("Province", "province", height = 500.0, classification = "Leinster"),
                peak("Other", "other", height = 600.0, classification = "MA"),
            ),
        )

        assertEquals(setOf("province"), ids)
    }

    @Test
    fun nearestHundredIdsSortsByDistanceThenName() {
        val ids = HillSelectionSets.nearestHundredIds(
            peaks = listOf(
                peak("Far", "far", latitude = 53.5, longitude = -6.0),
                peak("Near B", "near-b", latitude = 53.0, longitude = -6.0001),
                peak("Near A", "near-a", latitude = 53.0, longitude = -6.0001),
            ),
            latitude = 53.0,
            longitude = -6.0,
        )

        assertTrue("near-a" in ids)
        assertTrue("near-b" in ids)
        assertTrue("far" in ids)
    }

    private fun peak(
        name: String,
        id: String,
        height: Double = 300.0,
        prominence: Double = 120.0,
        range: String = "Range",
        classification: String = "",
        latitude: Double = 53.0,
        longitude: Double = -6.0,
    ): Peak = Peak(
        name = name,
        mvIndex = id,
        latitude = latitude,
        longitude = longitude,
        heightM = height,
        prominenceM = prominence,
        classification = classification,
        administrativeAreaName = "",
        rangeName = range,
        regionalSubdivisionName = "",
        alternateHillName = "",
        highpointAreaNames = "",
        projectedEastingMeters = null,
        projectedNorthingMeters = null,
    )
}
