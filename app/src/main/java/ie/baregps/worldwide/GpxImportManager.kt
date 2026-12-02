package ie.baregps.worldwide

import android.content.ContentResolver
import android.net.Uri
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.Reader
import org.xml.sax.SAXException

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
            contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
                if (descriptor.length > MAXIMUM_IMPORT_BYTES) throw GpxImportTooLargeException()
            }
            val imported = contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                parseLimited(reader)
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
            if (file.length() > MAXIMUM_IMPORT_BYTES) throw GpxImportTooLargeException()
            val imported = file.bufferedReader().use(::parseLimited)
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

    private fun parseLimited(reader: Reader): GpxImport {
        val xml = StringBuilder()
        val buffer = CharArray(8_192)
        var characterCount = 0L
        while (true) {
            val count = reader.read(buffer)
            if (count < 0) break
            characterCount += count
            if (characterCount > MAXIMUM_IMPORT_CHARACTERS) throw GpxImportTooLargeException()
            xml.append(buffer, 0, count)
        }
        return GpxAndroidAdapter.parseImport(xml.toString())
    }

    private companion object {
        const val MAXIMUM_IMPORT_BYTES = 20L * 1024L * 1024L
        const val MAXIMUM_IMPORT_CHARACTERS = 20L * 1024L * 1024L
    }
}

class GpxImportTooLargeException : IOException()

object GpxImportFailureMessages {
    fun forThrowable(error: Throwable, fallbackMessage: String): String = when (error) {
        is GpxImportTooLargeException ->
            "The selected GPX file is too large to import. Choose a file smaller than 20 MB."
        is FileNotFoundException, is SecurityException ->
            "The selected file could not be opened. It may have been moved, deleted, or no longer be available to BareGPS Worldwide."
        is SAXException ->
            "The selected file is not valid GPX XML. Choose a valid .gpx file and try again."
        is IllegalStateException -> if (error.message?.contains("DOCTYPE", ignoreCase = true) == true) {
            "This GPX file uses an unsupported XML format. Choose a standard GPX file and try again."
        } else {
            fallbackMessage
        }
        is IOException ->
            "The selected GPX file could not be read. Check the file and try again."
        else -> fallbackMessage
    }
}
