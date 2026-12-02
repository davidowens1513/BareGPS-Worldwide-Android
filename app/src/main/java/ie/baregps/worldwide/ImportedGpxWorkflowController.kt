package ie.baregps.worldwide

import android.net.Uri
import org.maplibre.android.maps.MapLibreMap

class ImportedGpxWorkflowController(
    private val gpxImportManager: GpxImportManager,
    private val gpxDialogBuilder: GpxDialogBuilder,
    private val importedGpxMapController: ImportedGpxMapController,
    private val map: () -> MapLibreMap?,
    private val waypointMarkerColor: () -> Int,
    private val importedTrackColor: () -> Int,
    private val refreshGpxHandlingDialogIfOpen: () -> Unit,
    private val showAppDialog: (String, String, List<String>) -> Unit,
) {
    fun importFromUri(uri: Uri) {
        handleImportResult(
            result = gpxImportManager.importFromUri(uri),
            fallbackFailureMessage = "Unable to import selected file.",
        )
    }

    fun handleImportResult(result: Result<ImportedGpxResult>, fallbackFailureMessage: String) {
        handleImportResult(result, fallbackFailureMessage, showSuccessDialog = true)
    }

    fun handleImportResult(result: Result<ImportedGpxResult>, fallbackFailureMessage: String, showSuccessDialog: Boolean) {
        result.onSuccess { imported ->
            when (val decision = imported.decision) {
                is GpxImportDecision.EmptyImportDialog ->
                    showAppDialog(decision.title, decision.message, emptyList())
                GpxImportDecision.ShowImport ->
                    show(imported.imported, imported.displayName, showSuccessDialog)
            }
        }.onFailure { error ->
            showAppDialog(
                "GPX Import Failed",
                GpxImportFailureMessages.forThrowable(error, fallbackFailureMessage),
                emptyList(),
            )
        }
    }

    fun saveCurrentImport() {
        val imported = importedGpxMapController.currentImport
        if (imported == null || (imported.waypoints.isEmpty() && imported.trackSegments.isEmpty())) {
            return
        }
        gpxDialogBuilder.promptImportedName(importedGpxMapController.currentName ?: GpxFileSupport.IMPORTED_GPX_FALLBACK_NAME) { proposedName ->
            runCatching { gpxImportManager.saveImportedAs(imported, proposedName) }
                .onSuccess { file ->
                    showAppDialog("Imported GPX Saved", file.name, listOf("Saved to GPX Recordings."))
                }
                .onFailure {
                    showAppDialog(
                        "Save GPX Failed",
                        "The imported GPX could not be saved. Check available storage and try again.",
                        emptyList(),
                    )
                }
        }
    }

    fun hasImportOnMap(): Boolean =
        importedGpxMapController.hasImportedGpx()

    fun clear() {
        importedGpxMapController.clear(map())
        refreshGpxHandlingDialogIfOpen()
    }

    fun redrawWithCurrentColors() {
        val imported = importedGpxMapController.currentImport
        val importedName = importedGpxMapController.currentName
        if (imported != null && importedName != null) {
            show(imported, importedName, showSuccessDialog = false)
        }
    }

    private fun show(imported: GpxImport, fileName: String, showSuccessDialog: Boolean) {
        val shown = importedGpxMapController.show(
            map = map(),
            imported = imported,
            fileName = fileName,
            waypointMarkerColor = waypointMarkerColor(),
            importedTrackColor = importedTrackColor(),
        )
        if (!shown) {
            showAppDialog("GPX Import Failed", "Map is not ready yet. Try opening the GPX again.", emptyList())
            return
        }
        refreshGpxHandlingDialogIfOpen()
        if (showSuccessDialog) {
            showAppDialog(
                "GPX Imported",
                fileName,
                listOf("${imported.waypoints.size} waypoint(s), ${imported.trackSegments.size} track segment(s)"),
            )
        }
    }
}
