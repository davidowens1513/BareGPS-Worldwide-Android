package ie.baregps.worldwide

import android.content.Context
import android.net.Uri
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

class AssetCache(private val context: Context) {
    fun cachedAssetUri(assetName: String): String {
        val target = File(context.cacheDir, assetName)
        copyAssetFile(assetName, target)
        return Uri.fromFile(target).toString()
    }

    fun cachedAssetDirectory(directoryName: String): File {
        // Keep installed packages separate so an app update cannot reuse stale map bytes.
        val revisionAsset = when (directoryName) {
            "MapSupport.bundle" -> "REVISION.txt"
            else -> null
        }
        val cacheName = if (revisionAsset != null) {
            val revisionBytes = context.assets.open("$directoryName/$revisionAsset").use { it.readBytes() }
            val revision = MessageDigest.getInstance("SHA-256").digest(revisionBytes)
                .joinToString("") { "%02x".format(it) }.take(16)
            "$directoryName-$revision"
        } else directoryName
        val targetDirectory = File(context.cacheDir, cacheName)
        copyAssetDirectory(directoryName, targetDirectory)
        return targetDirectory
    }

    fun cachedAssetDirectoryStyleUri(directoryName: String, stylePath: String): String {
        val targetDirectory = cachedAssetDirectory(directoryName)
        return Uri.fromFile(File(targetDirectory, stylePath)).toString()
    }

    private fun copyAssetDirectory(assetPath: String, targetDirectory: File) {
        val children = context.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            copyAssetFile(assetPath, targetDirectory)
            return
        }
        if (!targetDirectory.exists()) targetDirectory.mkdirs()
        children.forEach { child ->
            copyAssetDirectory("$assetPath/$child", File(targetDirectory, child))
        }
    }

    private fun copyAssetFile(assetName: String, target: File) {
        if (target.exists() && cachedAssetLooksComplete(assetName, target)) return
        target.parentFile?.mkdirs()
        val temporaryTarget = File(target.parentFile, "${target.name}.tmp")
        if (temporaryTarget.exists()) temporaryTarget.delete()
        context.assets.open(assetName).use { input ->
            temporaryTarget.outputStream().use { output -> input.copyTo(output) }
        }
        if (target.exists()) target.delete()
        if (!temporaryTarget.renameTo(target)) {
            temporaryTarget.inputStream().use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            temporaryTarget.delete()
        }
    }

    private fun cachedAssetLooksComplete(assetName: String, target: File): Boolean {
        val expectedLength = packagedAssetLength(assetName)
        return when {
            expectedLength != null -> target.length() == expectedLength
            assetName.endsWith(".mbtiles", ignoreCase = true) -> target.length() > 0L
            else -> false
        }
    }

    private fun packagedAssetLength(assetName: String): Long? =
        runCatching {
            context.assets.openFd(assetName).use { descriptor -> descriptor.length }
        }.getOrNull()
            ?: runCatching {
                ZipFile(context.applicationInfo.sourceDir).use { zipFile ->
                    zipFile.getEntry("assets/$assetName")?.size?.takeIf { it > 0L }
                }
            }.getOrNull()
}
