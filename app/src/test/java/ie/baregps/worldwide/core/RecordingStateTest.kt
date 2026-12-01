package ie.baregps.worldwide.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingStateTest {
    @Test
    fun derivesStateFromLegacyFlags() {
        assertEquals(RecordingState.Recording, RecordingState.from(isRecording = true, hasTrackPoints = false))
        assertEquals(RecordingState.StoppedUnsaved, RecordingState.from(isRecording = false, hasTrackPoints = true))
        assertEquals(RecordingState.Idle, RecordingState.from(isRecording = false, hasTrackPoints = false))
    }

    @Test
    fun exposesControlCapabilities() {
        assertTrue(RecordingState.Idle.canStartOrResume)
        assertEquals("Resume", RecordingState.StoppedUnsaved.startControlTitle)
        assertTrue(RecordingState.StoppedUnsaved.canSaveOrDiscard)
        assertTrue(RecordingState.Recording.canStop)
        assertFalse(RecordingState.Saving.canStartOrResume)
        assertFalse(RecordingState.Saving.canSaveOrDiscard)
    }
}
