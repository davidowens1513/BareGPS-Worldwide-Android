package ie.baregps.worldwide

import android.database.sqlite.SQLiteDatabase
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.net.URLDecoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import kotlin.concurrent.thread

class LocalMbtilesServer(
    private val bundleDirectory: File,
    private val rasterCacheDirectory: File? = null,
) {
    private val databases = ConcurrentHashMap<String, SQLiteDatabase>()
    private val databaseLock = Any()
    private val executor = Executors.newCachedThreadPool()
    private var serverSocket: ServerSocket? = null
    @Volatile private var running = false

    val baseUrl: String
        get() = "http://127.0.0.1:${serverSocket?.localPort ?: 0}"

    fun start() {
        if (running) return
        serverSocket = ServerSocket(0).apply { reuseAddress = true }
        running = true
        thread(name = "baregps-mbtiles-server", isDaemon = true) {
            while (running) {
                val socket = try {
                    serverSocket?.accept()
                } catch (_: Exception) {
                    null
                } ?: continue
                try {
                    executor.execute { handle(socket) }
                } catch (_: RejectedExecutionException) {
                    // stop() can race with a final accept; close that connection
                    // instead of allowing the server thread to crash the process.
                    runCatching { socket.close() }
                }
            }
        }
    }

    fun stop() {
        running = false
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        executor.shutdownNow()
        databases.values.forEach { database ->
            try {
                database.close()
            } catch (_: Exception) {
            }
        }
        databases.clear()
    }

    private fun handle(socket: Socket) {
        try {
            socket.use { client ->
                val input = BufferedInputStream(client.getInputStream())
                val output = BufferedOutputStream(client.getOutputStream())
                val requestLine = readLine(input) ?: return
                val parts = requestLine.split(" ")
                if (parts.size < 2 || parts[0] != "GET") {
                    writeResponse(output, 405, "text/plain", "Method not allowed".toByteArray())
                    return
                }

                val path = URLDecoder.decode(parts[1].substringBefore("?"), Charsets.UTF_8.name())
                val fontMatch = Regex("""^/fonts/([^/]+)/([^/]+\.pbf)$""").matchEntire(path)
                if (fontMatch != null) {
                    val (fontStack, rangeFile) = fontMatch.destructured
                    val fontData = bundleFileData("fonts/$fontStack/$rangeFile")
                    if (fontData == null) {
                        writeResponse(output, 404, "text/plain", "Font not found".toByteArray())
                        return
                    }
                    val headers = if (fontData.isGzip()) listOf("Content-Encoding: gzip") else emptyList()
                    writeResponse(output, 200, "application/x-protobuf", fontData, headers)
                    return
                }

                val spriteMatch = Regex("""^/sprites/([^/]+\.(json|png))$""").matchEntire(path)
                if (spriteMatch != null) {
                    val (spriteFile, extension) = spriteMatch.destructured
                    val spriteData = bundleFileData("sprites/$spriteFile")
                    if (spriteData == null) {
                        writeResponse(output, 404, "text/plain", "Sprite not found".toByteArray())
                        return
                    }
                    val contentType = if (extension == "png") "image/png" else "application/json"
                    writeResponse(output, 200, contentType, spriteData)
                    return
                }

                val fileMatch = Regex("""^/files/(.+\.(geojson|json))$""").matchEntire(path)
                if (fileMatch != null) {
                    val (relativePath, extension) = fileMatch.destructured
                    val fileData = bundleFileData(relativePath)
                    if (fileData == null) {
                        writeResponse(output, 404, "text/plain", "File not found".toByteArray())
                        return
                    }
                    val contentType = if (extension == "geojson") "application/geo+json" else "application/json"
                    writeResponse(output, 200, contentType, fileData)
                    return
                }

                val rasterMatch = Regex("""^/raster/([^/]+)/(\d+)/(\d+)/(\d+)\.png$""").matchEntire(path)
                if (rasterMatch != null) {
                    val (layerName, zText, xText, yText) = rasterMatch.destructured
                    val zoom = zText.toIntOrNull()
                    val column = xText.toIntOrNull()
                    val row = yText.toIntOrNull()
                    if (zoom == null || column == null || row == null) {
                        writeResponse(output, 400, "text/plain", "Bad tile coordinate".toByteArray())
                        return
                    }
                    val tile = rasterTileData(layerName, zoom, column, row)
                    if (tile == null) {
                        writeResponse(output, 204, "text/plain", ByteArray(0))
                        return
                    }
                    writeResponse(output, 200, "image/png", tile)
                    return
                }

                val match = Regex("""^/tiles/([^/]+)/(\d+)/(\d+)/(\d+)\.(pbf|png)$""").matchEntire(path)
                if (match == null) {
                    writeResponse(output, 404, "text/plain", "Not found".toByteArray())
                    return
                }

                val (sourceName, zText, xText, yText, extension) = match.destructured
                val zoom = zText.toIntOrNull()
                val column = xText.toIntOrNull()
                val y = yText.toIntOrNull()
                if (zoom == null || column == null || y == null) {
                    writeResponse(output, 400, "text/plain", "Bad tile coordinate".toByteArray())
                    return
                }

                val row = (1 shl zoom) - 1 - y
                val tile = tileData(sourceName, zoom, column, row)
                if (tile == null) {
                    writeResponse(output, 204, "text/plain", ByteArray(0))
                    return
                }

                val contentType = if (extension == "png") "image/png" else "application/x-protobuf"
                val headers = if (extension == "pbf" && tile.isGzip()) listOf("Content-Encoding: gzip") else emptyList()
                writeResponse(output, 200, contentType, tile, headers)
            }
        } catch (error: Exception) {
            // MapLibre routinely cancels tile prefetches; closed sockets are not app errors.
            if (error !is java.io.IOException) android.util.Log.e("BareGpsTiles", "Local map request failed", error)
        }
    }

    private fun bundleFileData(relativePath: String): ByteArray? {
        if (relativePath.contains("..")) return null
        val file = File(bundleDirectory, relativePath)
        val rootPath = bundleDirectory.canonicalFile.path + File.separator
        val filePath = file.canonicalFile.path
        if (!filePath.startsWith(rootPath)) return null
        if (!file.exists() || !file.isFile) return null
        return file.readBytes()
    }

    private fun rasterTileData(layerName: String, zoom: Int, column: Int, row: Int): ByteArray? {
        val safeLayerName = layerName.replace(Regex("""[^A-Za-z0-9_.-]"""), "")
        if (safeLayerName != layerName) return null
        val cacheFile = rasterCacheDirectory
            ?.let { File(it, "$safeLayerName/$zoom/$column/$row.png") }
            ?.takeIf { it.exists() && it.isFile }
        if (cacheFile != null) return cacheFile.readBytes()

        val remote = rasterTileUrl(layerName, zoom, column, row) ?: return null
        return runCatching {
            val connection = (URL(remote).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 12000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "BareGPSWorldwideAndroid/1.0")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                connection.inputStream.use { input -> input.readBytes() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    private fun rasterTileUrl(layerName: String, zoom: Int, column: Int, row: Int): String? = when (layerName) {
        "OpenTopo" -> "https://tile.opentopomap.org/$zoom/$column/$row.png"
        "OpenStreetMap" -> "https://tile.openstreetmap.org/$zoom/$column/$row.png"
        "Satellite" -> "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$zoom/$row/$column"
        else -> null
    }

    private fun tileData(sourceName: String, zoom: Int, column: Int, row: Int): ByteArray? {
        val safeName = sourceName.replace(Regex("""[^A-Za-z0-9_.-]"""), "")
        if (!safeName.endsWith(".mbtiles", ignoreCase = true)) return null
        val databaseFile = File(bundleDirectory, "maps/$safeName")
        if (!databaseFile.canonicalPath.startsWith(bundleDirectory.canonicalPath)) return null
        if (!databaseFile.exists()) return null

        val database = synchronized(databaseLock) {
            databases[safeName] ?: SQLiteDatabase.openDatabase(
                databaseFile.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            ).also { databases[safeName] = it }
        }
        val coordinates = arrayOf(zoom.toString(), column.toString(), row.toString())
        val size = database.rawQuery(
            "SELECT length(tile_data) FROM tiles WHERE zoom_level = ? AND tile_column = ? AND tile_row = ? LIMIT 1",
            coordinates,
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else return null }
        // Dense vector tiles can exceed Android's CursorWindow BLOB limit.
        val data = java.io.ByteArrayOutputStream(size)
        var offset = 1
        while (offset <= size) {
            val chunk = database.rawQuery(
                "SELECT substr(tile_data, ?, 1048576) FROM tiles WHERE zoom_level = ? AND tile_column = ? AND tile_row = ? LIMIT 1",
                arrayOf(offset.toString(), *coordinates),
            ).use { cursor ->
                check(cursor.moveToFirst()) { "Map tile disappeared during read" }
                cursor.getBlob(0)
            }
            check(chunk.isNotEmpty()) { "Incomplete map tile" }
            data.write(chunk)
            offset += chunk.size
        }
        return data.toByteArray()
    }

    private fun writeResponse(
        output: BufferedOutputStream,
        status: Int,
        contentType: String,
        body: ByteArray,
        extraHeaders: List<String> = emptyList(),
    ) {
        val reason = when (status) {
            200 -> "OK"
            204 -> "No Content"
            400 -> "Bad Request"
            404 -> "Not Found"
            405 -> "Method Not Allowed"
            else -> "Error"
        }
        val headers = buildString {
            append("HTTP/1.1 $status $reason\r\n")
            append("Content-Type: $contentType\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Cache-Control: max-age=31536000\r\n")
            extraHeaders.forEach { append(it).append("\r\n") }
            append("Content-Length: ${body.size}\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(headers.toByteArray())
        output.write(body)
        output.flush()
    }

    private fun readLine(input: BufferedInputStream): String? {
        val buffer = StringBuilder()
        while (true) {
            val byte = input.read()
            if (byte == -1) return if (buffer.isEmpty()) null else buffer.toString()
            if (byte == '\n'.code) break
            if (byte != '\r'.code) buffer.append(byte.toChar())
            if (buffer.length > 8192) return null
        }
        return buffer.toString()
    }

    private fun ByteArray.isGzip(): Boolean =
        size >= 2 && this[0] == 0x1f.toByte() && this[1] == 0x8b.toByte()
}
