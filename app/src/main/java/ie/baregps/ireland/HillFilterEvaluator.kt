package ie.baregps.ireland

import ie.baregps.ireland.core.HillFilterCore
import ie.baregps.ireland.data.Peak

class HillFilterEvaluator(
    private val peaks: List<Peak>,
    private val highestHundredIds: Set<String>,
    private val localHundredPeakIds: Set<String>,
    private val rangeHighpointIds: Set<String>,
    private val provinceTopFiftyIds: Set<String>,
) {
    fun filteredPeaks(filterState: HillFilterState): List<Peak> =
        when (filterState.selectedSchema) {
            FilterSchema.Classification -> {
                HillFilterCore.filterByClassifications(
                    peaks = peaks,
                    selectedCodes = filterState.selectedClassificationCodes,
                    highestHundredIds = highestHundredIds,
                    localHundredPeakIds = localHundredPeakIds,
                    rangeHighpointIds = rangeHighpointIds,
                    provinceTopFiftyIds = provinceTopFiftyIds,
                )
            }
            FilterSchema.Height -> {
                HillFilterCore.filterByHeightBands(
                    peaks = peaks,
                    selectedBandIds = filterState.selectedHeightBandIds,
                )
            }
        }

    fun classificationSections(): List<ClassificationSection> =
        HillFilterOptions.classificationSections(filterOptions())

    fun filterOptions(): List<FilterOption> =
        HillFilterOptions.classificationOptions(
            peaks = peaks,
            localHundredPeakIds = localHundredPeakIds,
            classificationCodes = ::classificationCodes,
        )

    fun heightBandOptions(): List<HeightBandOption> =
        HillFilterOptions.heightBandOptions(peaks)

    fun classificationCodes(peak: Peak): Set<String> =
        HillFilterCore.classificationCodes(
            peak = peak,
            highestHundredIds = highestHundredIds,
            localHundredPeakIds = localHundredPeakIds,
            rangeHighpointIds = rangeHighpointIds,
            provinceTopFiftyIds = provinceTopFiftyIds,
        )
}
