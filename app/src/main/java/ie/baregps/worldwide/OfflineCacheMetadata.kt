package ie.baregps.worldwide

import java.util.Locale

object OfflineCacheMetadata {
    fun encodeContext(context: OfflinePackContext): ByteArray =
        buildString {
            append('{')
            appendJsonPair("id", context.id)
            append(',')
            appendJsonPair("name", context.name)
            append(',')
            appendJsonPair("detailLevel", context.detailLevel.raw)
            append('}')
        }
            .toByteArray(Charsets.UTF_8)

    fun decodeContext(metadata: ByteArray): OfflinePackContext? =
        runCatching {
            val json = parseFlatJsonObject(String(metadata, Charsets.UTF_8))
            val name = json["name"]?.takeIf { it.isNotBlank() } ?: return null
            OfflinePackContext(
                id = json["id"]?.takeIf { it.isNotBlank() } ?: name,
                name = name,
                detailLevel = CacheDetailLevel.fromRaw(json["detailLevel"])
            )
        }.getOrNull()

    fun resolvedAreaName(proposedName: String, existingAreas: List<CachedOfflineArea>, excludeId: String? = null): String {
        val baseName = proposedName.trim().ifEmpty { "Offline Area" }
        val existingNames = existingAreas
            .filter { it.id != excludeId }
            .map { it.name.lowercase(Locale.getDefault()) }
            .toSet()
        if (baseName.lowercase(Locale.getDefault()) !in existingNames) return baseName
        var suffix = 2
        while ("$baseName $suffix".lowercase(Locale.getDefault()) in existingNames) suffix += 1
        return "$baseName $suffix"
    }

    private fun StringBuilder.appendJsonPair(key: String, value: String) {
        append('"')
        append(escapeJson(key))
        append("\":\"")
        append(escapeJson(value))
        append('"')
    }

    private fun escapeJson(value: String): String =
        buildString {
            value.forEach { char ->
                when (char) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(char)
                }
            }
        }

    private fun parseFlatJsonObject(raw: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        var index = raw.indexOf('{').takeIf { it >= 0 }?.plus(1) ?: return emptyMap()
        fun skipWhitespace() {
            while (index < raw.length && raw[index].isWhitespace()) index += 1
        }
        fun readQuoted(): String? {
            skipWhitespace()
            if (index >= raw.length || raw[index] != '"') return null
            index += 1
            val value = StringBuilder()
            while (index < raw.length) {
                val char = raw[index++]
                when {
                    char == '"' -> return value.toString()
                    char == '\\' && index < raw.length -> {
                        val escaped = raw[index++]
                        value.append(
                            when (escaped) {
                                'n' -> '\n'
                                'r' -> '\r'
                                't' -> '\t'
                                else -> escaped
                            }
                        )
                    }
                    else -> value.append(char)
                }
            }
            return null
        }
        while (index < raw.length) {
            skipWhitespace()
            if (index >= raw.length || raw[index] == '}') break
            val key = readQuoted() ?: break
            skipWhitespace()
            if (index >= raw.length || raw[index] != ':') break
            index += 1
            val value = readQuoted() ?: break
            result[key] = value
            skipWhitespace()
            if (index < raw.length && raw[index] == ',') index += 1
        }
        return result
    }
}
