package ie.baregps.worldwide

import java.util.Locale
import kotlin.math.roundToInt

data class LogSummaryRowData(
    val title: String,
    val loggedCount: Int,
    val totalCount: Int,
    val isHeading: Boolean = false,
)

object LogSummaryFormatter {
    private const val TITLE_WIDTH = 15

    fun summaryText(schema: FilterSchema, rows: List<LogSummaryRowData>): String =
        buildString {
            appendLine("%-${TITLE_WIDTH}s %4s %4s %4s".format(Locale.US, "List", "Log", "Tot", "%"))
            appendLine("─".repeat(TITLE_WIDTH + 1 + 4 + 1 + 4 + 1 + 4))
            if (schema == FilterSchema.Height) appendLine("Height Bands")
            appendLine("─".repeat(TITLE_WIDTH + 1 + 4 + 1 + 4 + 1 + 4))
            rows.forEach { row ->
                appendLine(if (row.isHeading) headingText(row.title) else rowText(row))
            }
        }

    fun rowText(row: LogSummaryRowData): String {
        val percent = if (row.totalCount == 0) 0 else ((row.loggedCount.toDouble() / row.totalCount) * 100).roundToInt()
        return "%-${TITLE_WIDTH}s %4d %4d %3d%%".format(
            Locale.getDefault(),
            compactTitle(row.title),
            row.loggedCount,
            row.totalCount,
            percent,
        )
    }

    fun heading(title: String): LogSummaryRowData =
        LogSummaryRowData(title = title, loggedCount = 0, totalCount = 0, isHeading = true)

    private fun headingText(title: String): String =
        title.trim()

    private fun compactTitle(title: String): String {
        val trimmed = title.trim()
        return if (trimmed.length <= TITLE_WIDTH) trimmed else trimmed.take(TITLE_WIDTH - 1) + "…"
    }
}
