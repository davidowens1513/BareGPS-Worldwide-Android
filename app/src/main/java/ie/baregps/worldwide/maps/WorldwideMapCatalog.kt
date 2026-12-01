package ie.baregps.worldwide.maps

import android.content.res.AssetManager
import org.json.JSONArray
import org.json.JSONObject

object WorldwideMapCatalog {
    const val ASSET_NAME = "WorldwideMapCatalog.json"
    private const val MAXIMUM_BYTES = 5_000_000
    private const val MAXIMUM_REGIONS = 256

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

    private fun decodeArray(array: JSONArray): List<WorldwideMapRegion> {
        require(array.length() in 1..MAXIMUM_REGIONS) { "Invalid map catalogue size" }
        val ids = HashSet<String>()
        return List(array.length()) { index ->
            WorldwideMapRegion.fromJson(array.getJSONObject(index)).also {
                require(ids.add(it.id)) { "Duplicate map ID: ${it.id}" }
            }
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    }
}
