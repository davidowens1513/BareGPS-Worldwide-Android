package ie.baregps.worldwide

import android.content.Context
import android.location.Location
import android.text.format.Formatter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedGpxFileListItem(
    val file: File,
    val title: String,
    val subtitle: String,
    val label: String,
)

class SavedGpxFileListBuilder(
    private val context: Context,
    private val gpxStorage: GpxFileStore,
    private val recordingSummary: (List<Location>) -> RecordingSummary?,
    private val distanceText: (Double) -> String,
    private val durationText: (Long) -> String,
    private val ascentText: (Double) -> String,
) {
    fun items(): List<SavedGpxFileListItem> =
        gpxStorage.savedFiles().map { file ->
            val summary = parsedSummary(file)
            val dateText = SimpleDateFormat("d MMM yyyy HH:mm", Locale.getDefault()).format(Date(file.lastModified()))
            val sizeText = Formatter.formatFileSize(context, file.length())
            SavedGpxFileListItem(
                file = file,
                title = file.nameWithoutExtension,
                subtitle = SavedGpxDisplay.fileSubtitle(
                    summary = summary,
                    dateText = dateText,
                    sizeText = sizeText,
                    distanceText = distanceText,
                    durationText = durationText,
                    ascentText = ascentText,
                ),
                label = SavedGpxDisplay.fileLabel(
                    fileNameWithoutExtension = file.nameWithoutExtension,
                    summary = summary,
                    dateText = dateText,
                    sizeText = sizeText,
                    distanceText = distanceText,
                    durationText = durationText,
                    ascentText = ascentText,
                ),
            )
        }

    private fun parsedSummary(file: File): SavedGpxSummary? =
        runCatching {
            val locations = GpxAndroidAdapter.trackLocations(file.readText())
            SavedGpxDisplay.summaryFromRecording(
                recordingSummary = recordingSummary(locations),
                pointTimesMillis = locations.map { it.time },
            )
        }.getOrNull()
}
