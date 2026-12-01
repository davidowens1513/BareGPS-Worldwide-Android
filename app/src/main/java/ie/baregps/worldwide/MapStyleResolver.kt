package ie.baregps.worldwide

import android.net.Uri
import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MapStyleResolver(
    private val cacheDir: File,
    private val assetCache: AssetCache,
    private val rasterTileCacheDirectory: () -> File,
    private val selectedLayerName: () -> String,
    private val showsTownlands: () -> Boolean,
    private val downloadedOpenBareMapDirectory: () -> File? = { null },
) {
    private var localMbtilesServer: LocalMbtilesServer? = null
    private var localMbtilesBundlePath: String? = null
    var appliedOpenBareMapPackagePath: String? = null
        private set

    fun styleUriForLayer(layerName: String): String = when (layerName) {
        "OpenTopo" -> generatedRasterStyle(
            fileName = "Region-opentopo-android.json",
            name = "Ireland OpenTopo",
            tileUrl = "https://tile.opentopomap.org/{z}/{x}/{y}.png",
            attribution = "© OpenStreetMap contributors, © OpenTopoMap",
            maxZoom = 17,
        )
        "OpenBareMap" -> resolvedOpenBareMapStyleUri()
        "OpenStreetMap" -> generatedRasterStyle(
            fileName = "Region-standard-android.json",
            name = "Ireland Standard",
            tileUrl = "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
            attribution = "© OpenStreetMap contributors",
            maxZoom = 19,
        )
        "Satellite" -> generatedRasterStyle(
            fileName = "Region-satellite-android.json",
            name = "Ireland Satellite",
            tileUrl = "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
            attribution = "Sources: Esri, Maxar, Earthstar Geographics, USDA, USGS",
            maxZoom = 19,
        )
        else -> assetCache.cachedAssetUri("RegionTopographicStyle.json")
    }

    fun stop() {
        localMbtilesServer?.stop()
        localMbtilesServer = null
        localMbtilesBundlePath = null
    }

    private fun generatedRasterStyle(
        fileName: String,
        name: String,
        tileUrl: String,
        attribution: String,
        maxZoom: Int,
    ): String {
        val target = File(cacheDir, fileName)
        val localTileUrl = localRasterTileUrl(name)
        val localServer = ensureLocalTileServer()
        target.writeText(
            """
            {
              "version": 8,
              "name": "$name",
              "glyphs": "${localServer.baseUrl}/fonts/{fontstack}/{range}.pbf",
              "sources": {
                "raster-source": {
                  "type": "raster",
                  "tiles": ["$localTileUrl"],
                  "tileSize": 256,
                  "minzoom": 0,
                  "maxzoom": $maxZoom,
                  "attribution": "$attribution"
                },
                "irish-grid": {
                  "type": "vector",
                  "tiles": ["${localServer.baseUrl}/tiles/grid.mbtiles/{z}/{x}/{y}.pbf"],
                  "minzoom": 10,
                  "maxzoom": 13,
                  "bounds": [-11.250000, 51.000000, -5.150000, 55.750000]
                }
              },
              "layers": [
                {
                  "id": "raster-layer",
                  "type": "raster",
                  "source": "raster-source",
                  "minzoom": 0,
                  "maxzoom": $maxZoom
                },
                {
                  "id": "irish-grid-1km",
                  "type": "line",
                  "source": "irish-grid",
                  "source-layer": "grid_1km",
                  "minzoom": 12,
                  "paint": {
                    "line-color": "#477d91",
                    "line-opacity": ["interpolate", ["linear"], ["zoom"], 12, 0.38, 14, 0.5, 16, 0.54],
                    "line-width": ["interpolate", ["linear"], ["zoom"], 12, 0.58, 14, 0.78, 16, 0.9]
                  }
                },
                {
                  "id": "irish-grid-10km",
                  "type": "line",
                  "source": "irish-grid",
                  "source-layer": "grid_10km",
                  "minzoom": 10,
                  "paint": {
                    "line-color": "#386d82",
                    "line-opacity": ["interpolate", ["linear"], ["zoom"], 10, 0.34, 12, 0.5, 15, 0.58],
                    "line-width": ["interpolate", ["linear"], ["zoom"], 10, 0.72, 12, 1, 15, 1.2]
                  }
                },
                {
                  "id": "irish-grid-labels",
                  "type": "symbol",
                  "source": "irish-grid",
                  "source-layer": "grid_10km",
                  "minzoom": 12,
                  "layout": {
                    "symbol-placement": "line",
                    "symbol-spacing": 420,
                    "text-field": ["get", "label"],
                    "text-font": ["Open Sans Semibold"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 12, 8, 15, 9.5],
                    "text-max-angle": 5,
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "#315f72",
                    "text-opacity": 0.86,
                    "text-halo-color": "#f3efe6",
                    "text-halo-width": 1
                  }
                }
              ],
              "center": [-8.1, 53.4],
              "zoom": 6.8
            }
            """.trimIndent()
        )
        return Uri.fromFile(target).toString()
    }

    private fun localRasterTileUrl(layerDisplayName: String): String {
        val layerName = when (layerDisplayName) {
            "Ireland OpenTopo" -> "OpenTopo"
            "Worldwide OpenTopo fallback" -> "OpenTopo"
            "Ireland Standard" -> "OpenStreetMap"
            "Ireland Satellite" -> "Satellite"
            else -> selectedLayerName()
        }
        val server = ensureLocalTileServer()
        return "${server.baseUrl}/raster/$layerName/{z}/{x}/{y}.png"
    }

    private fun ensureLocalTileServer(): LocalMbtilesServer {
        val bundleDirectory = activeOpenBareMapDirectory()
        // Installed bundles live under the app's private files directory, so an
        // absolute path is already stable and avoids filesystem resolution on
        // the UI thread when the camera stops moving.
        val bundlePath = bundleDirectory.absolutePath
        if (localMbtilesBundlePath != bundlePath) {
            localMbtilesServer?.stop()
            localMbtilesServer = null
            localMbtilesBundlePath = bundlePath
        }
        return localMbtilesServer ?: LocalMbtilesServer(
            bundleDirectory = bundleDirectory,
            rasterCacheDirectory = rasterTileCacheDirectory(),
        ).also {
            it.start()
            localMbtilesServer = it
        }
    }

    private fun resolvedOpenBareMapStyleUri(): String {
        val bundleDirectory = downloadedOpenBareMapDirectory()
            ?.takeIf { File(it, "style.json").isFile && File(it, "manifest.json").isFile }
        if (bundleDirectory == null) {
            appliedOpenBareMapPackagePath = null
            return generatedRasterStyle(
                fileName = "Worldwide-opentopo-fallback-android.json",
                name = "Worldwide OpenTopo fallback",
                tileUrl = "https://tile.opentopomap.org/{z}/{x}/{y}.png",
                attribution = "© OpenStreetMap contributors, © OpenTopoMap",
                maxZoom = 17,
            )
        }
        appliedOpenBareMapPackagePath = bundleDirectory.absolutePath
        val server = ensureLocalTileServer()
        val style = JSONObject(File(bundleDirectory, "style.json").readText())
        val manifest = JSONObject(File(bundleDirectory, "manifest.json").readText())
        val sourceFiles = manifest.getJSONObject("sourceFiles")
        val sources = style.getJSONObject("sources")
        sourceFiles.keys().forEach { name ->
            val relativePath = sourceFiles.getString(name)
            val databaseFile = File(bundleDirectory, relativePath)
            val metadata = mutableMapOf<String, String>()
            SQLiteDatabase.openDatabase(databaseFile.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
                database.rawQuery("SELECT name, value FROM metadata", null).use { cursor ->
                    while (cursor.moveToNext()) metadata[cursor.getString(0)] = cursor.getString(1)
                }
            }
            val source = sources.getJSONObject(name)
            val extension = if (source.getString("type") == "raster") "png" else "pbf"
            source.remove("url")
            source.put("tiles", JSONArray().put("${server.baseUrl}/tiles/${databaseFile.name}/{z}/{x}/{y}.$extension"))
            source.put("minzoom", metadata.getValue("minzoom").toInt())
            source.put("maxzoom", metadata.getValue("maxzoom").toInt())
            metadata["bounds"]?.let { source.put("bounds", JSONArray("[$it]")) }
        }
        style.rewriteTownlandsSourceIfPresent("${server.baseUrl}/files/townlands.geojson")
        style.put("glyphs", "${server.baseUrl}/fonts/{fontstack}/{range}.pbf")
        NativeMapSprites.prepare(bundleDirectory)
        style.put("sprite", "${server.baseUrl}/sprites/outdoors-native")
        var styleJson = style.toString()
        if (!showsTownlands()) {
            styleJson = styleJson.withoutTownlands()
        }

        val target = File(cacheDir, "OpenBareMap-resolved-style-android.json")
        target.writeText(styleJson)
        return Uri.fromFile(target).toString()
    }

    private fun activeOpenBareMapDirectory(): File =
        downloadedOpenBareMapDirectory()?.takeIf { File(it, "style.json").isFile && File(it, "manifest.json").isFile }
            ?: assetCache.cachedAssetDirectory("MapSupport.bundle")

    private fun String.withoutTownlands(): String {
        val style = JSONObject(this)
        style.optJSONObject("sources")?.remove("townlands")
        val layers = style.optJSONArray("layers") ?: return style.toString()
        for (index in layers.length() - 1 downTo 0) {
            val layer = layers.optJSONObject(index) ?: continue
            if (layer.optString("id") == "townland-labels" || layer.optString("source") == "townlands") {
                layers.remove(index)
            }
        }
        return style.toString()
    }
}

internal fun JSONObject.rewriteTownlandsSourceIfPresent(dataUrl: String) {
    optJSONObject("sources")
        ?.optJSONObject("townlands")
        ?.put("data", dataUrl)
}
