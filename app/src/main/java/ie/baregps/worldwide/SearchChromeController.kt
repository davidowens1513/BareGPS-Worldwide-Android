package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.view.setPadding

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
    private val onSubmit: (String) -> Unit,
    private val onSelected: (SearchSuggestion) -> Unit,
    private val onGoToCoordinates: () -> Unit,
) {
    private lateinit var searchContainer: LinearLayout
    private lateinit var searchField: EditText
    private lateinit var searchSuggestionsPanel: LinearLayout
    private val searchHandler = Handler(Looper.getMainLooper())
    private var queryGeneration = 0
    private var pendingSearch: Runnable? = null

    fun addTo(root: FrameLayout) {
        searchContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = borderRect(Color.argb(238, 255, 255, 255), Color.rgb(184, 184, 188), 1f, dp(22).toFloat())
            clipToOutline = false
            elevation = dp(3).toFloat()
        }
        searchField = EditText(context).apply {
            hint = "Search worldwide places"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.rgb(120, 120, 128))
            background = null
            visibility = View.GONE
            includeFontPadding = false
            setPadding(dp(10), 0, dp(4), 0)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    updateSuggestions(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        searchContainer.addView(searchField, LinearLayout.LayoutParams(0, dp(SearchChromeDisplay.TOOL_HEIGHT_DP), 1f))
        searchContainer.addView(ImageView(context).apply {
            setImageBitmap(searchIcon())
            setPadding(dp(8))
            setOnClickListener {
                if (isExpanded() && searchField.text.isNotBlank()) {
                    onSubmit(searchField.text.toString())
                } else {
                    toggle()
                }
            }
        }, LinearLayout.LayoutParams(dp(SearchChromeDisplay.COLLAPSED_WIDTH_DP), dp(SearchChromeDisplay.TOOL_HEIGHT_DP)))
        root.addView(searchContainer, FrameLayout.LayoutParams(dp(SearchChromeDisplay.COLLAPSED_WIDTH_DP), dp(SearchChromeDisplay.TOOL_HEIGHT_DP), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(74)
            rightMargin = dp(16)
        })

        root.addView(ImageView(context).apply {
            setImageBitmap(goToCoordinatesIcon())
            contentDescription = "Go To Coordinates"
            background = borderRect(Color.argb(238, 255, 255, 255), Color.rgb(184, 184, 188), 1f, dp(22).toFloat())
            elevation = dp(3).toFloat()
            setPadding(dp(9))
            setOnClickListener { onGoToCoordinates() }
        }, FrameLayout.LayoutParams(dp(SearchChromeDisplay.COLLAPSED_WIDTH_DP), dp(SearchChromeDisplay.TOOL_HEIGHT_DP), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(124)
            rightMargin = dp(16)
        })

        searchSuggestionsPanel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = roundedRect(Color.argb(246, 255, 255, 255), dp(12).toFloat())
            elevation = dp(6).toFloat()
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }
        root.addView(searchSuggestionsPanel, FrameLayout.LayoutParams(dp(SearchChromeDisplay.EXPANDED_WIDTH_DP), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply {
            topMargin = dp(174)
            rightMargin = dp(16)
        })
    }

    fun toggle(expanded: Boolean = !isExpanded()) {
        if (!::searchContainer.isInitialized) return
        val params = searchContainer.layoutParams as FrameLayout.LayoutParams
        val state = SearchChromeDisplay.state(expanded)
        params.width = dp(state.containerWidthDp)
        searchContainer.layoutParams = params
        if (state.fieldVisible) {
            searchField.visibility = View.VISIBLE
            searchField.requestFocus()
            updateSuggestions(searchField.text.toString())
            inputMethodManager().showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT)
        } else {
            searchField.visibility = View.GONE
            searchSuggestionsPanel.visibility = View.GONE
            inputMethodManager().hideSoftInputFromWindow(searchField.windowToken, 0)
        }
    }

    fun updateSuggestions(rawQuery: String) {
        if (!::searchSuggestionsPanel.isInitialized) return
        queryGeneration += 1
        val generation = queryGeneration
        pendingSearch?.let(searchHandler::removeCallbacks)
        searchSuggestionsPanel.removeAllViews()
        searchSuggestionsPanel.visibility = View.GONE
        val query = rawQuery.trim()
        if (query.length < 2) return
        pendingSearch = Runnable {
            search(query, 12) { rows, error ->
                if (generation != queryGeneration || searchField.text.toString().trim() != query) return@search
                searchSuggestionsPanel.removeAllViews()
                rows.forEach { suggestion ->
                    searchSuggestionsPanel.addView(
                        rowBuilder.row(suggestion, onSelected),
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(SearchChromeDisplay.SUGGESTION_ROW_HEIGHT_DP),
                    )
                }
                searchSuggestionsPanel.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
                searchField.hint = when {
                    error != null -> "Search unavailable — check connection"
                    rows.isEmpty() -> "No places found — try another search"
                    else -> "Search worldwide places"
                }
            }
        }.also { searchHandler.postDelayed(it, 350) }
    }

    fun isExpanded(): Boolean =
        ::searchField.isInitialized && searchField.visibility == View.VISIBLE

    private fun inputMethodManager(): InputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
}
