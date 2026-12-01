package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.data.Peak
import kotlin.math.roundToInt

class LogRegisterDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val panelDialogHost: PanelDialogHost,
) {
    private var summaryTextView: TextView? = null

    fun build(
        parent: LinearLayout,
        query: String,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        logSummaryText: String,
        addSummarySchemaSegmented: LinearLayout.() -> Unit,
        onSearch: (String) -> Unit,
        onClearSearch: () -> Unit,
        onTogglePeak: (Peak) -> Unit,
    ) {
        parent.heading("Summary")
        parent.summaryCard(logSummaryText, addSummarySchemaSegmented)
        parent.heading("Search Hills")
        parent.searchCard(
            query = query,
            peaks = peaks,
            loggedPeakIds = loggedPeakIds,
            onSearch = onSearch,
            onClearSearch = onClearSearch,
            onTogglePeak = onTogglePeak,
        )
    }

    fun showSearchDialog(
        currentQuery: String,
        onSearch: (String) -> Unit,
        onClear: () -> Unit,
    ) {
        val input = EditText(context).apply {
            hint = "Search hills"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setText(currentQuery)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        panelDialogHost.showInputDialog(
            title = "Search Hills",
            input = input,
            primaryTitle = "Search",
            cancelTitle = "Done",
            extraActions = listOf(
                PanelDialogAction("Clear", PanelDialogActionRole.Destructive) { onClear() },
            ),
            onPrimary = { onSearch(input.text.toString().trim()) },
        )
    }

    fun showFilteredListShareDialog(
        onPdf: () -> Unit,
        onCsv: () -> Unit,
    ) {
        panelDialogHost.showActionDialog(
            title = "Share Current Hill List",
            actions = listOf(
                PanelDialogAction("PDF", onClick = onPdf),
                PanelDialogAction("CSV", onClick = onCsv),
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    fun showLogRegisterShareDialog(
        onSummaryPdf: () -> Unit,
        onFullDatabasePdf: () -> Unit,
        onFullDatabaseCsv: () -> Unit,
    ) {
        panelDialogHost.showActionDialog(
            title = "Share Logged Data",
            actions = listOf(
                PanelDialogAction("Summary PDF", onClick = onSummaryPdf),
                PanelDialogAction("Full Database PDF", onClick = onFullDatabasePdf),
                PanelDialogAction("Full Database CSV", onClick = onFullDatabaseCsv),
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(8), 0, dp(12))
        }
    }

    private fun LinearLayout.summaryCard(summaryText: String, addSummarySchemaSegmented: LinearLayout.() -> Unit) {
        val availableDialogHeight = context.resources.displayMetrics.heightPixels - dp(250)
        val summaryScrollHeight = (availableDialogHeight * 0.34f).toInt().coerceIn(dp(130), dp(245))
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(12).toFloat())
            addSummarySchemaSegmented()
            addView(ScrollView(context).apply {
                isFillViewport = false
                takeTouchPriority()
                addView(summaryTextView(summaryText), FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER_HORIZONTAL,
                ))
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, summaryScrollHeight).apply {
                topMargin = dp(10)
            })
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(8), 0, dp(12))
        }
    }

    private fun LinearLayout.searchCard(
        query: String,
        peaks: List<Peak>,
        loggedPeakIds: Set<String>,
        onSearch: (String) -> Unit,
        onClearSearch: () -> Unit,
        onTogglePeak: (Peak) -> Unit,
    ) {
        val availableDialogHeight = context.resources.displayMetrics.heightPixels - dp(250)
        val searchScrollHeight = (availableDialogHeight * 0.66f).toInt().coerceIn(dp(230), dp(470))
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(12).toFloat())
            val resultAdapter = HillLogAdapter(loggedPeakIds, onTogglePeak)
            fun renderResults(rawQuery: String) {
                val rows = LogRegisterSorter.sortedPeaks(peaks, rawQuery, loggedPeakIds)
                resultAdapter.submit(rows)
            }
            val input = searchInput(
                query = query,
                onClearSearch = {
                    onClearSearch()
                    renderResults("")
                },
                onQueryChanged = { rawQuery ->
                    onSearch(rawQuery)
                    renderResults(rawQuery)
                },
            )
            addView(input, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(ListView(context).apply {
                adapter = resultAdapter
                divider = null
                cacheColorHint = Color.TRANSPARENT
                takeTouchPriority()
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, searchScrollHeight))
            renderResults(query)
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, dp(12))
        }
    }

    private fun searchInput(query: String, onClearSearch: () -> Unit, onQueryChanged: (String) -> Unit): FrameLayout {
        lateinit var input: EditText
        lateinit var clear: TextView
        return FrameLayout(context).apply {
            background = AppDrawables.borderRect(Color.WHITE, Color.rgb(210, 210, 216), 1f, dp(8).toFloat())
            input = EditText(context).apply {
            hint = "Search hills"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setSingleLine(true)
            setText(query)
            setSelectAllOnFocus(true)
            textSize = 14f
                background = null
                setPadding(dp(12), dp(9), dp(42), dp(9))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        val raw = s?.toString().orEmpty()
                        clear.visibility = if (raw.isBlank()) View.GONE else View.VISIBLE
                        onQueryChanged(raw)
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    onQueryChanged(text.toString())
                    true
                } else {
                    false
                }
            }
        }
            addView(input, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL))
            clear = TextView(context).apply {
                text = "×"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(92, 92, 98))
                background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(190, 190, 196), 1f, dp(12).toFloat())
                visibility = if (query.isBlank()) View.GONE else View.VISIBLE
                setOnClickListener {
                    input.setText("")
                    onClearSearch()
                }
            }
            addView(clear, FrameLayout.LayoutParams(dp(24), dp(24), Gravity.END or Gravity.CENTER_VERTICAL).apply {
                rightMargin = dp(8)
            })
        }
    }

    private fun ScrollView.takeTouchPriority() {
        isNestedScrollingEnabled = true
        setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> view.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }
    }

    private fun ListView.takeTouchPriority() {
        isNestedScrollingEnabled = true
        setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> view.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }
    }

    private fun LinearLayout.heading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(10), 0, dp(6))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.sectionText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(140, 140, 145))
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(6), 0, dp(6))
        })
    }

    private fun LinearLayout.fixedWidthSectionText(text: String) {
        addView(summaryTextView(text), LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        })
    }

    private fun summaryTextView(text: String): TextView =
        TextView(context).apply {
            this.text = text
            summaryTextView = this
            textSize = 11.5f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(85, 85, 92))
            gravity = Gravity.CENTER_HORIZONTAL
            includeFontPadding = false
            setHorizontallyScrolling(true)
            setLineSpacing(dp(1).toFloat(), 1.0f)
            setPadding(0, dp(6), 0, dp(6))
        }

    fun updateSummary(text: String) {
        summaryTextView?.text = text
    }

    private fun LinearLayout.actionLink(text: String, onClick: (() -> Unit)? = null) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            if (onClick != null) setOnClickListener { onClick() }
        })
    }

    private inner class HillLogAdapter(
        private val loggedPeakIds: Set<String>,
        private val onTogglePeak: (Peak) -> Unit,
    ) : BaseAdapter() {
        private val rows = mutableListOf<Peak>()

        fun submit(peaks: List<Peak>) {
            rows.clear()
            rows.addAll(peaks)
            notifyDataSetChanged()
        }

        override fun getCount(): Int = rows.size
        override fun getItem(position: Int): Peak = rows[position]
        override fun getItemId(position: Int): Long = rows[position].mvIndex.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val holder: HillLogRowHolder
            val row = if (convertView is LinearLayout && convertView.tag is HillLogRowHolder) {
                holder = convertView.tag as HillLogRowHolder
                convertView
            } else {
                lateinit var name: TextView
                lateinit var range: TextView
                lateinit var radio: RadioButton
                val created = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(7), 0, dp(7))
                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        name = TextView(context).apply {
                            textSize = 13.5f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(Color.BLACK)
                            setSingleLine(true)
                            ellipsize = TextUtils.TruncateAt.END
                            includeFontPadding = false
                        }
                        addView(name, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                        range = TextView(context).apply {
                            textSize = 12f
                            setTextColor(Color.rgb(110, 110, 118))
                            setSingleLine(true)
                            ellipsize = TextUtils.TruncateAt.END
                            includeFontPadding = false
                            setPadding(0, dp(3), 0, 0)
                        }
                        addView(range, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                    radio = RadioButton(context).apply {
                        isClickable = false
                        isFocusable = false
                    }
                    addView(radio, LinearLayout.LayoutParams(dp(44), dp(44)))
                }
                holder = HillLogRowHolder(name, range, radio)
                created.tag = holder
                created
            }
            val peak = getItem(position)
            holder.name.text = "${peak.name} • ${peak.heightM.roundToInt()} m"
            holder.range.text = peak.rangeName
            holder.radio.isChecked = peak.mvIndex in loggedPeakIds
            row.setOnClickListener {
                onTogglePeak(peak)
                holder.radio.isChecked = !holder.radio.isChecked
            }
            return row
        }
    }

    private data class HillLogRowHolder(
        val name: TextView,
        val range: TextView,
        val radio: RadioButton,
    )
}
