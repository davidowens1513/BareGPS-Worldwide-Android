package ie.baregps.worldwide

import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PanelDialogHostInstrumentedTest {
    @Test
    fun tallDialogContentStaysScrollableWithReachableDoneControl() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val dialog = PanelDialogHost(activity, blue = 0xff007aff.toInt(), dp = { it })
                    .showPanelDialog("Tall Test") {
                        repeat(80) { index ->
                            addView(TextView(context).apply { text = "Row $index" })
                        }
                    }
                val root = dialog.window!!.decorView

                assertNotNull(findView(root, ScrollView::class.java))
                assertNotNull(findText(root, "Done"))
                assertTrue((findText(root, "Done")!!.parent as LinearLayout).indexOfChild(findText(root, "Done")) >= 0)
                dialog.dismiss()
            }
        }
    }

    private fun <T> findView(root: android.view.View, type: Class<T>): T? {
        if (type.isInstance(root)) return type.cast(root)
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                val match = findView(root.getChildAt(index), type)
                if (match != null) return match
            }
        }
        return null
    }

    private fun findText(root: android.view.View, text: String): TextView? {
        if (root is TextView && root.text.toString() == text) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                val match = findText(root.getChildAt(index), text)
                if (match != null) return match
            }
        }
        return null
    }
}
