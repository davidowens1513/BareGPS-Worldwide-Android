package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding

data class FilterDialogViews(
    val countLabel: TextView,
    val shareLabel: TextView,
)

class FilterDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    fun build(
        parent: LinearLayout,
        selectedSchema: FilterSchema,
        classificationSections: List<ClassificationSection>,
        heightBandOptions: List<HeightBandOption>,
        selectedClassificationCodes: Set<String>,
        selectedHeightBandIds: Set<String>,
        isNearestHundredConfigured: Boolean,
        addSchemaSegmented: LinearLayout.() -> Unit,
        onClassificationSelected: (FilterOption, Boolean) -> Unit,
        onHeightBandSelected: (HeightBandOption) -> Unit,
        onShare: () -> Unit,
    ): FilterDialogViews {
        lateinit var countLabel: TextView
        lateinit var shareLabel: TextView
        parent.card {
            heading("Filter")
            addSchemaSegmented()
            if (selectedSchema == FilterSchema.Classification) {
                constrainedScroll(238) {
                    classificationSections.forEach { section ->
                        smallHeading(section.title)
                        section.options.forEach { option ->
                            val isNearestHundredSetupNeeded = option.code == "L100" && !isNearestHundredConfigured
                            checkboxRow(
                                text = "${option.title}  (${option.count})",
                                checked = selectedClassificationCodes.contains(option.code),
                            ) {
                                onClassificationSelected(option, isNearestHundredSetupNeeded)
                            }
                        }
                    }
                }
            } else {
                constrainedScroll(238) {
                    smallHeading("Height Bands")
                    heightBandOptions.forEach { option ->
                        checkboxRow(
                            text = "${option.title}  (${option.count})",
                            checked = selectedHeightBandIds.contains(option.id),
                        ) {
                            onHeightBandSelected(option)
                        }
                    }
                }
            }
            countLabel = infoLabel(topPadding = 8, bottomPadding = 7)
            addView(countLabel)
        }
        parent.card {
            heading("Share Current Filtered List")
            shareLabel = infoLabel(topPadding = 4, bottomPadding = 7)
            addView(shareLabel)
            actionLink("Save/Share...", onShare)
        }
        return FilterDialogViews(countLabel, shareLabel)
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(12).toFloat())
            build()
        }
        addView(cardView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (cardView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, dp(12))
        }
    }

    private fun LinearLayout.heading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setPadding(0, dp(10), 0, dp(6))
        })
    }

    private fun LinearLayout.smallHeading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.GRAY)
            setPadding(0, dp(4), 0, 0)
        })
    }

    private fun LinearLayout.constrainedScroll(maxHeightDp: Int, build: LinearLayout.() -> Unit) {
        val inner = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            build()
        }
        val scroll = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val cappedHeight = MeasureSpec.makeMeasureSpec(dp(maxHeightDp), MeasureSpec.AT_MOST)
                super.onMeasure(widthMeasureSpec, cappedHeight)
            }
        }.apply {
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            isNestedScrollingEnabled = true
            setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> view.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
            addView(inner)
        }
        addView(scroll, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.checkboxRow(text: String, checked: Boolean, onClick: () -> Unit) {
        var checkedState = checked
        lateinit var selector: RadioButton
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(1), 0, dp(1))
            isClickable = true
            setOnClickListener {
                onClick()
                checkedState = !checkedState
                selector.isChecked = checkedState
            }
            addView(TextView(context).apply {
                this.text = text
                textSize = 13f
                setTextColor(Color.BLACK)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            selector = RadioButton(context).apply {
                isChecked = checked
                isClickable = false
                isFocusable = false
            }
            addView(selector, LinearLayout.LayoutParams(dp(32), dp(32)))
        }
        addView(row)
    }

    private fun LinearLayout.actionLink(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
        })
    }

    private fun infoLabel(topPadding: Int, bottomPadding: Int): TextView =
        TextView(context).apply {
            textSize = 13f
            setTextColor(Color.rgb(80, 80, 86))
            setLineSpacing(dp(1).toFloat(), 1.0f)
            setPadding(0, dp(topPadding), 0, dp(bottomPadding))
        }
}
