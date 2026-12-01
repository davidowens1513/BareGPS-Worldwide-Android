package ie.baregps.worldwide.maps

import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.zip.ZipFile

/** Opens OpenBareMap's Android integration kit and installs its nested resource package. */
object OpenBareMapIntegrationBundle {
    private const val RESOURCE_ENTRY = "OpenBareMap-Resources.zip"
    private const val MANIFEST_ENTRY = "BUNDLE.json"
    private const val MAX_RESOURCE_BYTES = 8L * 1024 * 1024 * 1024

    fun install(
        bundle: File,
        region: WorldwideMapRegion,
        storage: File,
        progress: (Long, Long) -> Unit = { _, _ -> },
    ): File {
        require(bundle.isFile && bundle.length() == region.bytes) { "Downloaded map size does not match the catalogue" }
        require(OpenBareMapResources.digest(bundle) == region.sha256) { "Downloaded map checksum does not match the catalogue" }
        require(storage.isDirectory || storage.mkdirs()) { "Cannot create map storage" }

        val nested = File(storage, ".resources-${region.id}-${UUID.randomUUID()}.zip")
        try {
            ZipFile(bundle).use { archive ->
                val manifestEntry = archive.getEntry(MANIFEST_ENTRY) ?: error("Map bundle has no manifest")
                require(manifestEntry.size in 1..65_536) { "Invalid map bundle manifest" }
                val manifest = archive.getInputStream(manifestEntry).bufferedReader().use { JSONObject(it.readText()) }
                require(manifest.getString("format") == "openbaremap-app-integration-bundle-v1") { "Unsupported map bundle" }
                require(manifest.getString("platform") == "android") { "Map bundle is not for Android" }
                require(manifest.getString("region") == region.id) { "Map bundle is for a different region" }
                require(manifest.getString("mapVersion") == region.version) { "Map bundle version does not match the catalogue" }

                val resourceEntry = archive.getEntry(RESOURCE_ENTRY) ?: error("Map bundle has no Android resources")
                require(!resourceEntry.isDirectory && resourceEntry.size in 1..MAX_RESOURCE_BYTES) { "Invalid Android map resources" }
                archive.getInputStream(resourceEntry).use { input ->
                    nested.outputStream().buffered().use { output -> input.copyTo(output, 1024 * 1024) }
                }
                require(nested.length() == resourceEntry.size) { "Incomplete Android map resources" }
            }
            val total = nested.length()
            return nested.inputStream().use { input ->
                OpenBareMapResources.installZip(input, storage) { bytes -> progress(bytes, total) }
            }
        } finally {
            nested.delete()
        }
    }
}
