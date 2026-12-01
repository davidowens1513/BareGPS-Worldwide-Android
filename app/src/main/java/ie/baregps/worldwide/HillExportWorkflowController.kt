package ie.baregps.worldwide

import ie.baregps.worldwide.data.Peak

class HillExportWorkflowController(
    private val logRegisterDialogController: LogRegisterDialogController,
    private val hillExportCoordinator: HillExportCoordinator,
    private val filteredPeaks: () -> List<Peak>,
    private val allPeaks: () -> List<Peak>,
    private val loggedPeakIds: () -> Set<String>,
) {
    fun showFilteredListShareDialog() {
        logRegisterDialogController.showFilteredListShare(
            onPdf = ::shareFilteredPeaksPdf,
            onCsv = ::shareFilteredPeaksCsv,
        )
    }

    fun showLogRegisterShareDialog() {
        logRegisterDialogController.showLogRegisterShare(
            onSummaryPdf = ::shareLoggedSummaryPdf,
            onFullDatabasePdf = ::shareFullDatabasePdf,
            onFullDatabaseCsv = ::shareFullDatabaseCsv,
        )
    }

    private fun shareFilteredPeaksPdf() {
        hillExportCoordinator.shareFilteredPeaksPdf(filteredPeaks(), loggedPeakIds())
    }

    private fun shareFilteredPeaksCsv() {
        hillExportCoordinator.shareFilteredPeaksCsv(filteredPeaks(), loggedPeakIds())
    }

    private fun shareLoggedSummaryPdf() {
        hillExportCoordinator.shareLoggedSummaryPdf(allPeaks(), loggedPeakIds())
    }

    private fun shareFullDatabaseCsv() {
        hillExportCoordinator.shareFullDatabaseCsv(allPeaks(), loggedPeakIds())
    }

    private fun shareFullDatabasePdf() {
        hillExportCoordinator.shareFullDatabasePdf(allPeaks(), loggedPeakIds())
    }
}
