package ie.baregps.worldwide

import android.content.Context
import android.location.Location
import java.io.File

interface GpxFileStore {
    fun saveRecording(trackName: String, locations: List<Location>): File
    fun saveRecordingSegments(trackName: String, segments: List<List<Location>>): File
    fun saveRecordingDiagnostics(trackName: String, diagnosticsJsonLines: String): File?
    fun saveImported(imported: GpxImport, sourceName: String?, timestamp: String): File
    fun saveImportedAs(imported: GpxImport, rawName: String): File
    fun renameSaved(file: File, rawName: String): File
    fun deleteSaved(file: File): Boolean
    fun savedFiles(): List<File>
    fun savedDirectory(): File
}

class GpxStorage(private val context: Context) : GpxFileStore {
    override fun saveRecording(trackName: String, locations: List<Location>): File {
        val file = uniqueSavedFile(trackName)
        file.writeText(GpxAndroidAdapter.trackXml(trackName, locations, fallbackTimeMillis = System.currentTimeMillis()))
        return file
    }

    override fun saveRecordingSegments(trackName: String, segments: List<List<Location>>): File {
        val file = uniqueSavedFile(trackName)
        file.writeText(GpxAndroidAdapter.trackSegmentsXml(trackName, segments, fallbackTimeMillis = System.currentTimeMillis()))
        return file
    }

    override fun saveRecordingDiagnostics(trackName: String, diagnosticsJsonLines: String): File? {
        if (diagnosticsJsonLines.isBlank()) return null
        val safeBase = GpxFileSupport.safeFileBaseName(trackName, GpxFileSupport.RECORDING_FILE_FALLBACK_NAME)
        val file = uniqueFile(
            directory = File(context.getExternalFilesDir(null), "Recording Diagnostics").apply { mkdirs() },
            baseName = "$safeBase-diagnostics",
            extension = "jsonl",
        )
        file.writeText(diagnosticsJsonLines)
        return file
    }

    override fun saveImported(imported: GpxImport, sourceName: String?, timestamp: String): File {
        val baseName = sourceName?.ifBlank { null } ?: GpxFileSupport.IMPORTED_GPX_FALLBACK_NAME
        val file = File(savedDirectory(), GpxFileSupport.timestampedFileName(baseName, timestamp, "Imported-GPX"))
        file.writeText(GpxAndroidAdapter.importedXml(imported, baseName))
        return file
    }

    override fun saveImportedAs(imported: GpxImport, rawName: String): File {
        val baseName = GpxFileSupport.safeFileBaseName(rawName, GpxFileSupport.IMPORTED_GPX_FALLBACK_NAME)
        val file = uniqueSavedFile(baseName)
        file.writeText(GpxAndroidAdapter.importedXml(imported, baseName))
        return file
    }

    override fun renameSaved(file: File, rawName: String): File {
        val target = uniqueSavedFile(
            baseName = GpxFileSupport.safeFileBaseName(rawName, file.nameWithoutExtension.ifBlank { GpxFileSupport.RECORDING_FILE_FALLBACK_NAME }),
            existing = file,
        )
        if (file.canonicalPath == target.canonicalPath) return file
        val moved = file.renameTo(target)
        if (!moved) {
            file.copyTo(target, overwrite = false)
            if (!file.delete()) {
                target.delete()
                error("Could not remove old GPX file.")
            }
        }
        return target
    }

    override fun deleteSaved(file: File): Boolean =
        file.exists() && file.delete()

    override fun savedFiles(): List<File> =
        savedDirectory()
            .listFiles { file -> GpxFileSupport.isGpxFileName(file.name) }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

    override fun savedDirectory(): File =
        File(context.getExternalFilesDir(null), "GPX Recordings").apply { mkdirs() }

    private fun uniqueSavedFile(baseName: String, existing: File? = null): File {
        val safeBase = GpxFileSupport.safeFileBaseName(baseName, GpxFileSupport.RECORDING_FILE_FALLBACK_NAME)
        var candidate = File(savedDirectory(), "$safeBase.gpx")
        if (existing != null && candidate.canonicalPath == existing.canonicalPath) return candidate
        var suffix = 2
        while (candidate.exists()) {
            candidate = File(savedDirectory(), "$safeBase-$suffix.gpx")
            if (existing != null && candidate.canonicalPath == existing.canonicalPath) return candidate
            suffix += 1
        }
        return candidate
    }

    private fun uniqueFile(directory: File, baseName: String, extension: String): File {
        var candidate = File(directory, "$baseName.$extension")
        var suffix = 2
        while (candidate.exists()) {
            candidate = File(directory, "$baseName-$suffix.$extension")
            suffix += 1
        }
        return candidate
    }
}
