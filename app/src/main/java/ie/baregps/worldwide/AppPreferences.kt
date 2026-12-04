package ie.baregps.worldwide

import android.content.SharedPreferences
import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.GridCoordinateSystem
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds

class AppPreferences(private val preferences: SharedPreferences) {
    fun loadCoordinateSystem(): GridCoordinateSystem? =
        if (preferences.contains(KEY_COORDINATE_SYSTEM)) GridCoordinateSystem.fromRaw(safeOptionalString(KEY_COORDINATE_SYSTEM)) else null

    fun saveCoordinateSystem(system: GridCoordinateSystem?) {
        preferences.edit().apply {
            if (system == null) remove(KEY_COORDINATE_SYSTEM) else putString(KEY_COORDINATE_SYSTEM, system.raw)
        }.apply()
    }

    fun loadGridOpacity(): GridOpacity =
        GridOpacity.fromRaw(safeOptionalString(KEY_GRID_OPACITY))

    fun saveGridOpacity(opacity: GridOpacity) {
        preferences.edit().putString(KEY_GRID_OPACITY, opacity.raw).apply()
    }

    fun loadSavedWaypoints(): List<SavedWaypoint> {
        val raw = safeString(KEY_SAVED_WAYPOINTS, "[]")
        val decoded = runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val latitude = item.getDouble("latitude")
                    val longitude = item.getDouble("longitude")
                    require(latitude.isFinite() && latitude in -90.0..90.0)
                    require(longitude.isFinite() && longitude in -180.0..180.0)
                    add(SavedWaypoint(
                        id = item.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                        name = item.optString("name").ifBlank { "Waypoint" },
                        latitude = latitude,
                        longitude = longitude,
                        createdAt = item.optLong("createdAt", 0L),
                    ))
                }
            }
        }
        return decoded.getOrElse {
            repairJsonData(KEY_SAVED_WAYPOINTS, raw, "[]", "Saved waypoint data was damaged and could not be loaded. A backup was retained in app storage.")
            emptyList()
        }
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
        val raw = safeString(KEY_WAYPOINT_COLLECTIONS, "[]")
        val decoded = runCatching {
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
                                val latitude = point.getDouble("latitude")
                                val longitude = point.getDouble("longitude")
                                require(latitude.isFinite() && latitude in -90.0..90.0)
                                require(longitude.isFinite() && longitude in -180.0..180.0)
                                add(SavedWaypoint(
                                    id = point.getString("id"), name = point.getString("name"),
                                    latitude = latitude, longitude = longitude,
                                    createdAt = point.optLong("createdAt", 0L),
                                ))
                            }
                        },
                    ))
                }
            }
        }
        return decoded.getOrElse {
            repairJsonData(KEY_WAYPOINT_COLLECTIONS, raw, "[]", "Imported waypoint collection data was damaged and could not be loaded. A backup was retained in app storage.")
            emptyList()
        }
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

    fun loadSelectedWaypointCollectionId(): String? = safeOptionalString(KEY_SELECTED_WAYPOINT_COLLECTION)
    fun saveSelectedWaypointCollectionId(id: String?) { preferences.edit().putString(KEY_SELECTED_WAYPOINT_COLLECTION, id).apply() }
    fun loadShowsAllWaypointCollections(): Boolean = safeBoolean(KEY_SHOW_ALL_WAYPOINT_COLLECTIONS, true)
    fun saveShowsAllWaypointCollections(value: Boolean) { preferences.edit().putBoolean(KEY_SHOW_ALL_WAYPOINT_COLLECTIONS, value).apply() }

    fun loadShowsSnailTrail(): Boolean = safeBoolean(KEY_SHOWS_SNAIL_TRAIL, false)

    fun saveShowsSnailTrail(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOWS_SNAIL_TRAIL, value).apply()
    }

    fun loadShowsIrishGrid(): Boolean = safeBoolean(KEY_SHOWS_IRISH_GRID, true)

    fun saveShowsIrishGrid(value: Boolean) {
        preferences.edit().putBoolean(KEY_SHOWS_IRISH_GRID, value).apply()
    }

    fun loadVisibleOpenBareMapDetails(): Set<OpenBareMapDetail> {
        val defaults = OpenBareMapDetail.defaultVisible.map(OpenBareMapDetail::rawValue).toSet()
        return safeStringSet(KEY_VISIBLE_OPENBAREMAP_DETAILS, defaults)
            .mapNotNull(OpenBareMapDetail::fromRaw)
            .toSet()
    }

    fun saveVisibleOpenBareMapDetails(details: Set<OpenBareMapDetail>) {
        preferences.edit().putStringSet(KEY_VISIBLE_OPENBAREMAP_DETAILS, details.map(OpenBareMapDetail::rawValue).toSet()).apply()
    }

    fun loadMarkerColor(optionID: String, defaultColor: Int): Int {
        val raw = safeOptionalString("$KEY_MARKER_COLOR_PREFIX$optionID")
        return raw?.toLongOrNull(16)?.toInt() ?: defaultColor
    }

    fun saveMarkerColor(optionID: String, color: Int) {
        preferences.edit().putString("$KEY_MARKER_COLOR_PREFIX$optionID", color.toUInt().toString(16)).apply()
    }

    fun loadSelectedLayerName(): String {
        val valid = setOf("OpenTopo", "OpenBareMap", "OpenStreetMap", "Satellite")
        return safeString(KEY_SELECTED_LAYER_NAME, "OpenBareMap")
            .takeIf { it in valid }
            ?: "OpenBareMap"
    }

    fun saveSelectedLayerName(value: String) {
        preferences.edit().putString(KEY_SELECTED_LAYER_NAME, value).apply()
    }

    fun loadMapOrientationMode(): MapOrientationMode =
        MapOrientationMode.fromRaw(safeString(KEY_MAP_ORIENTATION_MODE, MapOrientationMode.NorthUp.raw))

    fun saveMapOrientationMode(value: MapOrientationMode) {
        preferences.edit().putString(KEY_MAP_ORIENTATION_MODE, value.raw).apply()
    }

    fun loadCompassDamping(): Float {
        if (!preferences.contains(KEY_COMPASS_DAMPING)) return CompassDamping.DEFAULT
        val stored = CompassDamping.normalized(safeFloat(KEY_COMPASS_DAMPING, CompassDamping.DEFAULT))
        if (!preferences.contains(KEY_COMPASS_DAMPING)) return CompassDamping.DEFAULT
        if (safeInt(KEY_COMPASS_DAMPING_SCALE_VERSION, 1) >= CompassDamping.SCALE_VERSION) return stored

        return CompassDamping.migratedLegacyValue(stored).also { migrated ->
            preferences.edit()
                .putFloat(KEY_COMPASS_DAMPING, migrated)
                .putInt(KEY_COMPASS_DAMPING_SCALE_VERSION, CompassDamping.SCALE_VERSION)
                .apply()
        }
    }

    fun saveCompassDamping(value: Float) {
        preferences.edit()
            .putFloat(KEY_COMPASS_DAMPING, CompassDamping.normalized(value))
            .putInt(KEY_COMPASS_DAMPING_SCALE_VERSION, CompassDamping.SCALE_VERSION)
            .apply()
    }

    fun loadLastDetectedLocation(): GeoPoint? {
        val latitudeRaw = safeOptionalString(KEY_LAST_DETECTED_LATITUDE)
        val longitudeRaw = safeOptionalString(KEY_LAST_DETECTED_LONGITUDE)
        if (latitudeRaw == null && longitudeRaw == null) return null
        val point = GeoPoint(
            latitude = latitudeRaw?.toDoubleOrNull() ?: Double.NaN,
            longitude = longitudeRaw?.toDoubleOrNull() ?: Double.NaN,
        )
        if (MapStartupPolicy.isValid(point)) return point
        preferences.edit().remove(KEY_LAST_DETECTED_LATITUDE).remove(KEY_LAST_DETECTED_LONGITUDE).apply()
        addRecoveryNotice("A damaged remembered map location was reset safely.")
        return null
    }

    fun saveLastDetectedLocation(point: GeoPoint) {
        if (!MapStartupPolicy.isValid(point)) return
        preferences.edit()
            .putString(KEY_LAST_DETECTED_LATITUDE, point.latitude.toString())
            .putString(KEY_LAST_DETECTED_LONGITUDE, point.longitude.toString())
            .apply()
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
        CacheDetailLevel.fromRaw(safeString(KEY_SELECTED_CACHE_DETAIL_LEVEL, CacheDetailLevel.Standard.raw))

    fun saveSelectedCacheDetailLevel(value: CacheDetailLevel) {
        preferences.edit().putString(KEY_SELECTED_CACHE_DETAIL_LEVEL, value.raw).apply()
    }

    fun loadSelectedTrackRecordingQuality(): TrackRecordingQuality =
        TrackRecordingQuality.fromRaw(safeString(KEY_SELECTED_TRACK_RECORDING_QUALITY, TrackRecordingQuality.Standard.raw))

    fun saveSelectedTrackRecordingQuality(value: TrackRecordingQuality) {
        preferences.edit().putString(KEY_SELECTED_TRACK_RECORDING_QUALITY, value.raw).apply()
    }

    fun loadCacheNameOverrides(): Map<String, String> =
        decodeStringMap(KEY_CACHED_OFFLINE_AREA_NAMES, safeString(KEY_CACHED_OFFLINE_AREA_NAMES, "{}"))

    fun saveCacheNameOverrides(overrides: Map<String, String>) {
        preferences.edit().putString(KEY_CACHED_OFFLINE_AREA_NAMES, encodeStringMap(overrides)).apply()
    }

    fun loadCacheFailures(): Map<String, String> =
        decodeStringMap(KEY_CACHED_OFFLINE_AREA_FAILURES, safeString(KEY_CACHED_OFFLINE_AREA_FAILURES, "{}"))

    fun saveCacheFailures(failures: Map<String, String>) {
        preferences.edit().putString(KEY_CACHED_OFFLINE_AREA_FAILURES, encodeStringMap(failures)).apply()
    }

    fun loadCompletedCacheIds(): Set<String> =
        safeStringSet(KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS, emptySet())

    fun saveCompletedCacheIds(ids: Set<String>) {
        preferences.edit().putStringSet(KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS, ids).apply()
    }

    fun loadCacheByteCounts(): Map<String, Long> {
        val raw = safeString(KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS, "{}")
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.optLong(key, 0L) }
        }.getOrElse {
            repairJsonData(KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS, raw, "{}", CACHE_RECOVERY_NOTICE)
            emptyMap()
        }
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
        val raw = safeString(KEY_MANUAL_CACHED_OFFLINE_AREAS, "[]")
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
        }.getOrElse {
            repairJsonData(KEY_MANUAL_CACHED_OFFLINE_AREAS, raw, "[]", CACHE_RECOVERY_NOTICE)
            emptyList()
        }
    }

    fun consumeRecoveryNotices(): List<String> {
        val notices = runCatching { preferences.getStringSet(KEY_RECOVERY_NOTICES, emptySet()).orEmpty().toList() }
            .getOrDefault(emptyList())
        preferences.edit().remove(KEY_RECOVERY_NOTICES).apply()
        return notices
    }

    private fun safeString(key: String, default: String): String =
        runCatching { preferences.getString(key, default).orEmpty() }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            default
        }

    private fun safeOptionalString(key: String): String? =
        runCatching { preferences.getString(key, null) }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            null
        }

    private fun safeBoolean(key: String, default: Boolean): Boolean =
        runCatching { preferences.getBoolean(key, default) }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            default
        }

    private fun safeFloat(key: String, default: Float): Float =
        runCatching { preferences.getFloat(key, default) }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            default
        }

    private fun safeInt(key: String, default: Int): Int =
        runCatching { preferences.getInt(key, default) }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            default
        }

    private fun safeStringSet(key: String, default: Set<String>): Set<String> =
        runCatching { preferences.getStringSet(key, default).orEmpty().toSet() }.getOrElse {
            preferences.edit().remove(key).apply()
            addRecoveryNotice("A damaged setting was reset safely.")
            default
        }

    private fun repairJsonData(key: String, raw: String, repairedRaw: String, notice: String) {
        preferences.edit()
            .putString("$key.corruptBackup", raw)
            .putString(key, repairedRaw)
            .apply()
        addRecoveryNotice(notice)
    }

    private fun addRecoveryNotice(message: String) {
        val notices = runCatching { preferences.getStringSet(KEY_RECOVERY_NOTICES, emptySet()).orEmpty().toMutableSet() }
            .getOrDefault(mutableSetOf())
        notices += message
        preferences.edit().putStringSet(KEY_RECOVERY_NOTICES, notices).apply()
    }

    private fun decodeStringMap(key: String, raw: String): Map<String, String> {
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key -> json.optString(key) }
        }.getOrElse {
            repairJsonData(key, raw, "{}", CACHE_RECOVERY_NOTICE)
            emptyMap()
        }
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
        private const val KEY_COMPASS_DAMPING = "compassDamping"
        private const val KEY_COMPASS_DAMPING_SCALE_VERSION = "compassDampingScaleVersion"
        private const val KEY_LAST_DETECTED_LATITUDE = "lastDetectedLatitude"
        private const val KEY_LAST_DETECTED_LONGITUDE = "lastDetectedLongitude"
        private const val KEY_MAP_GESTURE_LOCK_ENABLED = "mapGestureLockEnabled"
        private const val KEY_MAP_INTERACTION_LOCKED = "mapInteractionLocked"
        private const val KEY_SELECTED_CACHE_DETAIL_LEVEL = "selectedCacheDetailLevel"
        private const val KEY_SELECTED_TRACK_RECORDING_QUALITY = "selectedTrackRecordingQuality"
        private const val KEY_CACHED_OFFLINE_AREA_NAMES = "cachedOfflineAreaNames"
        private const val KEY_CACHED_OFFLINE_AREA_FAILURES = "cachedOfflineAreaFailures"
        private const val KEY_CACHED_OFFLINE_AREA_COMPLETED_IDS = "cachedOfflineAreaCompletedIDs"
        private const val KEY_CACHED_OFFLINE_AREA_BYTE_COUNTS = "cachedOfflineAreaByteCounts"
        private const val KEY_MANUAL_CACHED_OFFLINE_AREAS = "manualCachedOfflineAreas"
        private const val KEY_RECOVERY_NOTICES = "dataRecoveryNotices"
        private const val CACHE_RECOVERY_NOTICE = "Damaged offline-cache data was reset. Installed map packages and healthy cached areas were left untouched."
    }
}
