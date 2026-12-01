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
    fun openBareMapWithoutDownloadedRegionUsesSupportedFallback() {
        val resolver = resolver()
        try {
            val styleFile = File(Uri.parse(resolver.styleUriForLayer("OpenBareMap")).path!!)
            val styleJson = styleFile.readText().replace("\\/", "/")

            assertTrue(styleJson.contains("http://127.0.0.1:"))
            assertTrue(styleJson.contains("/raster/OpenTopo/{z}/{x}/{y}.png"))
            assertTrue(styleJson.contains("/tiles/grid.mbtiles/{z}/{x}/{y}.pbf"))
            assertTrue(styleJson.contains("/fonts/{fontstack}/{range}.pbf"))
            assertFalse(styleJson.contains("mbtiles://"))
            assertFalse(styleJson.contains("basemap.mbtiles"))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun localSupportServerRespondsForFontAndGridTile() {
        val resolver = resolver()
        try {
            val style = JSONObject(File(Uri.parse(resolver.styleUriForLayer("OpenStreetMap")).path!!).readText())
            val fontUrl = style.getString("glyphs")
                .replace("{fontstack}", "Open%20Sans%20Regular")
                .replace("{range}", "0-255")
            val bundle = AssetCache(context).cachedAssetDirectory("MapSupport.bundle")
            val grid = File(bundle, "maps/grid.mbtiles")
            val tileUrl = SQLiteDatabase.openDatabase(grid.path, null, SQLiteDatabase.OPEN_READONLY).use { database ->
                database.rawQuery("SELECT zoom_level, tile_column, tile_row FROM tiles LIMIT 1", null).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    val z = cursor.getInt(0)
                    val x = cursor.getInt(1)
                    val y = (1 shl z) - 1 - cursor.getInt(2)
                    style.getJSONObject("sources").getJSONObject("irish-grid").getJSONArray("tiles").getString(0)
                        .replace("{z}", "$z").replace("{x}", "$x").replace("{y}", "$y")
                }
            }

            assertEquals(200, responseCode(fontUrl))
            assertEquals(200, responseCode(tileUrl))
        } finally {
            resolver.stop()
        }
    }

    @Test
    fun openBareMapStyleStillResolvesAfterLocalServerRestart() {
        val resolver = resolver()
        val firstStyle = File(Uri.parse(resolver.styleUriForLayer("OpenStreetMap")).path!!).readText()
        val firstPort = Regex("""127\.0\.0\.1:(\d+)""").find(firstStyle)!!.groupValues[1]

        resolver.stop()

        val secondStyle = File(Uri.parse(resolver.styleUriForLayer("OpenStreetMap")).path!!).readText()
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
    fun nativeSpriteRatiosPreserveLogicalPatternDimensions() {
        val bundle = AssetCache(context).cachedAssetDirectory("MapSupport.bundle")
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

    private fun resolver(): MapStyleResolver {
        val assetCache = AssetCache(context)
        return MapStyleResolver(
            cacheDir = context.cacheDir,
            assetCache = assetCache,
            rasterTileCacheDirectory = { File(context.filesDir, "rasterTileCache") },
            selectedLayerName = { "OpenBareMap" },
            showsTownlands = { true },
        )
    }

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
