package ie.baregps.worldwide

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalMbtilesServerInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun servesBundleFontsSpritesAndCachedRasterTiles() {
        val root = File(context.cacheDir, "server-test-${UUID.randomUUID()}").apply { mkdirs() }
        val bundle = File(root, "bundle").apply { mkdirs() }
        val raster = File(root, "raster").apply { mkdirs() }
        File(bundle, "fonts/Open Sans Regular").apply { mkdirs() }
        File(bundle, "fonts/Open Sans Regular/0-255.pbf").writeBytes(byteArrayOf(1, 2, 3))
        File(bundle, "sprites").apply { mkdirs() }
        File(bundle, "sprites/baregps.json").writeText("""{"ok":true}""")
        File(bundle, "style").apply { mkdirs() }
        File(bundle, "style/townlands.geojson").writeText("""{"type":"FeatureCollection","features":[]}""")
        File(raster, "OpenTopo/8/123/87.png").apply {
            parentFile?.mkdirs()
            writeBytes(byteArrayOf(9, 8, 7))
        }

        val server = LocalMbtilesServer(bundle, raster)
        try {
            server.start()

            val font = request("${server.baseUrl}/fonts/Open%20Sans%20Regular/0-255.pbf")
            val sprite = request("${server.baseUrl}/sprites/baregps.json")
            val geoJson = request("${server.baseUrl}/files/style/townlands.geojson")
            val tile = request("${server.baseUrl}/raster/OpenTopo/8/123/87.png")
            val missing = request("${server.baseUrl}/sprites/missing.json")
            val unsafe = request("${server.baseUrl}/raster/../8/123/87.png")

            assertEquals(200, font.status)
            assertArrayEquals(byteArrayOf(1, 2, 3), font.body)
            assertEquals(200, sprite.status)
            assertEquals("""{"ok":true}""", sprite.body.decodeToString())
            assertEquals(200, geoJson.status)
            assertEquals("""{"type":"FeatureCollection","features":[]}""", geoJson.body.decodeToString())
            assertEquals(200, tile.status)
            assertArrayEquals(byteArrayOf(9, 8, 7), tile.body)
            assertEquals(404, missing.status)
            assertEquals(404, unsafe.status)
        } finally {
            server.stop()
            root.deleteRecursively()
        }
    }

    private data class Response(val status: Int, val body: ByteArray)

    private fun request(url: String): Response {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.use { it.readBytes() } ?: ByteArray(0)
        connection.disconnect()
        return Response(status, body)
    }
}
