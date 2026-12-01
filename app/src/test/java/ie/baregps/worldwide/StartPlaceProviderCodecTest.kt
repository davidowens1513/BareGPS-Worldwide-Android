package ie.baregps.worldwide

import ie.baregps.worldwide.data.StartPlaceProvider
import org.junit.Assert.assertEquals
import org.junit.Test

class StartPlaceProviderCodecTest {
    @Test
    fun rawValuesRoundTripThroughProviderParser() {
        listOf(
            StartPlaceProvider.MountainViews,
            StartPlaceProvider.SportIreland,
            StartPlaceProvider.Coillte,
            StartPlaceProvider.Outscape,
        ).forEach { provider ->
            assertEquals(provider, StartPlaceProvider.fromRaw(StartPlaceProviderCodec.rawValue(provider)))
        }
    }

    @Test
    fun unknownProviderHasStableRawValue() {
        assertEquals("unknown", StartPlaceProviderCodec.rawValue(StartPlaceProvider.Unknown))
    }
}
