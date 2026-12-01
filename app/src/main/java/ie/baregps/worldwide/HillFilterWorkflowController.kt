package ie.baregps.worldwide

class HillFilterWorkflowController(
    private val hillFilterState: HillFilterState,
    private val saveCurrentFilterSelections: () -> Unit,
    private val refreshPeakMarkers: () -> Unit,
    private val updateFilterDialogLabels: () -> Unit,
    private val showNearestHundredSetupDialog: () -> Unit,
    private val showFiltersDialog: () -> Unit,
) {
    fun selectClassification(option: FilterOption, needsNearestHundredSetup: Boolean) {
        if (needsNearestHundredSetup) {
            showNearestHundredSetupDialog()
            return
        }
        hillFilterState.toggleClassification(option.code)
        refreshSelection()
    }

    fun selectHeightBand(option: HeightBandOption) {
        hillFilterState.toggleHeightBand(option.id)
        refreshSelection()
    }

    fun selectSchema(schema: FilterSchema) {
        hillFilterState.selectSchema(schema)
        saveCurrentFilterSelections()
        refreshPeakMarkers()
        showFiltersDialog()
    }

    private fun refreshSelection() {
        saveCurrentFilterSelections()
        refreshPeakMarkers()
        updateFilterDialogLabels()
    }
}
