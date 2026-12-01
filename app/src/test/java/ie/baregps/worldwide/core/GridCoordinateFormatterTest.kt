package ie.baregps.worldwide.core

import org.junit.Assert.*
import org.junit.Test

class GridCoordinateFormatterTest {
    private val places = listOf(
        GeoPoint(53.3498, -6.2603), GeoPoint(51.5074, -0.1278), GeoPoint(59.9139, 10.7522),
        GeoPoint(-33.8688, 151.2093), GeoPoint(40.7128, -74.0060), GeoPoint(78.22, 15.65),
    )

    @Test fun automaticContextMatchesWorldwideRules() {
        assertEquals(GridCoordinateSystem.IrishGrid, GridCoordinateFormatter.usageContext(places[0]).preferredSystem)
        assertEquals(GridCoordinateSystem.BritishNationalGrid, GridCoordinateFormatter.usageContext(places[1]).preferredSystem)
        assertEquals(GridCoordinateSystem.LatitudeLongitude, GridCoordinateFormatter.usageContext(places[3]).preferredSystem)
    }

    @Test fun supportedFormatsRoundTripWithinFiveMetres() {
        places.forEach { point ->
            GridCoordinateFormatter.usageContext(point).validSystems.forEach { system ->
                val text = GridCoordinateFormatter.format(point, system)
                assertNotNull("format $system at $point", text)
                val parsed = GridCoordinateFormatter.parse(text!!, system)
                assertNotNull("parse $system from $text", parsed)
                val metres = distanceMeters(point, parsed!!.coordinate)
                assertTrue("$system moved ${metres}m for $text", metres < 5.0)
            }
        }
    }

    @Test fun invalidInputsAreRejected() {
        assertNull(GridCoordinateFormatter.parse("31I 500000 5000000", GridCoordinateSystem.Utm))
        assertNull(GridCoordinateFormatter.parse("ITM nan inf", GridCoordinateSystem.Itm))
        assertNull(GridCoordinateFormatter.parse("TI 12345 12345", GridCoordinateSystem.BritishNationalGrid))
    }
}
