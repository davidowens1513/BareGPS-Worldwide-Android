package ie.baregps.worldwide

import android.os.SystemClock
import android.util.Log
import ie.baregps.worldwide.data.Peak
import java.util.Locale

class HillExportCoordinator(
    private val exportSharer: ExportSharer,
    private val currentHillFilterDescription: () -> String,
    private val orderedClassificationCodes: (Peak) -> List<String>,
    private val logSummaryText: () -> String,
) {
    fun shareFilteredPeaksPdf(peaks: List<Peak>, loggedPeakIds: Set<String>) {
        exportSharer.shareGeneratedPdf("BareGPS-Ireland-Filtered-Hills.pdf", "BareGPS Worldwide - Filtered Hills") {
            val sortedPeaks = peaks.sortedBy { it.name.lowercase(Locale.getDefault()) }
            listOf(
                "## Current Filtered Hills",
                "Filter: ${currentHillFilterDescription()}",
                "Count: ${sortedPeaks.size}",
                "",
            ) + sortedPeaks.map { peak -> HillExportFormatter.filteredPdfLine(peak, peak.mvIndex in loggedPeakIds) }
        }
    }

    fun shareFilteredPeaksCsv(peaks: List<Peak>, loggedPeakIds: Set<String>) {
        exportSharer.shareGeneratedCsv("BareGPS-Ireland-Filtered-Hills.csv") {
            val sortedPeaks = peaks.sortedBy { it.name.lowercase(Locale.getDefault()) }
            val header = HillExportFormatter.filteredHeader
            val metadataRows = listOf(
                listOf("Filter", currentHillFilterDescription()),
                listOf("Count", sortedPeaks.size.toString()),
                List(header.size) { "" },
            )
            val rows = sortedPeaks.map { filteredPeakExportRow(it, loggedPeakIds) }
            metadataRows + listOf(header) + rows
        }
    }

    fun shareLoggedSummaryPdf(peaks: List<Peak>, loggedPeakIds: Set<String>) {
        exportSharer.shareGeneratedPdf("BareGPS-Ireland-Logged.pdf", "BareGPS Worldwide - Logged Hills", summaryText = true) {
            val loggedHillLines = peaks
                .filter { it.mvIndex in loggedPeakIds }
                .sortedBy { it.name.lowercase(Locale.getDefault()) }
                .map(HillExportFormatter::loggedPdfLine)
            listOf("## Summary") +
                logSummaryText().lines() +
                listOf("", "## Logged Hills") +
                loggedHillLines
        }
    }

    fun shareFullDatabaseCsv(peaks: List<Peak>, loggedPeakIds: Set<String>) {
        exportSharer.shareGeneratedCsv("BareGPS-Ireland-Database.csv") {
            val rows = peaks
                .sortedBy { it.name.lowercase(Locale.getDefault()) }
                .map { fullDatabaseFastExportRow(it, loggedPeakIds) }
            listOf(HillExportFormatter.fullDatabaseHeader) + rows
        }
    }

    fun shareFullDatabasePdf(peaks: List<Peak>, loggedPeakIds: Set<String>) {
        exportSharer.shareGeneratedPdf(
            "BareGPS-Ireland-Database.pdf",
            "BareGPS Worldwide - Full Database",
            compactText = true,
        ) {
            val start = SystemClock.elapsedRealtime()
            val header = HillExportFormatter.fullDatabaseHeader.joinToString(" | ")
            val sortedPeaks = peaks.sortedBy { it.name.lowercase(Locale.getDefault()) }
            Log.i(TAG, "Full database PDF sort ${sortedPeaks.size} peaks in ${SystemClock.elapsedRealtime() - start} ms")
            val lines = ArrayList<String>(sortedPeaks.size + 4)
            lines += "## Full Database"
            lines += "Count: ${sortedPeaks.size}"
            lines += ""
            lines += header
            sortedPeaks.forEach { peak ->
                lines += fullDatabasePdfLine(peak, loggedPeakIds)
            }
            Log.i(TAG, "Full database PDF rows in ${SystemClock.elapsedRealtime() - start} ms")
            lines
        }
    }

    private fun filteredPeakExportRow(peak: Peak, loggedPeakIds: Set<String>): List<String> {
        val codes = orderedClassificationCodes(peak)
        return HillExportFormatter.filteredRow(peak, codes, peak.mvIndex in loggedPeakIds)
    }

    private fun fullDatabaseExportRow(peak: Peak, loggedPeakIds: Set<String>): List<String> {
        return HillExportFormatter.fullDatabaseRow(peak, orderedClassificationCodes(peak), peak.mvIndex in loggedPeakIds)
    }

    private fun fullDatabaseFastExportRow(peak: Peak, loggedPeakIds: Set<String>): List<String> {
        return listOf(
            peak.name,
            peak.alternateHillName,
            peak.rangeName,
            peak.administrativeAreaName,
            peak.regionalSubdivisionName,
            "%.1f".format(Locale.US, peak.heightM),
            "%.1f".format(Locale.US, peak.prominenceM),
            ie.baregps.worldwide.core.IrishGrid.referenceForEastingNorthing(
                peak.projectedEastingMeters,
                peak.projectedNorthingMeters,
            ),
            peak.classification,
            if (peak.mvIndex in loggedPeakIds) "Yes" else "No",
        )
    }

    private fun fullDatabasePdfLine(peak: Peak, loggedPeakIds: Set<String>): String {
        return listOf(
            peak.name,
            peak.alternateHillName,
            peak.rangeName,
            peak.administrativeAreaName,
            peak.regionalSubdivisionName,
            "%.1f".format(Locale.US, peak.heightM),
            "%.1f".format(Locale.US, peak.prominenceM),
            ie.baregps.worldwide.core.IrishGrid.referenceForEastingNorthing(
                peak.projectedEastingMeters,
                peak.projectedNorthingMeters,
            ),
            peak.classification,
            if (peak.mvIndex in loggedPeakIds) "Yes" else "No",
        ).joinToString(" | ")
    }

    private companion object {
        const val TAG = "HillExportCoordinator"
    }
}
