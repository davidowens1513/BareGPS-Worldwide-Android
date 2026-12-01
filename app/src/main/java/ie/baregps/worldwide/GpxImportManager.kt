package ie.baregps.worldwide

import android.content.ContentResolver
import android.net.Uri
import java.io.File

data class ImportedGpxResult(
    val displayName: String,
    val imported: GpxImport,
    val decision: GpxImportDecision,
)

class GpxImportManager(
    private val contentResolver: ContentResolver,
    private val gpxStorage: GpxFileStore,
) {
    fun importFromUri(uri: Uri): Result<ImportedGpxResult> {
        val name = GpxFileSupport.importedDisplayName(uri.lastPathSegment)
        return runCatching {
            val imported = contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                GpxAndroidAdapter.parseImport(reader.readText())
            } ?: error("Unable to open selected GPX file.")
            ImportedGpxResult(
                displayName = name,
                imported = imported,
                decision = GpxImportDecisions.forImportedGpx(imported),
            )
        }
    }

    fun importFromFile(file: File): Result<ImportedGpxResult> =
        runCatching {
            val imported = GpxAndroidAdapter.parseImport(file.readText())
            ImportedGpxResult(
                displayName = file.nameWithoutExtension,
                imported = imported,
                decision = GpxImportDecisions.forImportedGpx(imported),
            )
        }

    fun saveImported(imported: GpxImport, sourceName: String?, timestamp: String): File =
        gpxStorage.saveImported(imported, sourceName, timestamp)

    fun saveImportedAs(imported: GpxImport, rawName: String): File =
        gpxStorage.saveImportedAs(imported, rawName)
}
