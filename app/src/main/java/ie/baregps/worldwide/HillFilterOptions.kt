package ie.baregps.worldwide

import ie.baregps.worldwide.core.HillFilterCore
import ie.baregps.worldwide.data.Peak

object HillFilterOptions {
    private val orderedClassifications = listOf(
        "A" to "Arderin (Ard)",
        "AB" to "Arderin Beg (Ard Beg)",
        "VL" to "Vandeleur-Lynam (VL)",
        "HH" to "Highest Hundred (HH)",
        "4" to "Carn",
        "BIN" to "Binnion (Bin)",
        "L100" to "Nearest 100",
        "RHP" to "Range Highpoint",
        "COH" to "County Highpoint",
        "PT50_CONNACHT" to "Connacht Top 50",
        "PT50_LEINSTER" to "Leinster Top 50",
        "PT50_MUNSTER" to "Munster Top 50",
        "PT50_ULSTER" to "Ulster Top 50",
        "F" to "Furth",
        "HEW" to "Hewitt",
        "MA" to "Marilyn",
        "HU" to "Hump",
        "TU" to "TuMP",
        "P500" to "P500",
        "P600" to "P600",
        "OTHER" to "Other",
    )

    private val irishClassificationCodes = listOf(
        "A", "AB", "VL", "HH", "4", "BIN", "L100", "RHP", "COH",
        "PT50_CONNACHT", "PT50_LEINSTER", "PT50_MUNSTER", "PT50_ULSTER", "OTHER",
    )
    private val britishClassificationCodes = listOf("F", "HEW", "MA", "HU", "TU")
    private val groupedClassificationCodes = irishClassificationCodes + britishClassificationCodes

    fun classificationOptions(
        peaks: List<Peak>,
        localHundredPeakIds: Set<String>,
        classificationCodes: (Peak) -> Set<String>,
    ): List<FilterOption> =
        orderedClassifications.map { (code, title) ->
            val count = if (code == "L100") localHundredPeakIds.size else peaks.count { code in classificationCodes(it) }
            FilterOption(code, title, count)
        }.filter { it.count > 0 || it.code == "L100" }

    fun classificationSections(options: List<FilterOption>): List<ClassificationSection> {
        val optionsByCode = options.associateBy { it.code }
        fun section(title: String, codes: List<String>) =
            ClassificationSection(title, codes.mapNotNull(optionsByCode::get))

        return listOf(
            section("Irish Categories", irishClassificationCodes),
            section("British Categories", britishClassificationCodes),
            section("Other Categories", options.map { it.code } - groupedClassificationCodes.toSet()),
        ).filter { it.options.isNotEmpty() }
    }

    fun heightBandOptions(peaks: List<Peak>): List<HeightBandOption> =
        HillFilterCore.heightBands.map { band ->
            HeightBandOption(band.id, band.title, band.includes).apply {
                count = peaks.count(includes)
            }
        }.filter { it.count > 0 }
}
