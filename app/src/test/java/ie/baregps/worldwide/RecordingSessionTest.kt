package ie.baregps.worldwide

import ie.baregps.worldwide.core.RecordingState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingSessionTest {
    @Test
    fun startStopWithoutPointsReturnsToIdle() {
        val session = RecordingSession(nowMillis = { 10_000L })

        session.prepareForStart()
        assertEquals(RecordingState.Recording, session.state)
        assertTrue(session.isRecording)

        session.stop()
        assertEquals(RecordingState.Idle, session.state)
        assertFalse(session.isRecording)
    }

    @Test
    fun savingAndErrorStatesAreExplicit() {
        val session = RecordingSession()

        session.beginSaving()
        assertEquals(RecordingState.Saving, session.state)

        session.markError()
        assertEquals(RecordingState.Error, session.state)

        session.markSaved()
        assertEquals(RecordingState.Saved, session.state)
    }
}
