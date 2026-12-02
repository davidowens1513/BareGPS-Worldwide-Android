package ie.baregps.worldwide

import android.app.AlertDialog
import android.view.View
import android.widget.Spinner
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DialogSmokeInstrumentedTest {
    @Test
    fun mainDialogsOpenAndDoneClosesThem() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            listOf(
                "showAboutDialog" to "About BareGPS",
                "showSettingsDialog" to "Settings",
                "showGpxDialog" to "GPS Handling",
                "showLayerDialog" to "Map Layer",
                "showCachingDialog" to "Caching",
            ).forEach { (methodName, title) ->
                scenario.onActivity { activity ->
                    MainActivity::class.java.getDeclaredMethod(methodName).apply {
                        isAccessible = true
                        invoke(activity)
                    }
                    val dialog = MainActivity::class.java.getDeclaredField("latestPanelDialog").run {
                        isAccessible = true
                        get(activity) as AlertDialog
                    }
                    val root = dialog.window!!.decorView
                    assertNotNull(findText(root, title))
                    if (methodName == "showSettingsDialog") {
                        assertNotNull(findText(root, "Grid Opacity"))
                        assertNotNull(findSpinner(root))
                    }
                    val done = findText(root, "Done")
                    assertNotNull(done)
                    done!!.performClick()
                    assertFalse(dialog.isShowing)
                }
            }
        }
    }

    private fun findText(root: View, text: String): TextView? {
        if (root is TextView && root.text.toString() == text) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                val match = findText(root.getChildAt(index), text)
                if (match != null) return match
            }
        }
        return null
    }

    private fun findSpinner(root: View): Spinner? {
        if (root is Spinner) return root
        if (root is android.view.ViewGroup) {
            for (index in 0 until root.childCount) {
                val match = findSpinner(root.getChildAt(index))
                if (match != null) return match
            }
        }
        return null
    }
}
