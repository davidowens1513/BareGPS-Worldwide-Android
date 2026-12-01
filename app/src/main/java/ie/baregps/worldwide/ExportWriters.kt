package ie.baregps.worldwide

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.SystemClock
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import kotlin.math.max
import kotlin.math.roundToInt

object CsvExportWriter {
    fun text(rows: List<List<String>>): String =
        rows.joinToString("\n") { row -> row.joinToString(",") { escapedField(it) } }

    fun escapedField(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"$escaped\"" else escaped
    }
}

object PdfExportWriter {
    fun write(file: File, title: String, lines: List<String>, summaryText: Boolean, compactText: Boolean) {
        if (compactText) {
            FastTextPdfWriter.write(file, title, lines)
            return
        }
        val document = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val leftMargin = 24f
            val contentWidth = pageWidth - (leftMargin * 2).roundToInt()
            val bottomMargin = 24f
            var y = 24f
            var pageNumber = 1
            lateinit var page: PdfDocument.Page
            lateinit var canvas: android.graphics.Canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = if (compactText) 8f else 11f
                typeface = if (summaryText || compactText) Typeface.MONOSPACE else Typeface.DEFAULT
            }
            val groupPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = if (compactText) 8f else 12f
                typeface = Typeface.create(if (compactText) Typeface.MONOSPACE else Typeface.DEFAULT, Typeface.BOLD)
            }

            fun beginPage() {
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                pageNumber += 1
                y = 24f
                canvas.drawText(title, leftMargin, y + 18f, titlePaint)
                y += 44f
            }

            fun finishPage() {
                document.finishPage(page)
            }

            beginPage()
            lines.forEachIndexed { index, rawLine ->
                val isGroupLine = rawLine.startsWith("## ") || (compactText && index == 3)
                val line = if (rawLine.startsWith("## ")) rawLine.drop(3) else rawLine
                val paint = if (isGroupLine) groupPaint else bodyPaint
                val spacing = if (compactText) 3f else 8f
                if (compactText) {
                    val fontMetrics = paint.fontMetrics
                    val lineHeight = fontMetrics.descent - fontMetrics.ascent
                    val maxChars = max(12, (contentWidth / paint.measureText("M")).toInt())
                    val chunks = line.chunked(maxChars).ifEmpty { listOf("") }
                    chunks.forEach { chunk ->
                        if (y + lineHeight + spacing > pageHeight - bottomMargin) {
                            finishPage()
                            beginPage()
                        }
                        if (chunk.isNotEmpty()) {
                            canvas.drawText(chunk, leftMargin, y - fontMetrics.ascent, paint)
                        }
                        y += lineHeight
                    }
                    y += spacing
                } else {
                    val layout = StaticLayout.Builder
                        .obtain(line, 0, line.length, paint, contentWidth)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setLineSpacing(0f, 1f)
                        .setIncludePad(false)
                        .build()
                    if (y + layout.height + spacing > pageHeight - bottomMargin) {
                        finishPage()
                        beginPage()
                    }
                    canvas.save()
                    canvas.translate(leftMargin, y)
                    layout.draw(canvas)
                    canvas.restore()
                    y += layout.height + spacing
                }
            }
            finishPage()

            file.outputStream().use { output -> document.writeTo(output) }
        } finally {
            document.close()
        }
    }
}

