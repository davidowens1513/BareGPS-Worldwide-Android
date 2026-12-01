package ie.baregps.worldwide.maps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class OpenBareMapResourcesTest {
    @Test
    fun installsAndVerifiesAResourcePackage() {
        val manifest = """{"packageFormat":"openbaremap-android-resources-v1","sourceFiles":{}}""".toByteArray()
        val style = """{"version":8,"sources":{},"layers":[]}""".toByteArray()
        val checksums = "${sha(manifest)}  manifest.json\n${sha(style)}  style.json\n".toByteArray()
        val storage = Files.createTempDirectory("openbaremap-test").toFile()

        try {
            val installed = OpenBareMapResources.installZip(zipOf(
                "manifest.json" to manifest,
                "style.json" to style,
                "SHA256SUMS.txt" to checksums,
            ).inputStream(), storage)

            assertTrue(installed.isDirectory)
            OpenBareMapResources.verify(installed)
            assertEquals(8, org.json.JSONObject(OpenBareMapResources.prepareStyle(installed)).getInt("version"))
        } finally {
            storage.deleteRecursively()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZipTraversal() {
        val storage = Files.createTempDirectory("openbaremap-test").toFile()
        try {
            OpenBareMapResources.installZip(zipOf("../escape" to byteArrayOf(1)).inputStream(), storage)
        } finally {
            storage.deleteRecursively()
        }
    }

    private fun zipOf(vararg entries: Pair<String, ByteArray>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }

    private fun sha(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
