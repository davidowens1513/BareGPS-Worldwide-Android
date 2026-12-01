package ie.baregps.worldwide

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MapStyleResolverTest {
    @Test
    fun `worldwide style without townlands is left unchanged`() {
        val style = JSONObject("""{"sources":{"basemap":{"type":"vector"}}}""")

        style.rewriteTownlandsSourceIfPresent("http://localhost/files/townlands.geojson")

        assertFalse(style.getJSONObject("sources").has("townlands"))
    }

    @Test
    fun `Ireland style townlands source is rewritten`() {
        val style = JSONObject("""{"sources":{"townlands":{"type":"geojson","data":"old"}}}""")

        style.rewriteTownlandsSourceIfPresent("http://localhost/files/townlands.geojson")

        assertEquals(
            "http://localhost/files/townlands.geojson",
            style.getJSONObject("sources").getJSONObject("townlands").getString("data"),
        )
    }
}
