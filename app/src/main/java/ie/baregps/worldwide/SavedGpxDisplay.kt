package ie.baregps.worldwide

object SavedGpxDisplay {
    fun summaryFromRecording(recordingSummary: RecordingSummary?, pointTimesMillis: List<Long>): SavedGpxSummary? {
        if (recordingSummary == null || pointTimesMillis.size < 2) return null
        val firstTime = pointTimesMillis.firstOrNull { it > 0L } ?: return null
        val lastTime = pointTimesMillis.lastOrNull { it > 0L } ?: firstTime
        return SavedGpxSummary(
            distanceMeters = recordingSummary.distanceMeters,
            durationMillis = (lastTime - firstTime).coerceAtLeast(0L),
            ascentMeters = recordingSummary.ascentMeters,
        )
    }

    fun fileLabel(
        fileNameWithoutExtension: String,
        summary: SavedGpxSummary?,
        dateText: String,
        sizeText: String,
        distanceText: (Double) -> String,
        durationText: (Long) -> String,
        ascentText: (Double) -> String,
    ): String {
        val summaryText = summary?.let {
            "${distanceText(it.distanceMeters)} • ${durationText(it.durationMillis)} • Asc ${ascentText(it.ascentMeters)}"
        }
        return listOf(fileNameWithoutExtension, summaryText, dateText, sizeText)
            .filterNotNull()
            .joinToString("\n")
    }

    fun fileSubtitle(
        summary: SavedGpxSummary?,
        dateText: String,
        sizeText: String,
        distanceText: (Double) -> String,
        durationText: (Long) -> String,
        ascentText: (Double) -> String,
    ): String {
        val summaryText = summary?.let {
            "${distanceText(it.distanceMeters)} • ${durationText(it.durationMillis)} • Asc ${ascentText(it.ascentMeters)}"
        }
        return listOf(summaryText, "$dateText • $sizeText")
            .filterNotNull()
            .joinToString("\n")
    }
}
