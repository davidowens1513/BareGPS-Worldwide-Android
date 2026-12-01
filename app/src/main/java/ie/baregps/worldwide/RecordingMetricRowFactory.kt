package ie.baregps.worldwide

import android.location.Location

class RecordingMetricRowFactory(
    private val recordingSession: RecordingSession,
    private val latestLocation: () -> Location?,
    private val durationMillis: () -> Long,
    private val distanceFormatter: (Double) -> String,
    private val durationFormatter: (Long) -> String,
    private val ascentFormatter: (Double) -> String,
    private val elevationFormatter: (Double) -> String,
) {
    fun rows(): List<RecordingMetricRow> =
        RecordingDisplay.metricRows(
            distanceMeters = recordingSession.distanceMeters,
            durationMillis = durationMillis(),
            ascentMeters = recordingSession.ascentMeters,
            descentMeters = recordingSession.descentMeters,
            elevationMeters = recordingSession.currentElevationMeters,
            accuracyText = accuracyText(),
            distanceFormatter = distanceFormatter,
            durationFormatter = durationFormatter,
            ascentFormatter = ascentFormatter,
            elevationFormatter = elevationFormatter,
        )

    private fun accuracyText(): String {
        val location = recordingSession.lastRecordedLocation ?: latestLocation()
        return RecordingDisplay.accuracyText(
            accuracyMeters = location?.takeIf { it.hasAccuracy() }?.accuracy,
            distanceFormatter = distanceFormatter,
        )
    }
}
