package ie.baregps.worldwide

object MapInteractionPolicy {
    fun gesturesEnabled(
        isInteractionLocked: Boolean,
        isRecording: Boolean,
        isRecordingGestureLockEnabled: Boolean,
    ): Boolean =
        !isInteractionLocked && !(isRecording && isRecordingGestureLockEnabled)
}
