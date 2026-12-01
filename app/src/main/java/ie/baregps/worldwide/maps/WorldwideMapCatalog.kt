package ie.baregps.worldwide.maps

import android.content.res.AssetManager
import org.json.JSONArray

object WorldwideMapCatalog {
    const val ASSET_NAME = "WorldwideMapCatalog.json"
    private const val MAXIMUM_BYTES = 5_000_000
    private const val MAXIMUM_REGIONS = 256

    fun load(assets: AssetManager): List<WorldwideMapRegion> =
        assets.open(ASSET_NAME).bufferedReader().use { decode(it.readText()) }

    fun decode(text: String): List<WorldwideMapRegion> {
        require(text.toByteArray().size <= MAXIMUM_BYTES) { "Map catalogue is too large" }
        val array = JSONArray(text)
        require(array.length() in 1..MAXIMUM_REGIONS) { "Invalid map catalogue size" }
        val ids = HashSet<String>()
        return List(array.length()) { index ->
            WorldwideMapRegion.fromJson(array.getJSONObject(index)).also {
                require(ids.add(it.id)) { "Duplicate map ID: ${it.id}" }
            }
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    }
}
