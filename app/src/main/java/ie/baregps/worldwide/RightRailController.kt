package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RightRailController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val blue: Int,
) {
    private val buttons = mutableMapOf<RailIcon, ImageView>()

    fun addTo(root: FrameLayout, actions: List<Pair<RailIcon, () -> Unit>>) {
        buttons.clear()
        actions.forEachIndexed { index, (icon, action) ->
            val button = circleButton(icon, action)
            buttons[icon] = button
            val bottomMarginDp = RailLayoutDisplay.bottomMarginsDp(actions.size)[index]
            root.addView(button, railParams(bottomMarginDp))
            ViewCompat.setOnApplyWindowInsetsListener(button) { view, windowInsets ->
                val navigationInset = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                val params = view.layoutParams as FrameLayout.LayoutParams
                params.bottomMargin = dp(bottomMarginDp) + navigationInset
                view.layoutParams = params
                windowInsets
            }
            ViewCompat.requestApplyInsets(button)
        }
    }

    fun iconBitmap(
        icon: RailIcon,
        size: Int = dp(29),
        iconColor: Int = blue,
        redDot: Boolean = false,
        dotColor: Int = Color.rgb(218, 55, 48),
    ): Bitmap =
        RailIconBitmaps.bitmap(
            icon = icon,
            size = size,
            iconColor = iconColor,
            redDot = redDot,
            dotColor = dotColor,
            strokeWidth = dpFloat(2.5f),
            recordsDotRadius = dpFloat(1.2f),
            recordsCornerRadius = dpFloat(2f),
        )

    fun updateNorth(mapBearingDegrees: Double) {
        val button = buttons[RailIcon.North] ?: return
        val presentation = RailStateDisplay.northPresentation(mapBearingDegrees, blue)
        button.setImageBitmap(iconBitmap(RailIcon.North, iconColor = presentation.iconColor, redDot = presentation.redDot))
    }

    fun updateRecording(isRecording: Boolean, hasTrackPoints: Boolean) {
        val button = buttons[RailIcon.Play] ?: return
        val presentation = RailStateDisplay.recordingPresentation(isRecording, hasTrackPoints, blue, Color.rgb(218, 55, 48))
        button.setImageBitmap(iconBitmap(
            RailIcon.Play,
            iconColor = presentation.iconColor,
            redDot = presentation.redDot,
            dotColor = presentation.dotColor ?: Color.rgb(218, 55, 48),
        ))
    }

    fun updateCache(canCacheCurrentLayer: Boolean, visibleAreaCovered: Boolean) {
        val button = buttons[RailIcon.Drive] ?: return
        val presentation = RailStateDisplay.cachePresentation(
            canCacheCurrentLayer,
            visibleAreaCovered,
            blue,
            Color.rgb(155, 155, 160),
            Color.rgb(52, 199, 89),
        )
        button.setImageBitmap(iconBitmap(
            RailIcon.Drive,
            iconColor = presentation.iconColor,
            redDot = presentation.redDot,
            dotColor = presentation.dotColor ?: Color.rgb(218, 55, 48),
        ))
        button.alpha = presentation.alpha
        button.isEnabled = presentation.enabled
        button.isClickable = presentation.enabled
        button.isFocusable = presentation.enabled
    }

    private fun circleButton(icon: RailIcon, action: () -> Unit): ImageView =
        ImageView(context).apply {
            setImageBitmap(iconBitmap(icon))
            scaleType = ImageView.ScaleType.CENTER
            background = AppDrawables.ovalButtonBackground(strokePx = dp(1))
            elevation = dp(4).toFloat()
            setOnClickListener { action() }
        }

    private fun railParams(bottom: Int): FrameLayout.LayoutParams =
        FrameLayout.LayoutParams(dp(44), dp(44), Gravity.BOTTOM or Gravity.END).apply {
            bottomMargin = dp(bottom)
            rightMargin = dp(16)
        }
}
