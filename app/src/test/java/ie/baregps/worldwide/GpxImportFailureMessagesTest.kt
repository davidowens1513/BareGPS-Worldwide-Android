package ie.baregps.worldwide

import java.io.FileNotFoundException
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test
import org.xml.sax.SAXParseException

class GpxImportFailureMessagesTest {
    @Test
    fun oversizedFileGetsClearLimit() {
        assertEquals(
            "The selected GPX file is too large to import. Choose a file smaller than 20 MB.",
            GpxImportFailureMessages.forThrowable(GpxImportTooLargeException(), "fallback"),
        )
    }

    @Test
    fun malformedXmlGetsFriendlyMessage() {
        assertEquals(
            "The selected file is not valid GPX XML. Choose a valid .gpx file and try again.",
            GpxImportFailureMessages.forThrowable(SAXParseException("technical parser detail", null), "fallback"),
        )
    }

    @Test
    fun unavailableFileGetsRecoveryGuidance() {
        assertEquals(
            "The selected file could not be opened. It may have been moved, deleted, or no longer be available to BareGPS Worldwide.",
            GpxImportFailureMessages.forThrowable(FileNotFoundException("technical file detail"), "fallback"),
        )
    }

    @Test
    fun unsupportedDoctypeGetsSpecificMessage() {
        assertEquals(
            "This GPX file uses an unsupported XML format. Choose a standard GPX file and try again.",
            GpxImportFailureMessages.forThrowable(IllegalStateException("DOCTYPE blocked"), "fallback"),
        )
    }

    @Test
    fun readFailureGetsFriendlyMessage() {
        assertEquals(
            "The selected GPX file could not be read. Check the file and try again.",
            GpxImportFailureMessages.forThrowable(IOException("technical read detail"), "fallback"),
        )
    }

    @Test
    fun unknownFailureUsesWorkflowFallback() {
        assertEquals(
            "Unable to import selected file.",
            GpxImportFailureMessages.forThrowable(RuntimeException("technical detail"), "Unable to import selected file."),
        )
    }
}
