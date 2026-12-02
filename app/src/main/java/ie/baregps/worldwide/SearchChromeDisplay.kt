package ie.baregps.worldwide

data class SearchChromeState(
    val containerWidthDp: Int,
    val fieldVisible: Boolean,
    val suggestionsVisible: Boolean,
    val shouldShowKeyboard: Boolean,
)

object SearchChromeDisplay {
    const val SEARCH_BUTTON_DP = 44
    const val GO_TO_BUTTON_DP = 44
    const val EXPANDED_WIDTH_DP = 244
    const val TOOL_HEIGHT_DP = 40
    const val SUGGESTION_ROW_HEIGHT_DP = 50
    const val MAX_VISIBLE_SUGGESTIONS = 6
    const val PREDICTIVE_MINIMUM_CHARACTERS = 3
    const val PREDICTIVE_DELAY_MS = 600L

    fun shouldPredict(query: String): Boolean =
        query.trim().length >= PREDICTIVE_MINIMUM_CHARACTERS

    fun state(expanded: Boolean, hasSuggestions: Boolean = false): SearchChromeState =
        if (expanded) {
            SearchChromeState(
                containerWidthDp = EXPANDED_WIDTH_DP,
                fieldVisible = true,
                suggestionsVisible = hasSuggestions,
                shouldShowKeyboard = true,
            )
        } else {
            SearchChromeState(
                containerWidthDp = SEARCH_BUTTON_DP,
                fieldVisible = false,
                suggestionsVisible = false,
                shouldShowKeyboard = false,
            )
        }
}
