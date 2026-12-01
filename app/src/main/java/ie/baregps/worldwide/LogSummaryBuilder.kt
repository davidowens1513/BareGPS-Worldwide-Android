package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak

object LogSummaryBuilder {
    fun summaryText(
        schema: FilterSchema,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        classificationSections: List<ClassificationSection>,
        heightBandOptions: List<HeightBandOption>,
        classificationCodes: (Peak) -> Set<String>,
    ): String =
        LogSummaryFormatter.summaryText(
            schema = schema,
            rows = rows(
                schema = schema,
                peaks = peaks,
                loggedPeakIds = loggedPeakIds,
                classificationSections = classificationSections,
                heightBandOptions = heightBandOptions,
                classificationCodes = classificationCodes,
            ),
        )

    fun rows(
        schema: FilterSchema,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        classificationSections: List<ClassificationSection>,
        heightBandOptions: List<HeightBandOption>,
        classificationCodes: (Peak) -> Set<String>,
    ): List<LogSummaryRowData> =
        when (schema) {
            FilterSchema.Classification -> classificationSections.flatMap { section ->
                listOf(LogSummaryFormatter.heading(section.title)) + section.options.map { option ->
                    val matching = peaks.filter { option.code in classificationCodes(it) }
                    rowData(option.title.substringBefore(" ("), matching, loggedPeakIds)
                }
            }
            FilterSchema.Height -> heightBandOptions.map { option ->
                rowData(option.title, peaks.filter(option.includes), loggedPeakIds)
            }
        }

    private fun rowData(title: String, matching: List<Peak>, loggedPeakIds: Set<String>): LogSummaryRowData =
        LogSummaryRowData(
            title = title,
            loggedCount = matching.count { it.mvIndex in loggedPeakIds },
            totalCount = matching.size,
        )
}
