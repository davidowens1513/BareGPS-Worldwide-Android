package ie.baregps.worldwide

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Rect
import org.json.JSONObject
import java.io.File

/** Preserve pattern size while meeting MapLibre 11's maximum sprite pixel ratio. */
object NativeMapSprites {
    fun prepare(bundle: File) {
        for (suffix in listOf("", "@2x")) {
            val jsonFile = File(bundle, "sprites/outdoors-native$suffix.json")
            val pngFile = File(bundle, "sprites/outdoors-native$suffix.png")
            if (jsonFile.exists() && pngFile.exists()) continue
            val metadata = JSONObject(File(bundle, "sprites/outdoors$suffix.json").readText())
            val original = BitmapFactory.decodeFile(File(bundle, "sprites/outdoors$suffix.png").path)
                ?: error("Missing map sprite image")
            val atlas = original.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(atlas)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)
            metadata.keys().forEach { name ->
                val image = metadata.getJSONObject(name)
                val ratio = image.optDouble("pixelRatio", 1.0)
                if (ratio > 8.0) {
                    val x = image.getInt("x")
                    val y = image.getInt("y")
                    val width = image.getInt("width")
                    val height = image.getInt("height")
                    val newWidth = (width * 8.0 / ratio).toInt()
                    val newHeight = (height * 8.0 / ratio).toInt()
                    // Clear only the original rectangle; other atlas entries stay untouched.
                    canvas.save()
                    canvas.clipRect(x, y, x + width, y + height)
                    canvas.drawColor(0, PorterDuff.Mode.CLEAR)
                    canvas.restore()
                    canvas.drawBitmap(original, Rect(x, y, x + width, y + height),
                        Rect(x, y, x + newWidth, y + newHeight), paint)
                    image.put("width", newWidth).put("height", newHeight).put("pixelRatio", 8)
                }
            }
            val temporary = File(pngFile.parentFile, pngFile.name + ".tmp")
            temporary.outputStream().use { check(atlas.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            check(temporary.renameTo(pngFile))
            jsonFile.writeText(metadata.toString())
            original.recycle()
            atlas.recycle()
        }
    }
}
