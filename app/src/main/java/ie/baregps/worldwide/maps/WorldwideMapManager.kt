package ie.baregps.worldwide.maps

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.File
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

sealed interface WorldwideMapTransferState {
    data object Idle : WorldwideMapTransferState
    data object Refreshing : WorldwideMapTransferState
    data class Downloading(val regionId: String, val progress: Double, val status: String) : WorldwideMapTransferState
    data class Installing(val regionId: String, val progress: Double) : WorldwideMapTransferState
    data class Complete(val regionId: String, val message: String) : WorldwideMapTransferState
    data class Failed(val regionId: String?, val message: String) : WorldwideMapTransferState
}

class WorldwideMapManager(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("worldwide_maps", Context.MODE_PRIVATE)
    private val downloads = appContext.getSystemService(DownloadManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val installer = Executors.newSingleThreadExecutor()
    private val installing = AtomicBoolean(false)
    private val listeners = LinkedHashSet<(WorldwideMapTransferState) -> Unit>()
    private var monitoring = false

    private val bundledRegions: List<WorldwideMapRegion> = WorldwideMapCatalog.load(appContext.assets)
    private val catalogFile = File(appContext.filesDir, "worldwide_maps/catalogue.json")
    var regions: List<WorldwideMapRegion> = loadSavedCatalog()
        private set
    var state: WorldwideMapTransferState = WorldwideMapTransferState.Idle
        private set

    var wiFiOnly: Boolean
        get() = preferences.getBoolean(KEY_WIFI_ONLY, true)
        set(value) {
            if (activeDownloadId() == null) preferences.edit().putBoolean(KEY_WIFI_ONLY, value).apply()
        }

    val activeRegion: WorldwideMapRegion?
        get() = preferences.getString(KEY_ACTIVE_REGION, null)?.let(::region)

    fun activePackageDirectory(): File? = activeRegion?.let(::installedDirectory)

    fun installedRegions(): List<WorldwideMapRegion> = regions.filter(::isInstalled)

    fun regionCovering(latitude: Double, longitude: Double): WorldwideMapRegion? =
        WorldwideMapSelection.regionAt(latitude, longitude, installedRegions())

    fun packageDirectoryCovering(latitude: Double, longitude: Double): File? =
        regionCovering(latitude, longitude)?.let(::installedDirectory)

    fun addListener(listener: (WorldwideMapTransferState) -> Unit) {
        listeners += listener
        listener(state)
    }

    fun removeListener(listener: (WorldwideMapTransferState) -> Unit) {
        listeners -= listener
    }

    fun startMonitoring() {
        if (monitoring) return
        monitoring = true
        poll()
    }

    fun stopMonitoring() {
        monitoring = false
        handler.removeCallbacksAndMessages(MONITOR_TOKEN)
    }

    fun isInstalled(region: WorldwideMapRegion): Boolean = installedDirectory(region)?.let {
        installedSha(region.id) == region.sha256 &&
            File(it, "manifest.json").isFile && File(it, "style.json").isFile
    } == true

    fun hasUpdate(region: WorldwideMapRegion): Boolean =
        installedDirectory(region) != null && installedSha(region.id) != region.sha256

    fun installedVersion(region: WorldwideMapRegion): String? {
        val text = preferences.getString(installedKey(region.id), null) ?: return null
        return runCatching { JSONObject(text).optString("version").ifBlank { null } }.getOrNull()
    }

    fun select(region: WorldwideMapRegion): Boolean {
        val directory = installedDirectory(region) ?: return false
        if (!directory.isDirectory) return false
        preferences.edit().putString(KEY_ACTIVE_REGION, region.id).apply()
        return true
    }

    fun download(region: WorldwideMapRegion) {
        if (activeDownloadId() != null || installing.get() || state is WorldwideMapTransferState.Refreshing) return
        val storage = appContext.filesDir
        val required = region.bytes * 3 + 100_000_000L
        if (storage.usableSpace <= required) {
            update(WorldwideMapTransferState.Failed(region.id, "Free at least ${formatBytes(region.bytes * 3)} before downloading this map."))
            return
        }
        val directory = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: return update(WorldwideMapTransferState.Failed(region.id, "Map download storage is unavailable."))
        val file = File(directory, "${region.id}-${region.sha256.take(12)}.zip")
        if (file.exists() && !file.delete()) {
            update(WorldwideMapTransferState.Failed(region.id, "The previous temporary download could not be replaced."))
            return
        }
        val request = DownloadManager.Request(Uri.parse(region.url))
            .setTitle("BareGPS Worldwide — ${region.title}")
            .setDescription("OpenBareMap ${region.version}")
            .setAllowedOverMetered(!wiFiOnly)
            .setAllowedOverRoaming(false)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(appContext, Environment.DIRECTORY_DOWNLOADS, file.name)
        if (wiFiOnly) request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI)
        val id = runCatching { downloads.enqueue(request) }.getOrElse {
            update(WorldwideMapTransferState.Failed(region.id, "Android could not start the map download. Check storage and network access, then try again."))
            return
        }
        preferences.edit()
            .putLong(KEY_DOWNLOAD_ID, id)
            .putString(KEY_DOWNLOAD_REGION, region.id)
            .putString(KEY_DOWNLOAD_PATH, file.absolutePath)
            .apply()
        update(WorldwideMapTransferState.Downloading(region.id, 0.0, if (wiFiOnly) "Waiting for Wi-Fi" else "Starting download"))
        poll()
    }

    fun refreshCatalog() {
        if (activeDownloadId() != null || installing.get() || state is WorldwideMapTransferState.Refreshing) return
        update(WorldwideMapTransferState.Refreshing)
        installer.execute {
            try {
                val updated = WorldwideMapCatalog.decodeRemote(
                    fetchCatalog(WORLDWIDE_CATALOG_URL),
                    fetchCatalog(APP_BUNDLE_CATALOG_URL),
                )
                val retained = regions.filter { existing ->
                    isInstalled(existing) && updated.none { it.id == existing.id }
                }
                regions = (updated + retained).distinctBy(WorldwideMapRegion::id)
                saveCatalog(regions)
                handler.post { update(WorldwideMapTransferState.Complete("", "Map list updated — ${updated.size} regions available")) }
            } catch (_: Exception) {
                handler.post { update(WorldwideMapTransferState.Failed(null, "Could not update the online map list. The saved map list is still available.")) }
            }
        }
    }

    fun cancel() {
        val id = activeDownloadId() ?: return
        downloads.remove(id)
        val regionId = preferences.getString(KEY_DOWNLOAD_REGION, null)
        File(preferences.getString(KEY_DOWNLOAD_PATH, "").orEmpty()).takeIf(File::isFile)?.delete()
        clearTransfer()
        update(WorldwideMapTransferState.Failed(regionId, "Download cancelled"))
    }

    fun remove(region: WorldwideMapRegion) {
        val directory = installedDirectory(region)
        preferences.edit().remove(installedKey(region.id)).apply()
        if (preferences.getString(KEY_ACTIVE_REGION, null) == region.id) {
            preferences.edit().remove(KEY_ACTIVE_REGION).apply()
        }
        if (directory != null && regions.none { it.id != region.id && installedDirectory(it) == directory }) {
            directory.deleteRecursively()
        }
        update(WorldwideMapTransferState.Idle)
    }

    fun close() {
        stopMonitoring()
        installer.shutdown()
    }

    private fun poll() {
        handler.removeCallbacksAndMessages(MONITOR_TOKEN)
        val id = activeDownloadId()
        if (id != null && !installing.get()) query(id)
        if (monitoring && (id != null || installing.get())) {
            handler.postAtTime({ poll() }, MONITOR_TOKEN, android.os.SystemClock.uptimeMillis() + 750)
        }
    }

    private fun query(downloadId: Long) {
        val regionId = preferences.getString(KEY_DOWNLOAD_REGION, null) ?: return clearTransfer()
        val region = region(regionId) ?: return fail(regionId, "The downloaded map is no longer in the catalogue.")
        try {
            downloads.query(DownloadManager.Query().setFilterById(downloadId))?.use { cursor ->
            if (!cursor.moveToFirst()) return fail(regionId, "Android could not find the map download.")
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
            val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)).takeIf { it > 0 } ?: region.bytes
            when (status) {
                DownloadManager.STATUS_PENDING -> update(WorldwideMapTransferState.Downloading(regionId, 0.0, if (wiFiOnly) "Waiting for Wi-Fi" else "Waiting"))
                DownloadManager.STATUS_PAUSED -> update(WorldwideMapTransferState.Downloading(regionId, fraction(downloaded, total), "Download paused by Android"))
                DownloadManager.STATUS_RUNNING -> update(WorldwideMapTransferState.Downloading(regionId, fraction(downloaded, total), "Downloading"))
                DownloadManager.STATUS_SUCCESSFUL -> install(region)
                DownloadManager.STATUS_FAILED -> {
                    val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                    fail(regionId, downloadFailureMessage(reason))
                }
            }
            }
        } catch (_: Exception) {
            fail(regionId, "Android could not read the map download state. Tap Download to try again.")
        }
    }

    private fun install(region: WorldwideMapRegion) {
        if (!installing.compareAndSet(false, true)) return
        update(WorldwideMapTransferState.Installing(region.id, 0.0))
        val downloadFile = File(preferences.getString(KEY_DOWNLOAD_PATH, "").orEmpty())
        installer.execute {
            try {
                val installed = OpenBareMapIntegrationBundle.install(
                    bundle = downloadFile,
                    region = region,
                    storage = File(appContext.filesDir, "worldwide_maps/packages"),
                ) { bytes, total -> handler.post { update(WorldwideMapTransferState.Installing(region.id, fraction(bytes, total))) } }
                val record = JSONObject()
                    .put("directory", installed.absolutePath)
                    .put("sha256", region.sha256)
                    .put("version", region.version)
                preferences.edit()
                    .putString(installedKey(region.id), record.toString())
                    .putString(KEY_ACTIVE_REGION, region.id)
                    .apply()
                downloadFile.delete()
                clearTransfer()
                handler.post { update(WorldwideMapTransferState.Complete(region.id, "${region.title} installed")) }
            } catch (failure: Exception) {
                downloadFile.delete()
                clearTransfer()
                val message = installFailureMessage(failure)
                handler.post { update(WorldwideMapTransferState.Failed(region.id, message)) }
            } finally {
                installing.set(false)
                if (monitoring) handler.post { poll() }
            }
        }
    }

    private fun installedDirectory(region: WorldwideMapRegion): File? {
        val text = preferences.getString(installedKey(region.id), null) ?: return null
        return runCatching { File(JSONObject(text).getString("directory")) }.getOrNull()?.takeIf(File::isDirectory)
    }

    private fun loadSavedCatalog(): List<WorldwideMapRegion> {
        val savedResult = runCatching { WorldwideMapCatalog.decode(catalogFile.readText()) }
        val saved = savedResult.getOrNull().orEmpty()
        if (catalogFile.isFile && (savedResult.isFailure || saved.isEmpty())) {
            runCatching {
                val backup = File(catalogFile.parentFile, "${catalogFile.name}.corrupt-${System.currentTimeMillis()}")
                catalogFile.copyTo(backup)
                catalogFile.delete()
            }
        }
        if (saved.isEmpty()) return bundledRegions
        val merged = bundledRegions.associateBy(WorldwideMapRegion::id).toMutableMap()
        saved.forEach { region ->
            val bundled = merged[region.id]
            if (bundled == null || compareVersions(region.version, bundled.version) >= 0) merged[region.id] = region
        }
        return merged.values
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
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

    private fun saveCatalog(catalog: List<WorldwideMapRegion>) {
        catalogFile.parentFile?.mkdirs()
        val temporary = File(catalogFile.parentFile, "${catalogFile.name}.tmp")
        temporary.writeText(WorldwideMapCatalog.encode(catalog))
        check(temporary.renameTo(catalogFile)) { "Could not save catalogue" }
    }

    private fun fetchCatalog(url: String): String {
        val uri = URI(url)
        require(uri.scheme == "https" && uri.host == "downloads.appsbyonzy.dev") { "Unsafe catalogue URL" }
        val connection = (uri.toURL().openConnection() as HttpsURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 20_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "BareGPSWorldwideAndroid/2.0.1")
        }
        return try {
            require(connection.responseCode == 200) { "Catalogue unavailable" }
            require(connection.url.protocol == "https" && connection.url.host == "downloads.appsbyonzy.dev") { "Unsafe catalogue redirect" }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun installedSha(regionId: String): String? {
        val text = preferences.getString(installedKey(regionId), null) ?: return null
        return runCatching { JSONObject(text).getString("sha256") }.getOrNull()
    }

    private fun activeDownloadId(): Long? = preferences.getLong(KEY_DOWNLOAD_ID, -1L).takeIf { it >= 0 }
    private fun region(id: String): WorldwideMapRegion? = regions.firstOrNull { it.id == id }

    private fun fail(regionId: String?, message: String) {
        File(preferences.getString(KEY_DOWNLOAD_PATH, "").orEmpty()).takeIf(File::isFile)?.delete()
        clearTransfer()
        update(WorldwideMapTransferState.Failed(regionId, message))
    }

    private fun downloadFailureMessage(reason: Int): String = when (reason) {
        DownloadManager.ERROR_INSUFFICIENT_SPACE,
        DownloadManager.ERROR_DEVICE_NOT_FOUND ->
            "There is not enough available storage for this map. Free some space, then try again."
        DownloadManager.ERROR_HTTP_DATA_ERROR,
        DownloadManager.ERROR_TOO_MANY_REDIRECTS,
        DownloadManager.ERROR_UNHANDLED_HTTP_CODE ->
            "The map server did not complete the download. Check your connection and try again."
        DownloadManager.ERROR_FILE_ALREADY_EXISTS,
        DownloadManager.ERROR_FILE_ERROR ->
            "Android could not save the map download. Check available storage, then try again."
        else -> "Map download failed. Check your connection and available storage, then try again."
    }

    private fun installFailureMessage(failure: Exception): String {
        val detail = failure.message.orEmpty().lowercase()
        return when {
            "checksum" in detail || "size does not match" in detail || "incomplete" in detail || "bundle" in detail ->
                "The downloaded map was damaged or incomplete. It was removed; tap Download to try again."
            "storage" in detail || "space" in detail || "create" in detail ->
                "The map could not be installed because storage is unavailable or full. Free some space, then try again."
            else -> "The map could not be installed. The temporary download was removed; tap Download to try again."
        }
    }

    private fun clearTransfer() {
        preferences.edit().remove(KEY_DOWNLOAD_ID).remove(KEY_DOWNLOAD_REGION).remove(KEY_DOWNLOAD_PATH).apply()
    }

    private fun update(newState: WorldwideMapTransferState) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            handler.post { update(newState) }
            return
        }
        state = newState
        listeners.toList().forEach { it(newState) }
    }

    private fun fraction(value: Long, total: Long): Double = if (total <= 0) 0.0 else (value.toDouble() / total).coerceIn(0.0, 1.0)
    private fun installedKey(regionId: String) = "installed_$regionId"
    private fun formatBytes(bytes: Long): String = android.text.format.Formatter.formatShortFileSize(appContext, bytes)

    private companion object {
        private val MONITOR_TOKEN = Any()
        private const val KEY_WIFI_ONLY = "wifi_only"
        private const val KEY_ACTIVE_REGION = "active_region"
        private const val KEY_DOWNLOAD_ID = "download_id"
        private const val KEY_DOWNLOAD_REGION = "download_region"
        private const val KEY_DOWNLOAD_PATH = "download_path"
        private const val WORLDWIDE_CATALOG_URL = "https://downloads.appsbyonzy.dev/OpenBareMap/worldwide-catalog-v1.json"
        private const val APP_BUNDLE_CATALOG_URL = "https://downloads.appsbyonzy.dev/OpenBareMap/app-bundles-v1/catalog.json"
    }
}
