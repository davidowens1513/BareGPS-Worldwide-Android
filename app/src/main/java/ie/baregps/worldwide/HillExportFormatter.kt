package ie.baregps.worldwide

import ie.baregps.worldwide.core.IrishGrid
import ie.baregps.worldwide.data.Peak
import java.util.Locale
import kotlin.math.roundToInt

object HillExportFormatter {
    val filteredHeader: List<String> = listOf(
        "MV Index",
        "Name",
        "Alternate Name",
        "Range",
        "County",
        "Province",
        "Height (m)",
        "Prominence (m)",
        "Grid Ref",
        "Latitude",
        "Longitude",
        "Easting",
        "Northing",
        "Raw Classification",
        "Derived Classification Codes",
        "Derived Classification Names",
        "County Highpoint Of",
        "Logged",
    )

    val fullDatabaseHeader: List<String> = listOf(
        "Name",
        "Alternate Name",
        "Range",
        "County",
        "Province",
        "Height (m)",
        "Prominence (m)",
        "Grid Ref",
        "Classes",
        "Logged",
    )

    fun filteredRow(peak: Peak, orderedCodes: List<String>, logged: Boolean): List<String> {
        val names = orderedCodes.map(AppFormatters::classificationTitle)
        return listOf(
            peak.mvIndex,
            peak.name,
            peak.alternateHillName,
            peak.rangeName,
            peak.administrativeAreaName,
            peak.regionalSubdivisionName,
            "%.1f".format(Locale.US, peak.heightM),
            "%.1f".format(Locale.US, peak.prominenceM),
            IrishGrid.referenceForEastingNorthing(peak.projectedEastingMeters, peak.projectedNorthingMeters),
            peak.latitude.toString(),
            peak.longitude.toString(),
            peak.projectedEastingMeters?.let { "%.1f".format(Locale.US, it) }.orEmpty(),
            peak.projectedNorthingMeters?.let { "%.1f".format(Locale.US, it) }.orEmpty(),
            peak.classification,
            orderedCodes.joinToString("|"),
            names.joinToString("|"),
            peak.highpointAreaNames,
            if (logged) "Yes" else "No",
        )
    }

    fun fullDatabaseRow(peak: Peak, orderedCodes: List<String>, logged: Boolean): List<String> {
        val names = orderedCodes.map(AppFormatters::classificationTitle)
        return listOf(
            peak.name,
            peak.alternateHillName,
            peak.rangeName,
            peak.administrativeAreaName,
            peak.regionalSubdivisionName,
            "%.1f".format(Locale.US, peak.heightM),
            "%.1f".format(Locale.US, peak.prominenceM),
            IrishGrid.referenceForEastingNorthing(peak.projectedEastingMeters, peak.projectedNorthingMeters),
            names.joinToString(" | "),
            if (logged) "Yes" else "No",
        )
    }

    fun filteredPdfLine(peak: Peak, logged: Boolean): String {
        val altName = peak.alternateHillName.trim()
        val altFragment = if (altName.isBlank()) "" else " ($altName)"
        val rangeFragment = if (peak.rangeName.isBlank()) "" else " - ${peak.rangeName}"
        val loggedFragment = if (logged) " - Logged" else ""
        return "${peak.name}$altFragment - ${peak.heightM.roundToInt()} m - Prom ${"%.1f".format(Locale.US, peak.prominenceM)} m$rangeFragment$loggedFragment"
    }

    fun loggedPdfLine(peak: Peak): String {
        val altName = peak.alternateHillName.trim()
        val altFragment = if (altName.isBlank()) "" else " ($altName)"
        val rangeFragment = if (peak.rangeName.isBlank()) "" else " - ${peak.rangeName}"
        return "Logged: ${peak.name}$altFragment - ${peak.heightM.roundToInt()} m$rangeFragment"
    }
}
