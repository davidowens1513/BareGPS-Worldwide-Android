package ie.baregps.worldwide

object GpxFileSupport {
    const val IMPORTED_GPX_FALLBACK_NAME = "Imported GPX"
    const val RECORDING_FILE_FALLBACK_NAME = "BareGPS-Worldwide"

    fun safeBaseName(rawName: String, fallback: String): String =
        rawName.replace(Regex("[^A-Za-z0-9._-]+"), "-").trim('-').ifBlank { fallback }

    fun safeFileBaseName(rawName: String, fallback: String): String {
        val trimmed = rawName.trim()
        val withoutExtension = if (trimmed.endsWith(".gpx", ignoreCase = true)) trimmed.dropLast(4) else trimmed
        return safeBaseName(withoutExtension, fallback)
    }

    fun timestampedFileName(rawName: String, timestamp: String, fallback: String): String =
        "${safeBaseName(rawName, fallback)}-$timestamp.gpx"

    fun defaultRecordingName(timestamp: String, existingNames: Collection<String> = emptyList()): String =
        DefaultSaveName.unique(DefaultSaveName.fromRecordingTimestamp(timestamp), existingNames)

    fun resolvedRecordingName(rawName: String, defaultName: String): String =
        rawName.trim().ifBlank { defaultName }

    fun isGpxFileName(fileName: String): Boolean =
        fileName.substringAfterLast('.', missingDelimiterValue = "").equals("gpx", ignoreCase = true)

    fun importedDisplayName(lastPathSegment: String?): String =
        lastPathSegment
            ?.substringAfterLast('/')
            ?.substringBeforeLast('.')
            ?.takeIf { it.isNotBlank() }
            ?: IMPORTED_GPX_FALLBACK_NAME
}
