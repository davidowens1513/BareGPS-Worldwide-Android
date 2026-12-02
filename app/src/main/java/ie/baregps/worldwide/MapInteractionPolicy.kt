package ie.baregps.worldwide

object MapInteractionPolicy {
    fun gesturesEnabled(isInteractionLocked: Boolean): Boolean = !isInteractionLocked

    fun shouldRecenterWhenLocking(isCurrentlyLocked: Boolean, isRecording: Boolean): Boolean =
        !isCurrentlyLocked && isRecording
}
