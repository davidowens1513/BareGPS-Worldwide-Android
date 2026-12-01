package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class ExportDisplayTest {
    @Test
    fun preparingMessageNamesPdfAndCsvExports() {
        assertEquals("Preparing PDF...", ExportDisplay.preparingMessage("hills.pdf"))
        assertEquals("Preparing CSV...", ExportDisplay.preparingMessage("hills.csv"))
    }

    @Test
    fun preparingMessageHandlesUppercaseExtensions() {
        assertEquals("Preparing PDF...", ExportDisplay.preparingMessage("summary.PDF"))
        assertEquals("Preparing CSV...", ExportDisplay.preparingMessage("summary.CSV"))
    }

    @Test
    fun preparingMessageFallsBackForUnknownFileTypes() {
        assertEquals("Preparing file...", ExportDisplay.preparingMessage("track.gpx"))
    }
}
