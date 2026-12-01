package ie.baregps.worldwide

object HillFilterDescription {
    fun current(
        schema: FilterSchema,
        selectedClassificationCodes: Set<String>,
        selectedHeightBandIds: Set<String>,
        heightBandTitlesById: Map<String, String>,
    ): String =
        when (schema) {
            FilterSchema.Classification -> {
                if (selectedClassificationCodes.isEmpty()) {
                    "All hills"
                } else {
                    selectedClassificationCodes
                        .map(AppFormatters::classificationTitle)
                        .sorted()
                        .joinToString(", ")
                }
            }
            FilterSchema.Height -> {
                if (selectedHeightBandIds.isEmpty()) {
                    "All hills"
                } else {
                    selectedHeightBandIds
                        .mapNotNull { heightBandTitlesById[it] }
                        .sorted()
                        .joinToString(", ")
                }
            }
        }
}
