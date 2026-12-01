package ie.baregps.worldwide

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File

class ExportSharer(
    private val context: Context,
    private val packageName: String,
    private val onFailure: (String) -> Unit,
    private val onStarted: (String) -> Unit = {},
    private val onFinished: () -> Unit = {},
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    fun shareCsv(fileName: String, rows: List<List<String>>) {
        shareGeneratedCsv(fileName) { rows }
    }

    fun shareGeneratedCsv(fileName: String, rowsProvider: () -> List<List<String>>) {
        runExport(
            exportName = fileName,
            failureMessage = "Could not prepare the CSV for sharing.",
            build = {
                val file = exportFile(fileName)
                val csvText = CsvExportWriter.text(rowsProvider())
                file.writeText(csvText, Charsets.UTF_8)
                file
            },
            mimeType = "text/csv",
        )
    }

    fun sharePdf(
        fileName: String,
        title: String,
        lines: List<String>,
        summaryText: Boolean = false,
        compactText: Boolean = false,
    ) {
        shareGeneratedPdf(fileName, title, summaryText = summaryText, compactText = compactText) { lines }
    }

    fun shareGeneratedPdf(
        fileName: String,
        title: String,
        summaryText: Boolean = false,
        compactText: Boolean = false,
        linesProvider: () -> List<String>,
    ) {
        runExport(
            exportName = fileName,
            failureMessage = "Could not prepare the PDF for sharing.",
            build = {
                val file = exportFile(fileName)
                PdfExportWriter.write(file, title, linesProvider(), summaryText = summaryText, compactText = compactText)
                file
            },
            mimeType = "application/pdf",
        )
    }

    fun shareExistingFile(file: File, mimeType: String, failureMessage: String = "Could not share the selected file.") {
        runCatching { shareFile(file, mimeType) }
            .onFailure { error ->
                Log.e(TAG, "Could not launch share sheet", error)
                onFailure(failureMessage)
            }
    }

    private fun runExport(exportName: String, failureMessage: String, build: () -> File, mimeType: String) {
        Log.i(TAG, "Starting export: $exportName")
        onStarted(exportName)
        Thread {
            val start = SystemClock.elapsedRealtime()
            runCatching { build() }
                .onSuccess { file ->
                    Log.i(TAG, "Built export: ${file.name} (${file.length()} bytes) in ${SystemClock.elapsedRealtime() - start} ms")
                    mainHandler.post {
                        onFinished()
                        runCatching { shareFile(file, mimeType) }
                            .onFailure { error ->
                                Log.e(TAG, "Could not launch share sheet", error)
                                onFailure(failureMessage)
                            }
                    }
                }
                .onFailure { error ->
                    Log.e(TAG, "Could not build export", error)
                    mainHandler.post {
                        onFinished()
                        onFailure(failureMessage)
                    }
                }
        }.start()
    }

    private fun exportFile(fileName: String): File {
        val directory = File(context.getExternalFilesDir(null), "Exports").apply { mkdirs() }
        return File(directory, fileName)
    }

    private fun shareFile(file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${file.name}"))
    }

    private companion object {
        const val TAG = "ExportSharer"
    }
}
