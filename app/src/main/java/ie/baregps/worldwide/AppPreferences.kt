package ie.baregps.worldwide

import android.content.SharedPreferences
import ie.baregps.worldwide.core.GridCoordinateSystem
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds

class AppPreferences(private val preferences: SharedPreferences) {
    fun loadCoordinateSystem(): GridCoordinateSystem? =
        if (preferences.contains(KEY_COORDINATE_SYSTEM)) GridCoordinateSystem.fromRaw(preferences.getString(KEY_COORDINATE_SYSTEM, null)) else null

    fun saveCoordinateSystem(system: GridCoordinateSystem?) {
        preferences.edit().apply {
            if (system == null) remove(KEY_COORDINATE_SYSTEM) else putString(KEY_COORDINATE_SYSTEM, system.raw)
        }.apply()
    }

    fun loadGridOpacity(): GridOpacity =
        GridOpacity.fromRaw(preferences.getString(KEY_GRID_OPACITY, null))

    fun saveGridOpacity(opacity: GridOpacity) {
        preferences.edit().putString(KEY_GRID_OPACITY, opacity.raw).apply()
    }

    fun loadSavedWaypoints(): List<SavedWaypoint> {
        val raw = preferences.getString(KEY_SAVED_WAYPOINTS, "[]").orEmpty()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        SavedWaypoint(
                            id = item.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                            name = item.optString("name").ifBlank { "Waypoint" },
                            latitude = item.getDouble("latitude"),
                            longitude = item.getDouble("longitude"),
                            createdAt = item.optLong("createdAt", 0L),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSavedWaypoints(waypoints: List<SavedWaypoint>) {
        val array = JSONArray()
        waypoints.forEach { waypoint ->
            array.put(
                JSONObject()
                    .put("id", waypoint.id)
                    .put("name", waypoint.name)
                    .put("latitude", waypoint.latitude)
                    .put("longitude", waypoint.longitude)
                    .put("createdAt", waypoint.createdAt)
            )
        }
        preferences.edit().putString(KEY_SAVED_WAYPOINTS, array.toString()).apply()
    }

    fun loadWaypointCollections(): List<WaypointCollection> {
        val raw = preferences.getString(KEY_WAYPOINT_COLLECTIONS, "[]").orEmpty()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val points = item.optJSONArray("waypoints") ?: JSONArray()
                    add(WaypointCollection(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        waypoints = buildList {
                            for (pointIndex in 0 until points.length()) {
                                val point = points.getJSONObject(pointIndex)
                                add(SavedWaypoint(
                                    id = point.getString("id"), name = point.getString("name"),
                                    latitude = point.getDouble("latitude"), longitude = point.getDouble("longitude"),
                                    createdAt = point.optLong("createdAt", 0L),
                                ))
                            }
                        },
                    ))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveWaypointCollections(collections: List<WaypointCollection>) {
        val array = JSONArray()
        collections.forEach { collection ->
            array.put(JSONObject().put("id", collection.id).put("name", collection.name).put("waypoints", JSONArray().apply {
                collection.waypoints.forEach { point ->
                    put(JSONObject().put("id", point.id).put("name", point.name).put("latitude", point.latitude).put("longitude", point.longitude).put("createdAt", point.createdAt))
                }
            }))
        }
        preferences.edit().putString(KEY_WAYPOINT_COLLECTIONS, array.toString()).apply()
    }

    fun loadSelectedWaypointCollectionId(): String? = preferences.getString(KEY_SELECTED_WAYPOINT_COLLECTION, null)
    fun saveSelectedWaypointCollectionId(id: String?) { preferences.edit().putString(KEY_SELECTED_WAYPOINT_COLLECTION, id).apply() }
    fun loadShowsAllWaypointCollections(): Boolean = preferences.getBoolean(KEY_SHOW_ALL_WAYPOINT_COLLECTIONS, true)
    fun saveShowsAllWaypointCollections(value: Boolean) { preferences.edit().putBoolean(KEY_SHOW_ALL_WAYPOINT_COLLECTIONS, value).apply() }

    fun loadShowsSnailTrail(): Boolean = preferences.getBoolean(KEY_SHOWS_SNAIL_TRAIL, true)

    fun saveShowsSnailTrail(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOWS_SNAIL_TRAIL, value).apply()
    }

    fun loadShowsIrishGrid(): Boolean = preferences.getBoolean(KEY_SHOWS_IRISH_GRID, true)

    fun saveShowsIrishGrid(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOWS_IRISH_GRID, value).apply()
    }

    fun loadVisibleOpenBareMapDetails(): Set<OpenBareMapDetail> {
        val defaults = OpenBareMapDetail.defaultVisible.map(OpenBareMapDetail::rawValue).toSet()
        return preferences.getStringSet(KEY_VISIBLE_OPENBAREMAP_DETAILS, defaults).orEmpty()
            .mapNotNull(OpenBareMapDetail::fromRaw)
            .toSet()
    }

    fun saveVisibleOpenBareMapDetails(details: Set<OpenBareMapDetail>) {
        preferences.edit().putStringSet(KEY_VISIBLE_OPENBAREMAP_DETAILS, details.map(OpenBareMapDetail::rawValue).toSet()).apply()
    }

    fun loadMarkerColor(optionID: String, defaultColor: Int): Int {
        val raw = preferences.getString("$KEY_MARKER_COLOR_PREFIX$optionID", null)
        return raw?.toLongOrNull(16)?.toInt() ?: defaultColor
    }

    fun saveMarkerColor(optionID: String, color: Int) {
        preferences.edit().putString("$KEY_MARKER_COLOR_PREFIX$optionID", color.toUInt().toString(16)).apply()
    }

    fun loadSelectedLayerName(): String {
        val valid = setOf("OpenTopo", "OpenBareMap", "OpenStreetMap", "Satellite")
        return preferences.getString(KEY_SELECTED_LAYER_NAME, "OpenBareMap")
            ?.takeIf { it in valid }
            ?: "OpenBareMap"
    }

    fun saveSelectedLayerName(value: String) {
        preferences.edit().putString(KEY_SELECTED_LAYER_NAME, value).apply()
    }

    fun loadMapOrientationMode(): MapOrientationMode =
        MapOrientationMode.fromRaw(preferences.getString(KEY_MAP_ORIENTATION_MODE, MapOrientationMode.NorthUp.raw))

    fun saveMapOrientationMode(value: MapOrientationMode) {
        preferences.edit().putString(KEY_MAP_ORIENTATION_MODE, value.raw).apply()
    }

    fun loadMapInteractionLocked(): Boolean {
        preferences.edit()
            .remove(KEY_MAP_INTERACTION_LOCKED)
            .remove(KEY_MAP_GESTURE_LOCK_ENABLED)
            .apply()
        return false
    }

    fun saveMapInteractionLocked(value: Boolean) {
        preferences.edit().putBoolean(KEY_MAP_INTERACTION_LOCKED, value).apply()
    }

    fun loadSelectedCacheDetailLevel(): CacheDetailLevel =
        CacheDetailLevel.fromRaw(preferences.getString(KEY_SELECTED_CACHE_DETAIL_LEVEL, CacheDetailLevel.Standard.raw))

    fun saveSelectedCacheDetailLevel(value: CacheDetailLevel) {
        preferences.edit().putString(KEY_SELECTED_CACHE_DETAIL_LEVEL, value.raw).apply()
    }

    fun loadSelectedTrackRecordingQuality(): TrackRecordingQuality =
        TrackRecordingQuality.fromRaw(preferences.getString(KEY_SELECTED_TRACK_RECORDING_QUALITY, TrackRecordingQuality.Standard.raw))

    fun saveSelectedTrackRecordingQuality(value: TrackRecordingQuality) {
        preferences.edit().putString(KEY_SELECTED_TRACK_RECORDING_QUALITY, value.raw).apply()
    }

    fun loadCacheNameOverrides(): Map<String, String> =
        decodeStringMap(preferences.getString(KEY_CACHED_OFFLINE_AREA_NAMES, "{}").orEmpty())

    fun saveCacheNameOverrides(overrides: Map<String, String>) {
        preferences.edit().putString(KEY_CACHED_OFFLINE_AREA_NAMES, encodeStringMap(overrides)).apply()
    }

    fun loadCacheFailures(): Map<String, String> =
        decodeStringMap(preferences.getString(KEY_CACHED_OFFLINE_AREA_FAILURES, "{}").orEmpty())

    fun saveCacheFailures(failures: Map<String, String>) {
        preferences.edit().putString(KEY_CACHED_OFFLINE_AREA_FAILURES, encodeStringMap(failures)).apply()
    }

    fun loadCompletedCacheIds(): Set<String> =
        preferences.getStringSet(KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS, emptySet()).orEmpty().toSet()

    fun saveCompletedCacheIds(ids: Set<String>) {
        preferences.edit().putStringSet(KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS, ids).apply()
    }

    fun loadCacheByteCounts(): Map<String, Long> {
        val raw = preferences.getString(KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS, "{}").orEmpty()
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.optLong(key, 0L) }
        }.getOrDefault(emptyMap())
    }

    fun saveCacheByteCounts(byteCounts: Map<String, Long>) {
        val json = JSONObject()
        byteCounts.forEach { (key, value) -> json.put(key, value) }
        preferences.edit().putString(KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS, json.toString()).apply()
    }

    fun clearTransientCacheMetadata(id: String) {
        saveCacheFailures(loadCacheFailures().toMutableMap().apply { remove(id) })
        saveCompletedCacheIds(loadCompletedCacheIds().toMutableSet().apply { remove(id) })
        saveCacheByteCounts(loadCacheByteCounts().toMutableMap().apply { remove(id) })
    }

    fun removeCacheMetadata(id: String) {
        saveCacheNameOverrides(loadCacheNameOverrides().toMutableMap().apply { remove(id) })
        clearTransientCacheMetadata(id)
    }

    fun clearAllCacheMetadata() {
        saveCacheNameOverrides(emptyMap())
        saveCacheFailures(emptyMap())
        saveCompletedCacheIds(emptySet())
        saveCacheByteCounts(emptyMap())
        clearManualCachedAreas()
    }

    fun markCacheCompleted(id: String, byteCount: Long) {
        saveCacheFailures(loadCacheFailures().toMutableMap().apply { remove(id) })
        saveCompletedCacheIds(loadCompletedCacheIds().toMutableSet().apply { add(id) })
        saveCacheByteCounts(loadCacheByteCounts().toMutableMap().apply { put(id, byteCount.coerceAtLeast(0L)) })
    }

    fun markCacheFailed(id: String, message: String) {
        saveCacheFailures(loadCacheFailures().toMutableMap().apply { put(id, message) })
        saveCompletedCacheIds(loadCompletedCacheIds().toMutableSet().apply { remove(id) })
        saveCacheByteCounts(loadCacheByteCounts().toMutableMap().apply { remove(id) })
    }

    fun clearManualCachedAreas() {
        preferences.edit().remove(KEY_MANUAL_CACHED_OFFLINE_AREAS).apply()
    }

    fun saveManualCachedAreas(areas: List<CachedOfflineArea>) {
        val json = JSONArray()
        areas
            .filter { it.region == null }
            .forEach { area ->
                val bounds = area.bounds
                json.put(
                    JSONObject()
                        .put("id", area.id)
                        .put("name", area.name)
                        .put("detailLevel", area.detailLevel.raw)
                        .put("south", bounds.latitudeSouth)
                        .put("west", bounds.longitudeWest)
                        .put("north", bounds.latitudeNorth)
                        .put("east", bounds.longitudeEast)
                        .put("status", area.status.raw)
                        .put("byteCount", area.byteCount)
                        .put("statusMessage", area.statusMessage.orEmpty())
                )
            }
        preferences.edit().putString(KEY_MANUAL_CACHED_OFFLINE_AREAS, json.toString()).apply()
    }

    fun loadManualCachedAreas(): List<CachedOfflineArea> {
        val raw = preferences.getString(KEY_MANUAL_CACHED_OFFLINE_AREAS, "[]").orEmpty()
        return runCatching {
            val json = JSONArray(raw)
            (0 until json.length()).mapNotNull { index ->
                val item = json.optJSONObject(index) ?: return@mapNotNull null
                val status = CachedAreaStatus.entries.firstOrNull { it.raw == item.optString("status") } ?: CachedAreaStatus.Ready
                CachedOfflineArea(
                    id = item.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null,
                    name = item.optString("name").takeIf { it.isNotBlank() } ?: "Offline Area",
                    detailLevel = CacheDetailLevel.fromRaw(item.optString("detailLevel")),
                    bounds = LatLngBounds.from(
                        item.optDouble("north"),
                        item.optDouble("east"),
                        item.optDouble("south"),
                        item.optDouble("west"),
                    ),
                    status = status,
                    byteCount = item.optLong("byteCount"),
                    statusMessage = item.optString("statusMessage").takeIf { it.isNotBlank() },
                    region = null,
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeStringMap(raw: String): Map<String, String> {
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.optString(key) }
        }.getOrDefault(emptyMap())
    }

    private fun encodeStringMap(values: Map<String, String>): String {
        val json = JSONObject()
        values.forEach { (key, value) -> json.put(key, value) }
        return json.toString()
    }

    private companion object {
        private const val KEY_SAVED_WAYPOINTS = "savedWaypoints"
        private const val KEY_COORDINATE_SYSTEM = "worldwideCoordinateSystem"
        private const val KEY_GRID_OPACITY = "gridOpacity"
        private const val KEY_WAYPOINT_COLLECTIONS = "worldwideWaypointCollections"
        private const val KEY_SELECTED_WAYPOINT_COLLECTION = "worldwideSelectedWaypointCollection"
        private const val KEY_SHOW_ALL_WAYPOINT_COLLECTIONS = "worldwideShowAllCollections"
        private const val KEY_SHOWS_SNAIL_TRAIL = "showsSnailTrail"
        private const val KEY_SHOWS_IRISH_GRID = "showsIrishGrid"
        private const val KEY_VISIBLE_OPENBAREMAP_DETAILS = "visibleOpenBareMapDetails"
        private const val KEY_MARKER_COLOR_PREFIX = "markerColor."
        private const val KEY_SELECTED_LAYER_NAME = "selectedLayerName"
        private const val KEY_MAP_ORIENTATION_MODE = "mapOrientationMode"
        private const val KEY_MAP_GESTURE_LOCK_ENABLED = "mapGestureLockEnabled"
        private const val KEY_MAP_INTERACTION_LOCKED = "mapInteractionLocked"
        private const val KEY_SELECTED_CACHE_DETAIL_LEVEL = "selectedCacheDetailLevel"
        private const val KEY_SELECTED_TRACK_RECORDING_QUALITY = "selectedTrackRecordingQuality"
        private const val KEY_CACHED_OFFLINE_AREA_NAMES = "cachedOfflineAreaNames"
        private const val KEY_CACHED_OFFLINE_AREA_FAILURES = "cachedOfflineAreaFailures"
        private const val KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS = "cachedOfflineAreaCompletedIDs"
        private const val KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS = "cachedOfflineAreaByteCounts"
        private const val KEY_MANUAL_CACHED_OFFLINE_AREAS = "manualCachedOfflineAreas"
    }
}
