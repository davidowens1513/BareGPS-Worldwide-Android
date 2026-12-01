package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingResumePolicyTest {
    @Test
    fun recordingResumeRecentersOnlyWhenRecordingPermissionAndLocationAreAvailable() {
        assertTrue(
            RecordingResumePolicy.shouldRecenterOnResume(
                isRecording = true,
                hasFineLocationPermission = true,
                hasUsableLocation = true,
            ),
        )
        assertFalse(RecordingResumePolicy.shouldRecenterOnResume(isRecording = false, hasFineLocationPermission = true, hasUsableLocation = true))
        assertFalse(RecordingResumePolicy.shouldRecenterOnResume(isRecording = true, hasFineLocationPermission = false, hasUsableLocation = true))
        assertFalse(RecordingResumePolicy.shouldRecenterOnResume(isRecording = true, hasFineLocationPermission = true, hasUsableLocation = false))
    }
}
