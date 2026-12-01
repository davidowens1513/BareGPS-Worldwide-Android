package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class NearestHundredDisplayTest {
    @Test
    fun statusTextExplainsUnsetConfiguration() {
        assertEquals(
            "Nearest 100 not active",
            NearestHundredDisplay.statusText(null),
        )
    }

    @Test
    fun statusTextShowsActiveReference() {
        val configuration = NearestHundredConfiguration(
            latitude = 53.0,
            longitude = -8.0,
            gridReference = "M 12345 67890",
            sourceTitle = "Map Centre",
        )

        assertEquals(
            "Nearest 100 Active via Map Centre at M 12345 67890",
            NearestHundredDisplay.statusText(configuration),
        )
    }
}
