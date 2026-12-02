package ie.baregps.worldwide

import java.io.File

class SavedGpxFileWorkflowController(
    private val actionCoordinator: SavedGpxFileActionCoordinator,
    private val gpxImportManager: GpxImportManager,
    private val gpxStorage: GpxFileStore,
    private val savedGpxDialogBuilder: SavedGpxDialogBuilder,
    private val exportSharer: ExportSharer,
    private val handleImportResult: (Result<ImportedGpxResult>, String, Boolean) -> Unit,
    private val refreshSavedGpxFilesDialog: () -> Unit,
    private val showAppDialog: (String, String, List<String>) -> Unit,
) {
    fun open(file: File) {
        actionCoordinator.open {
            handleImportResult(
                gpxImportManager.importFromFile(file),
                "Unable to open saved GPX file.",
                false,
            )
        }
    }

    fun share(file: File) {
        actionCoordinator.open {
            exportSharer.shareExistingFile(file, "application/gpx+xml", "Could not share the selected GPX file.")
        }
    }

    fun promptRename(file: File) {
        savedGpxDialogBuilder.promptRename(file) { selectedFile, proposedName ->
            runCatching { gpxStorage.renameSaved(selectedFile, proposedName) }
                .onSuccess { refreshSavedGpxFilesDialog() }
                .onFailure { error ->
                    showAppDialog("Rename Failed", error.localizedMessage ?: "Could not rename the selected GPX file.", emptyList())
                }
        }
    }

    fun confirmDelete(file: File) {
        savedGpxDialogBuilder.confirmDelete(file) { selectedFile ->
            if (gpxStorage.deleteSaved(selectedFile)) {
                refreshSavedGpxFilesDialog()
            } else {
                showAppDialog("Delete Failed", "Could not delete the selected GPX file.", emptyList())
            }
        }
    }
}
