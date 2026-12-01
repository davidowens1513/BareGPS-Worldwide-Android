package ie.baregps.ireland

object RecordingResumePolicy {
    fun shouldRecenterOnResume(
        isRecording: Boolean,
        hasFineLocationPermission: Boolean,
        hasUsableLocation: Boolean,
    ): Boolean =
        isRecording && hasFineLocationPermission && hasUsableLocation
}
