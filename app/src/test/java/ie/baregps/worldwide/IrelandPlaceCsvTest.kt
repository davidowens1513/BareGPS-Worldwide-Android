package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class IrelandPlaceCsvTest {
    @Test
    fun parsesQuotedCsvLines() {
        assertEquals(
            listOf("Kerry", "Annascaul, Village", "Abhainn an Scail", "x", "52.15", "-10.05"),
            IrelandPlaceCsv.parseLine("""Kerry,"Annascaul, Village",Abhainn an Scail,x,52.15,-10.05"""),
        )
    }

    @Test
    fun parsesPlaceRowsAndSkipsInvalidCoordinates() {
        val places = IrelandPlaceCsv.parse(
            listOf(
                "county,name,irish,unused,lat,lon",
                "Kerry,Dingle,Daingean,x,52.140,-10.270",
                "Bad,Row,,x,nope,-10.270",
            )
        )

        assertEquals(1, places.size)
        assertEquals("Dingle", places.first().name)
        assertEquals(52.140, places.first().latitude, 0.0)
    }
}
