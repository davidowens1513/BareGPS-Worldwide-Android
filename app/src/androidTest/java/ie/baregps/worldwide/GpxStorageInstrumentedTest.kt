package ie.baregps.worldwide

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GpxStorageInstrumentedTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savesRecordingDiagnosticsBesideAppExternalFiles() {
        val storage = GpxStorage(context)

        val file = storage.saveRecordingDiagnostics(
            trackName = "Diagnostic Walk",
            diagnosticsJsonLines = """{"accepted":true}""" + "\n",
        )

        try {
            assertTrue(file!!.exists())
            assertTrue(file.name.startsWith("Diagnostic-Walk-diagnostics"))
            assertTrue(file.readText().contains("accepted"))
        } finally {
            file?.delete()
        }
    }
}
