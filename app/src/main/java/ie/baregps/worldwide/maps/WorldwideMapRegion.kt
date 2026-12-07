package ie.baregps.worldwide.maps

import org.json.JSONArray
import org.json.JSONObject
import java.net.URI

data class WorldwideMapGroup(
    val id: String,
    val title: String,
    val order: Int,
)

data class WorldwideMapOpeningView(
    val latitude: Double,
    val longitude: Double,
    val zoom: Double,
)

data class WorldwideMapRegion(
    val id: String,
    val title: String,
    val version: String,
    val url: String,
    val sha256: String,
    val bytes: Long,
    val bounds: List<Double>,
    val coveragePolygons: List<List<List<List<Double>>>>?,
    val group: WorldwideMapGroup?,
    val country: String? = null,
    val countryCodes: List<String> = emptyList(),
    val classification: String? = null,
) {
    val centerLatitude: Double get() = (bounds[1] + bounds[3]) / 2.0
    val centerLongitude: Double get() = (bounds[0] + bounds[2]) / 2.0
    val displayTitle: String get() = title.substringBefore('\n').trim()
    val catalogueContext: String?
        get() {
            if (country != null && classification != null && countryCodes.isNotEmpty()) {
                val flags = countryCodes.joinToString(" ", transform = ::flag)
                return "$flags $country · $classification"
            }
            return title.lineSequence().drop(1).joinToString(" ").trim().ifBlank { null }
        }
    val catalogueSearchText: String
        get() = listOfNotNull(displayTitle, country, classification).joinToString(" ")

    fun openingView(): WorldwideMapOpeningView {
        if (id == "azores" && contains(PONTA_DELGADA_LATITUDE, PONTA_DELGADA_LONGITUDE)) {
            return WorldwideMapOpeningView(PONTA_DELGADA_LATITUDE, PONTA_DELGADA_LONGITUDE, 12.0)
        }
        val (latitude, longitude) = openingCenter()
        return WorldwideMapOpeningView(latitude, longitude, 7.0)
    }

    fun contains(latitude: Double, longitude: Double): Boolean {
        if (longitude !in bounds[0]..bounds[2] || latitude !in bounds[1]..bounds[3]) return false
        val polygons = coveragePolygons ?: return true
        return polygons.any { polygon ->
            val exterior = polygon.firstOrNull() ?: return@any false
            contains(latitude, longitude, exterior) &&
                polygon.drop(1).none { hole -> contains(latitude, longitude, hole) }
        }
    }

    private fun openingCenter(): Pair<Double, Double> {
        if (contains(centerLatitude, centerLongitude)) return centerLatitude to centerLongitude

        var best = centerLatitude to centerLongitude
        var widest = 0.0
        coveragePolygons.orEmpty().forEach { polygon ->
            val exterior = polygon.firstOrNull() ?: return@forEach
            val latitude = exterior.map { it[1] }.let { (it.minOrNull()!! + it.maxOrNull()!!) / 2.0 }
            val crossings = polygon.flatMap { crossings(it, latitude) }.sorted()
            crossings.zipWithNext().forEach { (west, east) ->
                val longitude = (west + east) / 2.0
                if (east - west > widest && contains(latitude, longitude)) {
                    best = latitude to longitude
                    widest = east - west
                }
            }
        }
        return best
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("version", version)
        .put("url", url)
        .put("sha256", sha256)
        .put("bytes", bytes)
        .put("bounds", JSONArray(bounds))
        .also { json -> coveragePolygons?.let { json.put("coveragePolygons", JSONArray(it)) } }
        .also { json -> group?.let { json.put("group", JSONObject().put("id", it.id).put("title", it.title).put("order", it.order)) } }
        .also { json -> country?.let { json.put("country", it) } }
        .also { json -> if (countryCodes.isNotEmpty()) json.put("countryCodes", JSONArray(countryCodes)) }
        .also { json -> classification?.let { json.put("classification", it) } }

    companion object {
        private const val PONTA_DELGADA_LATITUDE = 37.7423
        private const val PONTA_DELGADA_LONGITUDE = -25.67093
        private val idPattern = Regex("^[a-z0-9]+(?:-[a-z0-9]+)*$")
        private val shaPattern = Regex("^[0-9a-f]{64}$")
        private val countryCodePattern = Regex("^[A-Z]{2}$")
        private val classifications = setOf(
            "Long-distance trail",
            "National park",
            "Mountain area",
            "Islands",
            "Walking area",
            "Geographical region",
        )

        fun fromJson(json: JSONObject): WorldwideMapRegion {
            val id = json.getString("id")
            val title = json.getString("title")
            val version = json.getString("version")
            val url = json.getString("url")
            val sha256 = json.getString("sha256")
            val bytes = json.getLong("bytes")
            val bounds = json.getJSONArray("bounds").doubleList()
            val coverage = json.optJSONArray("coveragePolygons")?.polygonList()
            val group = json.optJSONObject("group")?.let {
                WorldwideMapGroup(it.getString("id"), it.getString("title"), it.getInt("order"))
            }
            val hasPresentation = json.has("country") || json.has("countryCodes") || json.has("classification")
            val country = json.optString("country").takeIf(String::isNotBlank)
            val countryCodes = json.optJSONArray("countryCodes")?.stringList().orEmpty()
            val classification = json.optString("classification").takeIf(String::isNotBlank)

            val uri = URI(url)
            require(id.length <= 80 && idPattern.matches(id)) { "Invalid map ID" }
            require(title.isNotBlank() && title.length <= 160) { "Invalid map title" }
            require(version.isNotBlank() && version.length <= 40) { "Invalid map version" }
            require(uri.scheme == "https" && uri.host == "downloads.appsbyonzy.dev") { "Invalid map URL" }
            require("/android/" in uri.path && uri.path.endsWith("-Android-Bundle.zip")) { "Not an Android map bundle" }
            require(shaPattern.matches(sha256)) { "Invalid map checksum" }
            require(bytes in 1..20_000_000_000L) { "Invalid map size" }
            require(bounds.size == 4 && bounds.all(Double::isFinite)) { "Invalid map bounds" }
            require(bounds[0] in -180.0..180.0 && bounds[2] in -180.0..180.0 && bounds[0] < bounds[2]) { "Invalid longitude bounds" }
            require(bounds[1] in -90.0..90.0 && bounds[3] in -90.0..90.0 && bounds[1] < bounds[3]) { "Invalid latitude bounds" }
            coverage?.forEach { polygon ->
                require(polygon.isNotEmpty()) { "Empty coverage polygon" }
                polygon.forEach { ring ->
                    require(ring.size >= 4 && ring.all { point -> point.size == 2 && point.all(Double::isFinite) }) { "Invalid coverage ring" }
                }
            }
            if (hasPresentation) {
                require(country != null && country.length <= 120) { "Invalid map country" }
                require(countryCodes.size in 1..8 && countryCodes.distinct().size == countryCodes.size) { "Invalid map country codes" }
                require(countryCodes.all(countryCodePattern::matches)) { "Invalid map country code" }
                require(classification in classifications) { "Invalid map classification" }
            }
            return WorldwideMapRegion(
                id,
                title,
                version,
                url,
                sha256,
                bytes,
                bounds,
                coverage,
                group,
                country,
                countryCodes,
                classification,
            )
        }

        private fun flag(code: String): String = code.map { character ->
            String(Character.toChars(0x1F1E6 + (character - 'A')))
        }.joinToString("")

        private fun contains(latitude: Double, longitude: Double, ring: List<List<Double>>): Boolean {
            var inside = false
            var previous = ring.lastIndex
            for (index in ring.indices) {
                val a = ring[index]
                val b = ring[previous]
                if ((a[1] > latitude) != (b[1] > latitude)) {
                    val crossing = (b[0] - a[0]) * (latitude - a[1]) / (b[1] - a[1]) + a[0]
                    if (longitude < crossing) inside = !inside
                }
                previous = index
            }
            return inside
        }

        private fun crossings(ring: List<List<Double>>, latitude: Double): List<Double> {
            if (ring.size < 3) return emptyList()
            val values = mutableListOf<Double>()
            var previous = ring.lastIndex
            for (index in ring.indices) {
                val a = ring[index]
                val b = ring[previous]
                if ((a[1] > latitude) != (b[1] > latitude)) {
                    values += (b[0] - a[0]) * (latitude - a[1]) / (b[1] - a[1]) + a[0]
                }
                previous = index
            }
            return values
        }

        private fun JSONArray.doubleList(): List<Double> = List(length()) { getDouble(it) }
        private fun JSONArray.stringList(): List<String> = List(length()) { getString(it) }
        private fun JSONArray.pointList(): List<List<Double>> = List(length()) { getJSONArray(it).doubleList() }
        private fun JSONArray.ringList(): List<List<List<Double>>> = List(length()) { getJSONArray(it).pointList() }
        private fun JSONArray.polygonList(): List<List<List<List<Double>>>> = List(length()) { getJSONArray(it).ringList() }
    }
}

/** Resolve coverage consistently, regardless of which region was last opened. */
object WorldwideMapSelection {
    fun regionAt(
        latitude: Double,
        longitude: Double,
        installed: List<WorldwideMapRegion>,
    ): WorldwideMapRegion? = installed.sortedBy(WorldwideMapRegion::id)
        .firstOrNull { it.contains(latitude, longitude) }
}
