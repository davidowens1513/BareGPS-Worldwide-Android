package ie.baregps.worldwide

import android.content.Context

class IrelandPlaceLoader(private val context: Context) {
    fun load(): List<IrelandPlace> =
        runCatching {
            context.assets.open("CentresOfPopulationPlacenames.csv").bufferedReader().use { reader ->
                IrelandPlaceCsv.parse(reader.readLines())
            }
        }.getOrElse { emptyList() }
}

object IrelandPlaceCsv {
    fun parse(lines: List<String>): List<IrelandPlace> =
        lines.drop(1).mapNotNull { line ->
            val parts = parseLine(line)
            val lat = parts.getOrNull(4)?.toDoubleOrNull()
            val lon = parts.getOrNull(5)?.toDoubleOrNull()
            if (parts.size >= 6 && lat != null && lon != null) {
                IrelandPlace(
                    county = parts[0].trim(),
                    name = parts[1].trim(),
                    irishName = parts[2].trim(),
                    latitude = lat,
                    longitude = lon,
                )
            } else {
                null
            }
        }

    fun parseLine(line: String): List<String> {
        val values = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    values += current.toString()
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        values += current.toString()
        return values
    }
}
