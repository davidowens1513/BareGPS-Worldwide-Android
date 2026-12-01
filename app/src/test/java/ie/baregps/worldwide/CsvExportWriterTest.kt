package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExportWriterTest {
    @Test
    fun writesSimpleRowsWithoutQuotes() {
        assertEquals("A,B\n1,2", CsvExportWriter.text(listOf(listOf("A", "B"), listOf("1", "2"))))
    }

    @Test
    fun escapesCommasQuotesAndLineBreaks() {
        val text = CsvExportWriter.text(listOf(listOf("A,B", "Quote \"here\"", "Line\nbreak")))

        assertEquals("\"A,B\",\"Quote \"\"here\"\"\",\"Line\nbreak\"", text)
    }
}
