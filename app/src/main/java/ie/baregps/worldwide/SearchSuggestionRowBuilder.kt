package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import ie.baregps.worldwide.data.StartPlaceProvider

class SearchSuggestionRowBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val orange: Int,
    private val providerColor: (StartPlaceProvider) -> Int,
) {
    fun row(suggestion: SearchSuggestion, onSelected: (SearchSuggestion) -> Unit): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(4))
            addView(badge(suggestion), LinearLayout.LayoutParams(dp(26), dp(26)).apply { rightMargin = dp(9) })
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(context).apply {
                    text = suggestion.title
                    textSize = 14f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.BLACK)
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    includeFontPadding = false
                })
                addView(TextView(context).apply {
                    text = suggestion.subtitle
                    textSize = 11f
                    setTextColor(Color.rgb(120, 120, 128))
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    includeFontPadding = false
                })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            setOnClickListener { onSelected(suggestion) }
        }

    private fun badge(suggestion: SearchSuggestion): View =
        ImageView(context).apply {
            setImageBitmap(
                when (suggestion.kind) {
                    SearchKind.Hill -> MapBitmaps.triangle(orange, dp(24))
                    SearchKind.Start -> MapBitmaps.walkingCircle(providerColor(suggestion.start?.provider ?: StartPlaceProvider.MountainViews), dp(24))
                    SearchKind.Place -> MapBitmaps.placeBadge(dp(24), blue)
                }
            )
        }
}
