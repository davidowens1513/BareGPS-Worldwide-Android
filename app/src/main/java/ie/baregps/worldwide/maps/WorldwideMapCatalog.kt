package ie.baregps.worldwide.maps

import android.content.res.AssetManager
import org.json.JSONArray
import org.json.JSONObject

object WorldwideMapCatalog {
    const val ASSET_NAME = "WorldwideMapCatalog.json"
    internal const val MAXIMUM_BYTES = 20_000_000
    internal const val MAXIMUM_REGIONS = 1_024

    fun load(assets: AssetManager): List<WorldwideMapRegion> =
        assets.open(ASSET_NAME).bufferedReader().use { decode(it.readText()) }

    fun decode(text: String): List<WorldwideMapRegion> {
        require(text.toByteArray().size <= MAXIMUM_BYTES) { "Map catalogue is too large" }
        return decodeArray(JSONArray(text))
    }

    fun decodeRemote(worldwideText: String, appBundleText: String): List<WorldwideMapRegion> {
        require(worldwideText.toByteArray().size <= MAXIMUM_BYTES) { "Worldwide catalogue is too large" }
        require(appBundleText.toByteArray().size <= MAXIMUM_BYTES) { "App bundle catalogue is too large" }
        val worldwide = JSONObject(worldwideText)
        val appBundles = JSONObject(appBundleText)
        require(worldwide.optInt("schemaVersion") == 1) { "Unsupported worldwide catalogue" }
        require(appBundles.optString("format") == "openbaremap-app-bundle-catalog-v1") { "Unsupported app bundle catalogue" }
        val regions = worldwide.getJSONArray("regions")
        val platformRegions = appBundles.getJSONObject("regions")
        val merged = JSONArray()
        for (index in 0 until regions.length()) {
            val metadata = JSONObject(regions.getJSONObject(index).toString())
            val id = metadata.getString("id")
            val android = platformRegions.getJSONObject(id).getJSONObject("android")
            metadata
                .put("version", appBundles.getJSONObject("mapVersions").getString(id))
                .put("url", android.getString("url"))
                .put("sha256", android.getString("sha256"))
                .put("bytes", android.getLong("bytes"))
            merged.put(metadata)
        }
        return decodeArray(merged)
    }

    fun encode(regions: List<WorldwideMapRegion>): String =
        JSONArray().apply { regions.forEach { put(it.toJson()) } }.toString()

    fun mergeBundledAndSaved(
        bundled: List<WorldwideMapRegion>,
        saved: List<WorldwideMapRegion>,
    ): List<WorldwideMapRegion> {
        val merged = bundled.associateBy(WorldwideMapRegion::id).toMutableMap()
        saved.forEach { savedRegion ->
            val bundledRegion = merged[savedRegion.id]
            val candidate = if (
                bundledRegion?.country != null &&
                (savedRegion.country == null || savedRegion.countryCodes.isEmpty() || savedRegion.classification == null)
            ) {
                savedRegion.copy(
                    title = bundledRegion.title,
                    group = bundledRegion.group,
                    country = bundledRegion.country,
                    countryCodes = bundledRegion.countryCodes,
                    classification = bundledRegion.classification,
                )
            } else {
                savedRegion
            }
            if (bundledRegion == null || compareVersions(candidate.version, bundledRegion.version) >= 0) {
                merged[candidate.id] = candidate
            }
        }
        return merged.values.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayTitle })
    }

    private fun decodeArray(array: JSONArray): List<WorldwideMapRegion> {
        require(array.length() in 1..MAXIMUM_REGIONS) { "Invalid map catalogue size" }
        val ids = HashSet<String>()
        return List(array.length()) { index ->
            WorldwideMapRegion.fromJson(array.getJSONObject(index)).also {
                require(ids.add(it.id)) { "Duplicate map ID: ${it.id}" }
            }
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayTitle })
    }

    private fun compareVersions(left: String, right: String): Int {
        val leftParts = left.split('.').map { it.toIntOrNull() ?: 0 }
        val rightParts = right.split('.').map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(leftParts.size, rightParts.size)) {
            val comparison = (leftParts.getOrElse(index) { 0 }).compareTo(rightParts.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }
        return 0
    }
}
