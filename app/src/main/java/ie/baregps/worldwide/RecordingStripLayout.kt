package ie.baregps.worldwide

data class RecordingStripWidths(
    val metricWidthDp: Int,
    val statusWidthDp: Int,
)

object RecordingStripLayout {
    fun metricsAndStatusWidths(stripWidthDp: Int, metricCount: Int, statusWidthDp: Int): RecordingStripWidths {
        val dividers = metricCount.coerceAtLeast(1)
        val availableForMetrics = (stripWidthDp - statusWidthDp - dividers).coerceAtLeast(0)
        return RecordingStripWidths(
            metricWidthDp = availableForMetrics / metricCount.coerceAtLeast(1),
            statusWidthDp = statusWidthDp,
        )
    }
}
