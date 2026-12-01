package ie.baregps.worldwide

import android.app.AlertDialog
import android.widget.LinearLayout
import ie.baregps.worldwide.data.Peak

class LogRegisterDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val logRegisterDialogBuilder: LogRegisterDialogBuilder,
    private val query: () -> String,
    private val setQuery: (String) -> Unit,
    private val peaks: () -> List<Peak>,
    private val loggedPeakIds: () -> Set<String>,
    private val logSummaryText: () -> String,
    private val addSummarySchemaSegmented: LinearLayout.() -> Unit,
    private val toggleLoggedPeak: (Peak) -> Unit,
    private val showShareDialog: () -> Unit,
    private val onShown: (AlertDialog) -> Unit,
) {
    fun show() {
        onShown(
            panelDialogHost.showPanelDialog(
                title = "Log Register",
                bottomActions = listOf(
                    PanelDialogAction("Save/Share...", dismissesDialog = false) { showShareDialog() },
                ),
            ) {
                logRegisterDialogBuilder.build(
                    parent = this,
                    query = query(),
                    peaks = peaks(),
                    loggedPeakIds = loggedPeakIds(),
                    logSummaryText = logSummaryText(),
                    addSummarySchemaSegmented = addSummarySchemaSegmented,
                    onSearch = setQuery,
                    onClearSearch = { setQuery("") },
                    onTogglePeak = { peak ->
                        toggleLoggedPeak(peak)
                        logRegisterDialogBuilder.updateSummary(logSummaryText())
                    },
                )
            }
        )
    }

    fun showSearch() {
        logRegisterDialogBuilder.showSearchDialog(
            currentQuery = query(),
            onSearch = { text ->
                setQuery(text)
                show()
            },
            onClear = {
                setQuery("")
                show()
            },
        )
    }

    fun showFilteredListShare(onPdf: () -> Unit, onCsv: () -> Unit) {
        logRegisterDialogBuilder.showFilteredListShareDialog(
            onPdf = onPdf,
            onCsv = onCsv,
        )
    }

    fun showLogRegisterShare(
        onSummaryPdf: () -> Unit,
        onFullDatabasePdf: () -> Unit,
        onFullDatabaseCsv: () -> Unit,
    ) {
        logRegisterDialogBuilder.showLogRegisterShareDialog(
            onSummaryPdf = onSummaryPdf,
            onFullDatabasePdf = onFullDatabasePdf,
            onFullDatabaseCsv = onFullDatabaseCsv,
        )
    }
}
