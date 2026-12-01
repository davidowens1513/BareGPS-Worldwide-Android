package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapInteractionPolicyTest {
    @Test
    fun gesturesAreEnabledWhenNoLocksApply() {
        assertTrue(
            MapInteractionPolicy.gesturesEnabled(
                isInteractionLocked = false,
                isRecording = false,
                isRecordingGestureLockEnabled = false,
            )
        )
    }

    @Test
    fun globalInteractionLockDisablesGestures() {
        assertFalse(
            MapInteractionPolicy.gesturesEnabled(
                isInteractionLocked = true,
                isRecording = false,
                isRecordingGestureLockEnabled = false,
            )
        )
    }

    @Test
    fun recordingGestureLockOnlyDisablesGesturesDuringRecording() {
        assertTrue(
            MapInteractionPolicy.gesturesEnabled(
                isInteractionLocked = false,
                isRecording = false,
                isRecordingGestureLockEnabled = true,
            )
        )
        assertFalse(
            MapInteractionPolicy.gesturesEnabled(
                isInteractionLocked = false,
                isRecording = true,
                isRecordingGestureLockEnabled = true,
            )
        )
    }
}