private object FastTextPdfWriter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val LEFT_MARGIN = 24
    private const val TOP_MARGIN = 24
    private const val BOTTOM_MARGIN = 24
    private const val TITLE_SIZE = 18
    private const val BODY_SIZE = 8
    private const val BODY_LINE_HEIGHT = 9.5f
    private const val BODY_SPACING = 3f
    private const val TITLE_GAP = 44f

    fun write(file: File, title: String, lines: List<String>) {
        val start = SystemClock.elapsedRealtime()
        val pages = mutableListOf<StringBuilder>()
        var page = newPage(title).also { pages.add(it) }
        var y = TOP_MARGIN + TITLE_GAP
        val maxChars = 120

        lines.forEachIndexed { index, rawLine ->
            val isGroupLine = rawLine.startsWith("## ") || index == 3
            val line = if (rawLine.startsWith("## ")) rawLine.drop(3) else rawLine
            val chunks = line.chunked(maxChars).ifEmpty { listOf("") }
            chunks.forEach { chunk ->
                if (y + BODY_LINE_HEIGHT + BODY_SPACING > PAGE_HEIGHT - BOTTOM_MARGIN) {
                    page = newPage(title).also { pages.add(it) }
                    y = TOP_MARGIN + TITLE_GAP
                }
                if (chunk.isNotEmpty()) {
                    page.appendText(
                        text = chunk,
                        x = LEFT_MARGIN.toFloat(),
                        y = (PAGE_HEIGHT - y - BODY_SIZE).toFloat(),
                        font = if (isGroupLine) "FB" else "FBody",
                        size = BODY_SIZE,
                    )
                }
                y += BODY_LINE_HEIGHT
            }
            y += BODY_SPACING
        }
        Log.i(TAG, "Fast PDF page streams ${pages.size} pages in ${SystemClock.elapsedRealtime() - start} ms")

        file.writeBytes(pdfBytes(pages))
        Log.i(TAG, "Fast PDF wrote ${file.length()} bytes in ${SystemClock.elapsedRealtime() - start} ms")
    }

    private fun newPage(title: String): StringBuilder =
        StringBuilder().apply {
            appendText(
                text = title,
                x = LEFT_MARGIN.toFloat(),
                y = (PAGE_HEIGHT - TOP_MARGIN - TITLE_SIZE).toFloat(),
                font = "FTitle",
                size = TITLE_SIZE,
            )
        }

    private fun StringBuilder.appendText(text: String, x: Float, y: Float, font: String, size: Int) {
        append("BT /")
        append(font)
        append(' ')
        append(size)
        append(" Tf ")
        append(formatNumber(x))
        append(' ')
        append(formatNumber(y))
        append(" Td (")
        append(escapePdfText(text))
        append(") Tj ET\n")
    }

    private fun pdfBytes(pageStreams: List<StringBuilder>): ByteArray {
        val objectBodies = mutableListOf<String>()
        fun addObject(body: String): Int {
            objectBodies.add(body)
            return objectBodies.size
        }

        val catalogId = addObject("<< /Type /Catalog /Pages 2 0 R >>")
        val pagesId = addObject("")
        val titleFontId = addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>")
        val bodyFontId = addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>")
        val boldFontId = addObject("<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold >>")
        val pageIds = mutableListOf<Int>()

        pageStreams.forEach { stream ->
            val streamText = stream.toString()
            val streamId = addObject("<< /Length ${streamText.toByteArray(StandardCharsets.ISO_8859_1).size} >>\nstream\n$streamText\nendstream")
            val pageId = addObject(
                "<< /Type /Page /Parent $pagesId 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] " +
                    "/Resources << /Font << /FTitle $titleFontId 0 R /FBody $bodyFontId 0 R /FB $boldFontId 0 R >> >> " +
                    "/Contents $streamId 0 R >>",
            )
            pageIds.add(pageId)
        }

        objectBodies[pagesId - 1] = "<< /Type /Pages /Kids ${pageIds.joinToString(" ", prefix = "[", postfix = "]") { "$it 0 R" }} /Count ${pageIds.size} >>"

        val output = ByteArrayOutputStream()
        fun writeAscii(text: String) {
            output.write(text.toByteArray(StandardCharsets.ISO_8859_1))
        }

        writeAscii("%PDF-1.4\n")
        val offsets = mutableListOf(0)
        objectBodies.forEachIndexed { index, body ->
            offsets.add(output.size())
            writeAscii("${index + 1} 0 obj\n")
            writeAscii(body)
            writeAscii("\nendobj\n")
        }
        val xrefOffset = output.size()
        writeAscii("xref\n0 ${objectBodies.size + 1}\n")
        writeAscii("0000000000 65535 f \n")
        offsets.drop(1).forEach { offset ->
            writeAscii(offset.toString().padStart(10, '0'))
            writeAscii(" 00000 n \n")
        }
        writeAscii("trailer\n<< /Size ${objectBodies.size + 1} /Root $catalogId 0 R >>\n")
        writeAscii("startxref\n$xrefOffset\n%%EOF\n")
        return output.toByteArray()
    }

    private fun escapePdfText(text: String): String {
        val escaped = StringBuilder(text.length + 8)
        text.forEach { char ->
            when (char) {
                '\\' -> escaped.append("\\\\")
                '(' -> escaped.append("\\(")
                ')' -> escaped.append("\\)")
                else -> escaped.append(if (char.code in 32..126) char else '?')
            }
        }
        return escaped.toString()
    }

    private fun formatNumber(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString() else "%.1f".format(java.util.Locale.US, value)

    private const val TAG = "FastTextPdfWriter"
}
