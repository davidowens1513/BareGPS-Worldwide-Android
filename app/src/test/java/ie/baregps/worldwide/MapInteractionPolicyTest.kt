package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapInteractionPolicyTest {
    @Test
    fun gesturesAreEnabledWhenNoLocksApply() {
        assertTrue(MapInteractionPolicy.gesturesEnabled(isInteractionLocked = false))
    }

    @Test
    fun globalInteractionLockDisablesGestures() {
        assertFalse(MapInteractionPolicy.gesturesEnabled(isInteractionLocked = true))
    }

    @Test
    fun lockingRecentersOnlyWhenAnActiveRecordingWasPreviouslyUnlocked() {
        assertTrue(MapInteractionPolicy.shouldRecenterWhenLocking(isCurrentlyLocked = false, isRecording = true))
        assertFalse(MapInteractionPolicy.shouldRecenterWhenLocking(isCurrentlyLocked = false, isRecording = false))
        assertFalse(MapInteractionPolicy.shouldRecenterWhenLocking(isCurrentlyLocked = true, isRecording = true))
    }
}
