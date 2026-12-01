package ie.baregps.worldwide

object ExportDisplay {
    fun preparingMessage(fileName: String): String =
        when {
            fileName.endsWith(".pdf", ignoreCase = true) -> "Preparing PDF..."
            fileName.endsWith(".csv", ignoreCase = true) -> "Preparing CSV..."
            else -> "Preparing file..."
        }
}
