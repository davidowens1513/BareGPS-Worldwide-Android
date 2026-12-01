package ie.baregps.worldwide

data class SearchChromeState(
    val containerWidthDp: Int,
    val fieldVisible: Boolean,
    val suggestionsVisible: Boolean,
    val shouldShowKeyboard: Boolean,
)

object SearchChromeDisplay {
    const val COLLAPSED_WIDTH_DP = 44
    const val EXPANDED_WIDTH_DP = 244
    const val TOOL_HEIGHT_DP = 44
    const val SUGGESTION_ROW_HEIGHT_DP = 44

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
                containerWidthDp = COLLAPSED_WIDTH_DP,
                fieldVisible = false,
                suggestionsVisible = false,
                shouldShowKeyboard = false,
            )
        }
}
