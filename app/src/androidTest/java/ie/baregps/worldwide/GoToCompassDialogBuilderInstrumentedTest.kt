package ie.baregps.worldwide

import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.geometry.LatLng

@RunWith(AndroidJUnit4::class)
class GoToCompassDialogBuilderInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun compassMatchesIosContentHierarchyAndLiveBoxAction() {
        val parent = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        var tapped = false
        val views = GoToCompassDialogBuilder(context) { it }.build(
            parent = parent,
            target = GoToTarget("Camp", "Grid Ref: M 12345 67890", LatLng(53.0, -8.0)),
            lineColor = Color.rgb(0, 150, 136),
            onLiveBoxTapped = { tapped = true },
        )

        assertNotNull(text(parent, "Camp"))
        assertNotNull(text(parent, "Grid Ref: M 12345 67890"))
        assertNotNull(text(parent, "Bearing"))
        assertNotNull(text(parent, "Heading"))
        assertNotNull(text(parent, "Distance"))
        assertTrue(views.compass.layoutParams.width >= 220)

        text(parent, "Bearing")!!.parent.let { metricColumn ->
            (metricColumn as View).parent.let { topMetrics ->
                (topMetrics as View).parent.let { liveBox -> (liveBox as View).performClick() }
            }
        }
        assertEquals(true, tapped)
    }

    private fun text(root: View, value: String): TextView? {
        if (root is TextView && root.text.toString() == value) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) text(root.getChildAt(index), value)?.let { return it }
        }
        return null
    }
}
