package ie.baregps.worldwide

import android.net.Uri
import android.database.sqlite.SQLiteDatabase
import org.json.JSONObject
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@RunWith(AndroidJUnit4::class)
class OpenBareMapStartupInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun openBareMapColdStartStyleUsesBundledLocalResourcesOnly() {
        val resolver = resolver()
        try {
            val styleFile = File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!)
            val styleJson = styleFile.readText().replace("\\/", "/")

            assertTrue(styleJson.contains("http://127.0.0.1:"))
            assertTrue(styleJson.contains("/tiles/basemap.mbtiles/{z}/{x}/{y}.pbf"))
            assertTrue(styleJson.contains("/fonts/{fontstack}/{range}.pbf"))
            assertFalse(styleJson.contains("mbtiles://"))
            assertFalse(styleJson.contains("\"glyphs\": \"./fonts"))
            assertFalse(styleJson.contains("\"sprite\": \"./sprites"))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun openBareMapLocalServerRespondsForSpriteAndMissingTileWithoutNetwork() {
        val resolver = resolver()
        try {
            val styleJson = File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!).readText()
            val spriteBase = JSONObject(styleJson).getString("sprite")
            val tileUrl = JSONObject(styleJson).getJSONObject("sources").getJSONObject("basemap").getJSONArray("tiles").getString(0)
                .replace("{z}", "14")
                .replace("{x}", "0")
                .replace("{y}", "0")

            assertEquals(200, responseCode("$spriteBase.json"))
            assertTrue(responseCode(tileUrl) in setOf(200, 204))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun openBareMapStyleStillResolvesAfterLocalServerRestart() {
        val resolver = resolver()
        val firstStyle = File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!).readText()
        val firstPort = Regex("""127\.0\.0\.1:(\d+)""").find(firstStyle)!!.groupValues[1]

        resolver.stop()

        val secondStyle = File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!).readText()
        val secondPort = Regex("""127\.0\.0\.1:(\d+)""").find(secondStyle)!!.groupValues[1]

        assertNotEquals(firstPort, secondPort)
        assertFalse(secondStyle.contains("mbtiles://"))
        resolver.stop()
    }

    @Test
    fun generatedRasterStylesIncludeIrishGridOverlay() {
        val resolver = resolver()
        try {
            val styleJson = File(Uri.parse(resolver.styleUriForLayer("OpenStreetMap")).path!!).readText()

            assertTrue(styleJson.contains("http://127.0.0.1:"))
            assertTrue(styleJson.contains("/raster/OpenStreetMap/{z}/{x}/{y}.png"))
            assertTrue(styleJson.contains("/tiles/grid.mbtiles/{z}/{x}/{y}.pbf"))
            assertTrue(styleJson.contains("\"id\": \"irish-grid-1km\""))
            assertTrue(styleJson.contains("\"id\": \"irish-grid-10km\""))
            assertTrue(styleJson.contains("\"id\": \"irish-grid-labels\""))
            assertTrue(styleJson.contains("\"glyphs\": \"http://127.0.0.1:"))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun versionTwoSourcesServeRealOfflineTilesAndTownlands() {
        val resolver = resolver()
        try {
            val style = JSONObject(File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!).readText())
            val bundle = AssetCache(context).cachedAssetDirectory("OpenBareMap.bundle")
            val manifest = JSONObject(File(bundle, "manifest.json").readText())
            assertEquals("2.0.0", manifest.getString("mapVersion"))
            assertEquals(10, manifest.getInt("contourIntervalMetres"))
            val sources = style.getJSONObject("sources")
            manifest.getJSONObject("sourceFiles").keys().forEach { name ->
                val source = sources.getJSONObject(name)
                assertFalse(source.has("url"))
                val file = File(bundle, manifest.getJSONObject("sourceFiles").getString(name))
                SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
                    database.rawQuery("SELECT zoom_level, tile_column, tile_row, length(tile_data) FROM tiles " +
                        (if (name == "basemap") "ORDER BY length(tile_data) DESC LIMIT 1" else "LIMIT 1"), null).use { cursor ->
                        assertTrue(cursor.moveToFirst())
                        val z = cursor.getInt(0)
                        val x = cursor.getInt(1)
                        val y = (1 shl z) - 1 - cursor.getInt(2)
                        val url = source.getJSONArray("tiles").getString(0)
                            .replace("{z}", "$z").replace("{x}", "$x").replace("{y}", "$y")
                        val connection = URL(url).openConnection() as HttpURLConnection
                        connection.connectTimeout = 10_000
                        connection.readTimeout = 30_000
                        connection.setRequestProperty("Accept-Encoding", "identity")
                        try {
                            assertEquals("Offline tile for $name", 200, connection.responseCode)
                            assertEquals("Complete tile bytes for $name", cursor.getInt(3), connection.inputStream.use { it.readBytes().size })
                        } finally {
                            connection.disconnect()
                        }
                    }
                }
            }
            assertEquals(12, sources.getJSONObject("coast").getInt("maxzoom"))
            assertEquals(200, responseCode(sources.getJSONObject("townlands").getString("data")))
            assertFalse(style.toString().contains("{package}"))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun nativeSpriteRatiosPreserveLogicalPatternDimensions() {
        val bundle = AssetCache(context).cachedAssetDirectory("OpenBareMap.bundle")
        NativeMapSprites.prepare(bundle)
        for (suffix in listOf("", "@2x")) {
            val original = JSONObject(File(bundle, "sprites/outdoors$suffix.json").readText())
            val adapted = JSONObject(File(bundle, "sprites/outdoors-native$suffix.json").readText())
            original.keys().forEach { name ->
                val before = original.getJSONObject(name)
                val after = adapted.getJSONObject(name)
                assertTrue(after.optDouble("pixelRatio", 1.0) <= 8.0)
                for (dimension in listOf("width", "height")) {
                    assertEquals(before.getDouble(dimension) / before.optDouble("pixelRatio", 1.0),
                        after.getDouble(dimension) / after.optDouble("pixelRatio", 1.0), 0.001)
                }
            }
        }
    }

    private fun resolver(): MapStyleResolver =
        MapStyleResolver(
            cacheDir = context.cacheDir,
            assetCache = AssetCache(context),
            rasterTileCacheDirectory = { File(context.filesDir, "rasterTileCache") },
            selectedLayerName = { "OpenBareMap" },
            showsTownlands = { true },
        )

    private fun responseCode(url: String): Int {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        return try {
            connection.responseCode
        } finally {
            connection.disconnect()
        }
    }
}
