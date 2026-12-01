package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak
import java.util.Locale

object LogRegisterSorter {
    fun sortedPeaks(peaks: List<Peak>, query: String, loggedPeakIds: Set<String>): List<Peak> {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isBlank()) {
            return peaks.sortedBy { it.name.lowercase(Locale.getDefault()) }
        }
        return peaks
            .filter { normalizedQuery in it.searchableText }
            .sortedWith(
                compareBy<Peak> { searchRank(it, normalizedQuery) }
                    .thenBy { it.name.lowercase(Locale.getDefault()) },
            )
    }

    private fun searchRank(peak: Peak, query: String): Int {
        val name = peak.name.lowercase(Locale.getDefault())
        val alternate = peak.alternateHillName.lowercase(Locale.getDefault())
        val range = peak.rangeName.lowercase(Locale.getDefault())
        return when {
            name.startsWith(query) -> 0
            alternate.startsWith(query) -> 1
            query in name -> 2
            query in alternate -> 3
            query in range -> 4
            else -> 5
        }
    }
}
