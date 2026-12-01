package ie.baregps.worldwide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingBroadcastMapPolicyTest {
    @Test
    fun firstAcceptedPointRecentersMap() {
        assertTrue(
            RecordingBroadcastMapPolicy.shouldRecenter(
                accepted = true,
                hadTrackPointsBeforeBroadcast = false,
                recenterWhenGpsFixArrives = false,
            )
        )
    }

    @Test
    fun rejectedPointDoesNotRecenterMap() {
        assertFalse(
            RecordingBroadcastMapPolicy.shouldRecenter(
                accepted = false,
                hadTrackPointsBeforeBroadcast = false,
                recenterWhenGpsFixArrives = true,
            )
        )
    }

    @Test
    fun acceptedPointFollowsOnlyAfterInitialRecenter() {
        assertTrue(
            RecordingBroadcastMapPolicy.shouldFollow(
                accepted = true,
                isFollowingUser = true,
                shouldRecenter = false,
            )
        )
        assertFalse(
            RecordingBroadcastMapPolicy.shouldFollow(
                accepted = true,
                isFollowingUser = true,
                shouldRecenter = true,
            )
        )
    }
}
