package ie.baregps.worldwide

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AssetCacheInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun corruptPartialMbtilesAssetIsRecopied() {
        val target = File(context.cacheDir, "test-fixtures/tiny.mbtiles")
        target.parentFile?.mkdirs()
        target.writeText("bad")

        val uri = AssetCache(context).cachedAssetUri("test-fixtures/tiny.mbtiles")
        val recopied = File(Uri.parse(uri).path!!)

        assertEquals("complete-mbtiles-fixture\n", recopied.readText())
    }
}
