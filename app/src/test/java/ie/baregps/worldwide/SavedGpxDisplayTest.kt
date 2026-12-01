package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedGpxDisplayTest {
    @Test
    fun summaryFromRecordingRequiresSummaryTwoPointsAndTime() {
        assertEquals(null, SavedGpxDisplay.summaryFromRecording(null, listOf(1L, 2L)))
        assertEquals(
            null,
            SavedGpxDisplay.summaryFromRecording(
                RecordingSummary(1.0, 2.0, 3.0, null),
                listOf(1L),
            ),
        )
        assertEquals(
            null,
            SavedGpxDisplay.summaryFromRecording(
                RecordingSummary(1.0, 2.0, 3.0, null),
                listOf(0L, 0L),
            ),
        )
    }

    @Test
    fun summaryFromRecordingUsesFirstAndLastTimedPoint() {
        val summary = SavedGpxDisplay.summaryFromRecording(
            RecordingSummary(distanceMeters = 1250.0, ascentMeters = 123.0, descentMeters = 80.0, currentElevationMeters = null),
            listOf(0L, 1_000L, 61_000L),
        )

        assertEquals(SavedGpxSummary(distanceMeters = 1250.0, durationMillis = 60_000L, ascentMeters = 123.0), summary)
    }

    @Test
    fun fileLabelIncludesSummaryWhenAvailable() {
        val label = SavedGpxDisplay.fileLabel(
            fileNameWithoutExtension = "Walk",
            summary = SavedGpxSummary(distanceMeters = 1250.0, durationMillis = 3_600_000L, ascentMeters = 123.0),
            dateText = "16 Mon 10:30",
            sizeText = "32 KB",
            distanceText = { "1.3 km" },
            durationText = { "01:00" },
            ascentText = { "123 m" },
        )

        assertEquals("Walk\n1.3 km • 01:00 • Asc 123 m\n16 Mon 10:30\n32 KB", label)
    }

    @Test
    fun fileLabelSkipsSummaryWhenUnavailable() {
        val label = SavedGpxDisplay.fileLabel(
            fileNameWithoutExtension = "Imported",
            summary = null,
            dateText = "16 Mon 10:30",
            sizeText = "5 KB",
            distanceText = { "" },
            durationText = { "" },
            ascentText = { "" },
        )

        assertEquals("Imported\n16 Mon 10:30\n5 KB", label)
    }
}
