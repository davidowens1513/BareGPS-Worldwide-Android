package ie.baregps.worldwide

import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.distanceMeters
import ie.baregps.worldwide.data.Peak
import java.util.Locale

object HillSelectionSets {
    fun highestHundredIds(peaks: List<Peak>): Set<String> =
        peaks
            .filter { it.prominenceM >= 100.0 }
            .sortedWith(peakHeightProminenceNameComparator())
            .take(100)
            .map { it.mvIndex }
            .toSet()

    fun rangeHighpointIds(peaks: List<Peak>): Set<String> =
        peaks
            .groupBy { it.rangeName.trim() }
            .filterKeys { it.isNotBlank() }
            .values
            .mapNotNull { groupedPeaks ->
                groupedPeaks.maxWithOrNull(compareBy<Peak> { it.heightM }.thenBy { it.prominenceM })?.mvIndex
            }
            .toSet()

    fun provinceTopFiftyIds(peaks: List<Peak>): Set<String> =
        peaks
            .groupBy { it.classification.trim().uppercase(Locale.getDefault()) }
            .filterKeys { it in provinceClassificationCodes }
            .flatMap { (_, groupedPeaks) ->
                groupedPeaks
                    .sortedWith(peakHeightProminenceNameComparator())
                    .take(50)
                    .map { it.mvIndex }
            }
            .toSet()

    fun nearestHundredIds(peaks: List<Peak>, latitude: Double, longitude: Double): Set<String> {
        val origin = GeoPoint(latitude, longitude)
        return peaks
            .sortedWith(
                compareBy<Peak> {
                    distanceMeters(origin, GeoPoint(it.latitude, it.longitude))
                }.thenBy { it.name },
            )
            .take(100)
            .map { it.mvIndex }
            .toSet()
    }

    private fun peakHeightProminenceNameComparator(): Comparator<Peak> =
        compareByDescending<Peak> { it.heightM }
            .thenByDescending { it.prominenceM }
            .thenBy { it.name }

    private val provinceClassificationCodes = setOf("CONNACHT", "LEINSTER", "MUNSTER", "ULSTER")
}
