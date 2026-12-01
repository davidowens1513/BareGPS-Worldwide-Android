package ie.baregps.worldwide.core

enum class RecordingState {
    Idle,
    Preparing,
    Recording,
    StoppedUnsaved,
    Saving,
    Saved,
    Error;

    val isActive: Boolean
        get() = this == Recording

    val hasUnsavedTrack: Boolean
        get() = this == Recording || this == StoppedUnsaved

    val canStartOrResume: Boolean
        get() = this == Idle || this == StoppedUnsaved || this == Error

    val canStop: Boolean
        get() = this == Recording

    val canSaveOrDiscard: Boolean
        get() = this == StoppedUnsaved

    val startControlTitle: String
        get() = if (this == StoppedUnsaved) "Resume" else "Start"

    companion object {
        fun from(isRecording: Boolean, hasTrackPoints: Boolean): RecordingState = when {
            isRecording -> Recording
            hasTrackPoints -> StoppedUnsaved
            else -> Idle
        }
    }
}
