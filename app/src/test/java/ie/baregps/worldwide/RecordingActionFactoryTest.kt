package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Test

class RecordingActionFactoryTest {
    @Test
    fun actionsHaveExpectedTitlesEnabledStatesAndColors() {
        val actions = factory().actions()

        assertEquals(listOf("Start", "Stop", "Save", "Discard"), actions.map { it.title })
        assertEquals(listOf(true, false, false, false), actions.map { it.enabled })
        assertEquals(listOf(1, 2, 1, 2), actions.map { it.color })
    }

    @Test
    fun startStopAndSaveRefreshRecordingUiAfterAction() {
        val calls = mutableListOf<String>()
        val actions = factory(calls).actions()

        actions.first { it.title == "Start" }.onClick()
        actions.first { it.title == "Stop" }.onClick()
        actions.first { it.title == "Save" }.onClick()

        assertEquals(listOf("start", "ui", "stop", "ui", "save", "ui"), calls)
    }

    @Test
    fun discardDoesNotRefreshUntilConfirmationCompletes() {
        val calls = mutableListOf<String>()
        val actions = factory(calls).actions()

        actions.first { it.title == "Discard" }.onClick()

        assertEquals(listOf("discard"), calls)
    }

    private fun factory(calls: MutableList<String> = mutableListOf()): RecordingActionFactory =
        RecordingActionFactory(
            primaryColor = 1,
            destructiveColor = 2,
            onStart = { calls += "start" },
            onStop = { calls += "stop" },
            onSave = { calls += "save" },
            onDiscard = { calls += "discard" },
            onRecordingUiChanged = { calls += "ui" },
        )
}
