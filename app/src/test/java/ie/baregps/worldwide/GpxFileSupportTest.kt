package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GpxFileSupportTest {
    @Test
    fun safeBaseNameReplacesUnsafeCharactersAndTrimsSeparators() {
        assertEquals("Walk-1.gpx", GpxFileSupport.safeBaseName(" Walk 1.gpx ", "Fallback"))
        assertEquals("Fallback", GpxFileSupport.safeBaseName(" / ", "Fallback"))
    }

    @Test
    fun safeFileBaseNameRemovesGpxExtensionBeforeSanitising() {
        assertEquals("Walk-1", GpxFileSupport.safeFileBaseName(" Walk 1.gpx ", "Fallback"))
        assertEquals("Route", GpxFileSupport.safeFileBaseName("Route.GPX", "Fallback"))
        assertEquals("Fallback", GpxFileSupport.safeFileBaseName(".gpx", "Fallback"))
    }

    @Test
    fun timestampedFileNameUsesSafeBaseName() {
        assertEquals(
            "BareGPS-Worldwide-20260930-101112.gpx",
            GpxFileSupport.timestampedFileName("BareGPS Worldwide", "20260930-101112", "Fallback"),
        )
    }

    @Test
    fun defaultRecordingNameUsesDateFromTimestamp() {
        assertEquals(
            "2026-09-30",
            GpxFileSupport.defaultRecordingName("20260930-101112"),
        )
    }

    @Test
    fun defaultRecordingNameAppendsNumberWhenDateAlreadyExists() {
        assertEquals(
            "2026-09-30 3",
            GpxFileSupport.defaultRecordingName("20260930-101112", listOf("2026-09-30", "2026-09-30 2")),
        )
    }

    @Test
    fun resolvedRecordingNameTrimsOrFallsBackToDefaultName() {
        assertEquals("Evening walk", GpxFileSupport.resolvedRecordingName("  Evening walk  ", "Default"))
        assertEquals("Default", GpxFileSupport.resolvedRecordingName("   ", "Default"))
    }

    @Test
    fun isGpxFileNameIgnoresExtensionCase() {
        assertTrue(GpxFileSupport.isGpxFileName("walk.GPX"))
        assertFalse(GpxFileSupport.isGpxFileName("walk.txt"))
        assertFalse(GpxFileSupport.isGpxFileName("walk"))
    }

    @Test
    fun importedDisplayNameUsesLastPathSegmentWithoutExtension() {
        assertEquals("walk", GpxFileSupport.importedDisplayName("primary/Download/walk.gpx"))
        assertEquals("route", GpxFileSupport.importedDisplayName("route"))
    }

    @Test
    fun importedDisplayNameFallsBackWhenPathIsBlank() {
        assertEquals("Imported GPX", GpxFileSupport.importedDisplayName(null))
        assertEquals("Imported GPX", GpxFileSupport.importedDisplayName(""))
    }
}
