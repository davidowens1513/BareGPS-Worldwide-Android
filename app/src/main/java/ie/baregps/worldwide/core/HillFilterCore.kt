package ie.baregps.worldwide.core

import ie.baregps.worldwide.data.Peak
import java.util.Locale

data class HeightBand(val id: String, val title: String, val includes: (Peak) -> Boolean)

object HillFilterCore {
    private val displayableClassificationCodes = setOf(
        "A",
        "AB",
        "VL",
        "HH",
        "4",
        "BIN",
        "L100",
        "RHP",
        "COH",
        "PT50_CONNACHT",
        "PT50_LEINSTER",
        "PT50_MUNSTER",
        "PT50_ULSTER",
        "F",
        "HEW",
        "MA",
        "HU",
        "TU",
        "P500",
        "P600",
    )

    val heightBands: List<HeightBand> = listOf(
        HeightBand("600_plus", "600m+") { it.heightM >= 600.0 },
        HeightBand("500_600", "500-600m") { it.heightM >= 500.0 && it.heightM < 600.0 },
        HeightBand("400_500", "400-500m") { it.heightM >= 400.0 && it.heightM < 500.0 },
        HeightBand("300_400", "300-400m") { it.heightM >= 300.0 && it.heightM < 400.0 },
        HeightBand("200_300", "200-300m") { it.heightM >= 200.0 && it.heightM < 300.0 },
        HeightBand("100_200", "100-200m") { it.heightM >= 100.0 && it.heightM < 200.0 },
        HeightBand("0_100", "0-100m") { it.heightM < 100.0 },
    )

    fun classificationCodes(
        peak: Peak,
        highestHundredIds: Set<String> = emptySet(),
        localHundredPeakIds: Set<String> = emptySet(),
        rangeHighpointIds: Set<String> = emptySet(),
        provinceTopFiftyIds: Set<String> = emptySet(),
    ): Set<String> {
        val codes = mutableSetOf<String>()
        if (peak.prominenceM >= 100) codes += "HU"
        if (peak.prominenceM >= 150) codes += "MA"
        if (peak.prominenceM >= 30) codes += "TU"
        if (peak.heightM >= 500 && peak.prominenceM >= 30) codes += "A"
        if (peak.heightM >= 914.4) codes += "F"
        if (peak.heightM >= 609.6 && peak.prominenceM >= 30) codes += "HEW"
        if (peak.heightM >= 500 && peak.prominenceM >= 15 && peak.prominenceM < 30) codes += "AB"
        if (peak.heightM >= 100 && peak.heightM < 400 && peak.prominenceM >= 100) codes += "BIN"
        if (peak.heightM >= 600 && peak.prominenceM >= 15) codes += "VL"
        if (peak.heightM >= 400 && peak.heightM < 500 && peak.prominenceM >= 30) codes += "4"
        if (peak.prominenceM >= 500) codes += "P500"
        if (peak.prominenceM >= 600) codes += "P600"
        if (peak.mvIndex in highestHundredIds) codes += "HH"
        if (peak.mvIndex in localHundredPeakIds) codes += "L100"
        if (peak.mvIndex in rangeHighpointIds) codes += "RHP"
        if (peak.mvIndex in provinceTopFiftyIds) {
            when (peak.classification.trim().uppercase(Locale.getDefault())) {
                "CONNACHT" -> codes += "PT50_CONNACHT"
                "LEINSTER" -> codes += "PT50_LEINSTER"
                "MUNSTER" -> codes += "PT50_MUNSTER"
                "ULSTER" -> codes += "PT50_ULSTER"
            }
        }
        if (peak.highpointAreaNames.isNotBlank()) codes += "COH"
        if (codes.none { it in displayableClassificationCodes }) codes += "OTHER"
        return codes
    }

    fun filterByClassifications(
        peaks: List<Peak>,
        selectedCodes: Set<String>,
        highestHundredIds: Set<String> = emptySet(),
        localHundredPeakIds: Set<String> = emptySet(),
        rangeHighpointIds: Set<String> = emptySet(),
        provinceTopFiftyIds: Set<String> = emptySet(),
    ): List<Peak> {
        if (selectedCodes.isEmpty()) return peaks
        return peaks.filter { peak ->
            classificationCodes(peak, highestHundredIds, localHundredPeakIds, rangeHighpointIds, provinceTopFiftyIds)
                .any { it in selectedCodes }
        }
    }

    fun filterByHeightBands(peaks: List<Peak>, selectedBandIds: Set<String>): List<Peak> {
        if (selectedBandIds.isEmpty()) return peaks
        val selectedBands = heightBands.filter { it.id in selectedBandIds }
        return peaks.filter { peak -> selectedBands.any { it.includes(peak) } }
    }
}
