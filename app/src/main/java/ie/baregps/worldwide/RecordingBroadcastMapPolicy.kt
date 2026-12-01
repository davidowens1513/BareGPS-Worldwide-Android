package ie.baregps.worldwide

object RecordingBroadcastMapPolicy {
    fun shouldRecenter(
        accepted: Boolean,
        hadTrackPointsBeforeBroadcast: Boolean,
        recenterWhenGpsFixArrives: Boolean,
    ): Boolean =
        accepted && (!hadTrackPointsBeforeBroadcast || recenterWhenGpsFixArrives)

    fun shouldFollow(
        accepted: Boolean,
        isFollowingUser: Boolean,
        shouldRecenter: Boolean,
    ): Boolean =
        accepted && isFollowingUser && !shouldRecenter
}
