package ie.baregps.worldwide

import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GoToDialogBuilderInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun lineTapDialogExposesKeepAndCancelActions() {
        val parent = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val clicked = mutableListOf<String>()

        GoToDialogBuilder(
            context = context,
            dp = { it },
            blue = Color.rgb(0, 122, 255),
        ).buildLineActions(
            parent = parent,
            title = "Goto selected map point",
            detail = "100 m • 045°",
            onKeep = { clicked += "keep" },
            onCancel = { clicked += "cancel" },
        )

        text(parent, "Keep Goto")!!.performClick()
        text(parent, "Cancel Goto")!!.performClick()

        assertNotNull(text(parent, "Goto selected map point"))
        assertEquals(listOf("keep", "cancel"), clicked)
    }

    private fun text(root: View, text: String): TextView? {
        if (root is TextView && root.text.toString() == text) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                val match = text(root.getChildAt(index), text)
                if (match != null) return match
            }
        }
        return null
    }
}
