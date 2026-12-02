package ie.baregps.worldwide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchChromeDisplayTest {
    @Test
    fun collapsedStateHidesFieldSuggestionsAndKeyboard() {
        val state = SearchChromeDisplay.state(expanded = false, hasSuggestions = true)

        assertEquals(44, state.containerWidthDp)
        assertFalse(state.fieldVisible)
        assertFalse(state.suggestionsVisible)
        assertFalse(state.shouldShowKeyboard)
    }

    @Test
    fun expandedStateShowsFieldKeyboardAndOnlyShowsSuggestionsWhenAvailable() {
        val withoutSuggestions = SearchChromeDisplay.state(expanded = true, hasSuggestions = false)
        val withSuggestions = SearchChromeDisplay.state(expanded = true, hasSuggestions = true)

        assertEquals(244, withoutSuggestions.containerWidthDp)
        assertTrue(withoutSuggestions.fieldVisible)
        assertTrue(withoutSuggestions.shouldShowKeyboard)
        assertFalse(withoutSuggestions.suggestionsVisible)
        assertTrue(withSuggestions.suggestionsVisible)
    }

    @Test
    fun predictiveSearchStartsAtThreeTrimmedCharacters() {
        assertFalse(SearchChromeDisplay.shouldPredict("ab"))
        assertTrue(SearchChromeDisplay.shouldPredict(" abc "))
        assertEquals(600L, SearchChromeDisplay.PREDICTIVE_DELAY_MS)
        assertEquals(6, SearchChromeDisplay.MAX_VISIBLE_SUGGESTIONS)
    }
}
