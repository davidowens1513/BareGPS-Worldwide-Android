package ie.baregps.worldwide

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DefaultSaveName {
    fun today(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun fromRecordingTimestamp(timestamp: String): String =
        if (timestamp.length >= 8) {
            "${timestamp.substring(0, 4)}-${timestamp.substring(4, 6)}-${timestamp.substring(6, 8)}"
        } else {
            today()
        }

    fun unique(baseName: String, existingNames: Collection<String>): String {
        val existing = existingNames.map { it.trim() }.toSet()
        if (baseName !in existing) return baseName
        var suffix = 2
        while ("$baseName $suffix" in existing || "$baseName-$suffix" in existing) {
            suffix += 1
        }
        return "$baseName $suffix"
    }
}
