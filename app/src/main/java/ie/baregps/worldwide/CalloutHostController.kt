package ie.baregps.worldwide

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView

class CalloutHostController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val screenWidthPx: () -> Int,
    private val screenHeightPx: () -> Int,
) {
    private var activeCallout: View? = null

    fun show(root: FrameLayout, card: View, topDp: Int) {
        dismiss(root)
        val topPx = dp(topDp)
        val widthPx = dp(CALLOUT_WIDTH_DP)
        val screenWidth = screenWidthPx()
        val screenHeight = screenHeightPx()
        val maxHeightPx = (screenHeight - topPx - dp(96)).coerceAtLeast(dp(180))
        val leftRailReservePx = dp(40)
        val rightRailReservePx = dp(76)
        val maxLeftPx = (screenWidth - widthPx - rightRailReservePx).coerceAtLeast(leftRailReservePx)
        val leftPx = dp(40).coerceIn(leftRailReservePx, maxLeftPx)
        val scrollContainer = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val cappedHeight = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST)
                super.onMeasure(widthMeasureSpec, cappedHeight)
            }
        }.apply {
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            addView(card, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        activeCallout = scrollContainer
        root.addView(
            scrollContainer,
            FrameLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply {
                topMargin = topPx
                leftMargin = leftPx
            },
        )
    }

    fun dismiss(root: FrameLayout) {
        activeCallout?.let { root.removeView(it) }
        activeCallout = null
    }

    private companion object {
        private const val CALLOUT_WIDTH_DP = 282
    }
}
