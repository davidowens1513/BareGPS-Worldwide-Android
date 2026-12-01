package ie.baregps.worldwide

object RecordingResumePolicy {
    fun shouldRecenterOnResume(
        isRecording: Boolean,
        hasFineLocationPermission: Boolean,
        hasUsableLocation: Boolean,
    ): Boolean =
        isRecording && hasFineLocationPermission && hasUsableLocation
}
