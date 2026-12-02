package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException

class GeoapifySearchParserTest {
    @Test
    fun predictiveAndSubmittedRequestsUseDifferentEndpoints() {
        assertEquals("autocomplete", GeoapifyRequestKind.Autocomplete.path)
        assertEquals("search", GeoapifyRequestKind.Search.path)
    }

    @Test
    fun parsesGeoapifyResultsIntoMapSuggestions() {
        val payload = """
            {
              "results": [
                {
                  "name": "Galway",
                  "city": "Galway",
                  "county": "County Galway",
                  "country": "Ireland",
                  "lat": 53.2744,
                  "lon": -9.0491
                }
              ]
            }
        """.trimIndent()

        val result = GeoapifySearchParser.parse(payload, "galway").single()

        assertEquals("Galway", result.title)
        assertEquals("County Galway, Ireland", result.subtitle)
        assertEquals(53.2744, result.coordinate.latitude, 0.00001)
        assertEquals(-9.0491, result.coordinate.longitude, 0.00001)
        assertEquals(SearchSuggestionSource.Geoapify, result.source)
    }

    @Test
    fun ignoresInvalidCoordinatesAndRemovesExactDuplicates() {
        val payload = """
            {
              "results": [
                {"name":"Camp", "country":"Ireland", "lat":53.0, "lon":-7.0},
                {"name":"Camp", "country":"Ireland", "lat":53.0, "lon":-7.0},
                {"name":"Broken", "country":"Ireland"}
              ]
            }
        """.trimIndent()

        val results = GeoapifySearchParser.parse(payload, "camp")

        assertEquals(1, results.size)
        assertEquals("Camp", results.single().title)
    }

    @Test
    fun dailyLimitMessageExplainsFallbackFailure() {
        val message = SearchFailureMessage.forThrowable(SearchProviderException(SearchProviderFailure.DailyLimit))

        assertTrue(message.contains("free limit"))
        assertTrue(message.contains("Android search is unavailable"))
    }

    @Test
    fun searchFailuresDistinguishConfigurationNetworkAndProviderOutage() {
        assertTrue(
            SearchFailureMessage.forThrowable(SearchProviderException(SearchProviderFailure.Configuration))
                .contains("not configured correctly"),
        )
        assertTrue(SearchFailureMessage.forThrowable(ConnectException()).contains("internet connection"))
        assertTrue(SearchFailureMessage.forThrowable(IOException()).contains("internet connection"))
        assertTrue(
            SearchFailureMessage.forThrowable(SearchProviderException(SearchProviderFailure.Service))
                .contains("temporarily unavailable"),
        )
    }
}
