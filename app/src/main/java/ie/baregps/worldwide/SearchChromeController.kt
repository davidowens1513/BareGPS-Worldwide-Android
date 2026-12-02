package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.TextUtils
import android.view.inputmethod.EditorInfo
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.core.widget.doAfterTextChanged

class SearchChromeController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val borderRect: (Int, Int, Float, Float) -> android.graphics.drawable.Drawable,
    private val roundedRect: (Int, Float) -> android.graphics.drawable.Drawable,
    private val searchIcon: () -> Bitmap,
    private val goToCoordinatesIcon: () -> Bitmap,
    private val rowBuilder: SearchSuggestionRowBuilder,
    private val search: (String, Int, (List<SearchSuggestion>, String?) -> Unit) -> Unit,
    private val autocomplete: (String, Int, (List<SearchSuggestion>, String?) -> Unit) -> Unit,
    private val onSearchMessage: (String) -> Unit,
    private val onSelected: (SearchSuggestion) -> Unit,
    private val onGoToCoordinates: () -> Unit,
) {
    private lateinit var searchContainer: LinearLayout
    private lateinit var searchButton: ImageView
    private lateinit var searchField: EditText
    private lateinit var clearSearchButton: TextView
    private lateinit var searchSuggestionsPanel: LinearLayout
    private val predictiveHandler = Handler(Looper.getMainLooper())
    private var pendingPrediction: Runnable? = null
    private var activeRequestKey: String? = null
    private var queryGeneration = 0

    fun addTo(root: FrameLayout) {
        searchContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = borderRect(Color.argb(246, 255, 255, 255), Color.rgb(142, 142, 147), 1f, 0f)
            clipToOutline = false
            // Keep search above the bottom-anchored rail when older Android
            // versions resize the activity for the on-screen keyboard.
            elevation = dp(8).toFloat()
            visibility = View.GONE
        }
        searchContainer.addView(ImageView(context).apply {
            setImageBitmap(searchIcon())
            setColorFilter(Color.BLACK)
            setPadding(dp(9))
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(40), dp(SearchChromeDisplay.TOOL_HEIGHT_DP)))
        searchField = EditText(context).apply {
            hint = "Search worldwide places"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.rgb(120, 120, 128))
            background = null
            visibility = View.GONE
            includeFontPadding = false
            setPadding(0, 0, dp(4), 0)
            doAfterTextChanged {
                queryGeneration += 1
                cancelPendingPrediction()
                clearSearchResults()
                hint = "Search worldwide places"
                clearSearchButton.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
                schedulePredictiveSearch()
            }
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    submitSearch()
                    true
                } else {
                    false
                }
            }
        }
        searchContainer.addView(searchField, LinearLayout.LayoutParams(0, dp(SearchChromeDisplay.TOOL_HEIGHT_DP), 1f))
        clearSearchButton = TextView(context).apply {
            text = "×"
            textSize = 23f
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextColor(Color.WHITE)
            background = roundedRect(Color.rgb(198, 198, 203), dp(14).toFloat())
            contentDescription = "Clear search"
            visibility = View.GONE
            setOnClickListener { searchField.text.clear() }
        }
        searchContainer.addView(clearSearchButton, LinearLayout.LayoutParams(dp(28), dp(28)).apply {
            rightMargin = dp(8)
        })
        root.addView(searchContainer, FrameLayout.LayoutParams(dp(SearchChromeDisplay.EXPANDED_WIDTH_DP), dp(SearchChromeDisplay.TOOL_HEIGHT_DP), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(24)
            rightMargin = dp(64)
        })

        searchButton = ImageView(context).apply {
            setImageBitmap(searchIcon())
            contentDescription = "Search"
            background = AppDrawables.ovalButtonBackground(strokePx = dp(1))
            elevation = dp(4).toFloat()
            scaleType = ImageView.ScaleType.CENTER
            setOnClickListener {
                if (isExpanded() && searchField.text.isNotBlank()) {
                    submitSearch()
                } else {
                    toggle()
                }
            }
        }
        root.addView(searchButton, FrameLayout.LayoutParams(dp(SearchChromeDisplay.SEARCH_BUTTON_DP), dp(SearchChromeDisplay.SEARCH_BUTTON_DP), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(24)
            rightMargin = dp(16)
        })

        root.addView(ImageView(context).apply {
            setImageBitmap(goToCoordinatesIcon())
            contentDescription = "Go To Coordinates"
            background = borderRect(Color.argb(238, 255, 255, 255), Color.rgb(184, 184, 188), 1f, dp(22).toFloat())
            elevation = dp(3).toFloat()
            setPadding(dp(9))
            setOnClickListener { onGoToCoordinates() }
        }, FrameLayout.LayoutParams(dp(SearchChromeDisplay.GO_TO_BUTTON_DP), dp(SearchChromeDisplay.GO_TO_BUTTON_DP), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(74)
            rightMargin = dp(16)
        })

        searchSuggestionsPanel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = borderRect(Color.argb(246, 255, 255, 255), Color.rgb(142, 142, 147), 1f, 0f)
            elevation = dp(9).toFloat()
        }
        root.addView(searchSuggestionsPanel, FrameLayout.LayoutParams(dp(SearchChromeDisplay.EXPANDED_WIDTH_DP), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply {
            topMargin = dp(64)
            rightMargin = dp(64)
        })
    }

    fun toggle(expanded: Boolean = !isExpanded()) {
        if (!::searchContainer.isInitialized) return
        val params = searchContainer.layoutParams as FrameLayout.LayoutParams
        val state = SearchChromeDisplay.state(expanded)
        params.width = dp(state.containerWidthDp)
        searchContainer.layoutParams = params
        if (state.fieldVisible) {
            searchContainer.visibility = View.VISIBLE
            searchContainer.bringToFront()
            searchButton.bringToFront()
            searchSuggestionsPanel.bringToFront()
            searchField.visibility = View.VISIBLE
            searchField.requestFocus()
            inputMethodManager().showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT)
        } else {
            cancelPendingPrediction()
            queryGeneration += 1
            searchContainer.visibility = View.GONE
            searchField.visibility = View.GONE
            searchSuggestionsPanel.visibility = View.GONE
            inputMethodManager().hideSoftInputFromWindow(searchField.windowToken, 0)
            searchField.text.clear()
        }
    }

    private fun submitSearch() {
        if (!::searchSuggestionsPanel.isInitialized) return
        val query = searchField.text.toString().trim()
        if (query.length < 2) return
        cancelPendingPrediction()
        performSearch(query, predictive = false, hideKeyboard = true, reportEmptyOrError = true)
    }

    private fun schedulePredictiveSearch() {
        if (!::searchSuggestionsPanel.isInitialized || !isExpanded()) return
        val query = searchField.text.toString().trim()
        if (!SearchChromeDisplay.shouldPredict(query)) return
        val scheduledGeneration = queryGeneration
        val prediction = Runnable {
            pendingPrediction = null
            if (
                scheduledGeneration == queryGeneration &&
                isExpanded() &&
                searchField.text.toString().trim() == query
            ) {
                performSearch(query, predictive = true, hideKeyboard = false, reportEmptyOrError = false)
            }
        }
        pendingPrediction = prediction
        predictiveHandler.postDelayed(prediction, SearchChromeDisplay.PREDICTIVE_DELAY_MS)
    }

    private fun cancelPendingPrediction() {
        pendingPrediction?.let(predictiveHandler::removeCallbacks)
        pendingPrediction = null
    }

    private fun performSearch(
        query: String,
        predictive: Boolean,
        hideKeyboard: Boolean,
        reportEmptyOrError: Boolean,
    ) {
        val requestKey = "${if (predictive) "autocomplete" else "search"}|$query"
        if (activeRequestKey == requestKey) {
            if (hideKeyboard) inputMethodManager().hideSoftInputFromWindow(searchField.windowToken, 0)
            return
        }
        queryGeneration += 1
        val generation = queryGeneration
        activeRequestKey = requestKey
        clearSearchResults()
        if (hideKeyboard) inputMethodManager().hideSoftInputFromWindow(searchField.windowToken, 0)
        val request = if (predictive) autocomplete else search
        request(query, 12) requestComplete@{ rows, error ->
            if (activeRequestKey == requestKey) activeRequestKey = null
            if (generation != queryGeneration || searchField.text.toString().trim() != query) return@requestComplete
            when {
                error != null && reportEmptyOrError -> onSearchMessage(error)
                rows.isEmpty() && reportEmptyOrError -> onSearchMessage("No places found. Try adding a country or nearby town.")
                error != null || rows.isEmpty() -> Unit
                else -> {
                    rows.take(SearchChromeDisplay.MAX_VISIBLE_SUGGESTIONS).forEach { suggestion ->
                        searchSuggestionsPanel.addView(
                            rowBuilder.row(suggestion, onSelected),
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(SearchChromeDisplay.SUGGESTION_ROW_HEIGHT_DP),
                        )
                    }
                    searchSuggestionsPanel.addView(
                        attribution(rows),
                        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(20)),
                    )
                    searchSuggestionsPanel.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun clearSearchResults() {
        if (!::searchSuggestionsPanel.isInitialized) return
        searchSuggestionsPanel.removeAllViews()
        searchSuggestionsPanel.visibility = View.GONE
    }

    private fun attribution(rows: List<SearchSuggestion>): TextView = TextView(context).apply {
        text = if (rows.any { it.source == SearchSuggestionSource.Geoapify }) {
            "Search by Geoapify • © OpenStreetMap contributors"
        } else {
            "Android place search fallback"
        }
        textSize = 10f
        setTextColor(Color.rgb(99, 99, 102))
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        setPadding(dp(5), 0, dp(5), 0)
    }

    fun isExpanded(): Boolean =
        ::searchField.isInitialized && searchField.visibility == View.VISIBLE

    private fun inputMethodManager(): InputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
}
