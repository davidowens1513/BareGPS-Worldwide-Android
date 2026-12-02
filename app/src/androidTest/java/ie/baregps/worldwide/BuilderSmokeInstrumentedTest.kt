package ie.baregps.worldwide

import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.maplibre.android.geometry.LatLngBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BuilderSmokeInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val blue = Color.rgb(0, 122, 255)
    private val dp: (Int) -> Int = { it }

    @Test
    fun mapLayerSelectionUpdatesVisibleChoiceImmediately() {
        var selectedLayer = "OpenBareMap"
        val parent = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        MapLayerDialogBuilder(context, dp, blue).build(
            parent = parent,
            selectedLayerName = { selectedLayer },
            currentDescription = "Showing: OpenBareMap",
            openBareMapTitle = "OpenBareMap",
            onSelected = { selectedLayer = it },
        )

        textView(parent, "Satellite")!!.clickableParent().performClick()

        assertEquals("Satellite", selectedLayer)
        assertTrue(textViews(parent, "✓").isNotEmpty())
    }

    @Test
    fun cachingDeleteActionCanUpdateDialogContentWithoutClosingParent() {
        val area = CachedOfflineArea(
            id = "1",
            name = "Test cache",
            detailLevel = CacheDetailLevel.Light,
            bounds = LatLngBounds.from(54.0, -6.0, 53.0, -7.0),
            status = CachedAreaStatus.Ready,
            byteCount = 1024L,
            statusMessage = null,
            region = null,
        )
        val parent = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        var cachedAreas = listOf(area)

        fun rebuild() {
            parent.removeAllViews()
            CachingDialogBuilder(context, dp, blue).build(
                parent = parent,
                selectedDetailLevel = CacheDetailLevel.Light,
                cachedAreas = cachedAreas,
                cacheActionTitle = CacheDisplay.actionTitle("OpenTopo"),
                totalCachedText = "1 KB",
                areaDetailText = { "Light • Ready • 1 KB" },
                onDetailLevelSelected = {},
                onSaveArea = {},
                onFocusArea = {},
                onRenameOrRetry = {},
                onDeleteArea = {
                    cachedAreas = emptyList()
                    rebuild()
                },
                onDeleteAll = {},
            )
        }

        rebuild()
        assertNotNull(textView(parent, "Test cache"))

        viewWithContentDescription(parent, "Delete Test cache")!!.performClick()

        assertNotNull(textView(parent, "No offline areas saved yet."))
    }

    private fun textView(root: View, text: String): TextView? =
        textViews(root, text).firstOrNull()

    private fun textViews(root: View, text: String): List<TextView> {
        val matches = mutableListOf<TextView>()
        fun visit(view: View) {
            if (view is TextView && view.text.toString() == text) matches += view
            if (view is android.view.ViewGroup) {
                for (index in 0 until view.childCount) visit(view.getChildAt(index))
            }
        }
        visit(root)
        return matches
    }

    private fun viewWithContentDescription(root: View, description: String): View? {
        if (root.contentDescription?.toString() == description) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                viewWithContentDescription(root.getChildAt(index), description)?.let { return it }
            }
        }
        return null
    }

    private fun View.clickableParent(): View {
        var candidate = parent as? View
        while (candidate != null && !candidate.hasOnClickListeners()) {
            candidate = candidate.parent as? View
        }
        return candidate ?: error("No clickable parent found.")
    }
}
