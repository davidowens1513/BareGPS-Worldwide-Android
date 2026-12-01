package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView

class RightRailController(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val blue: Int,
    private val compactUiScale: () -> Float,
) {
    private val buttons = mutableMapOf<RailIcon, ImageView>()

    fun addTo(root: FrameLayout, actions: List<Pair<RailIcon, () -> Unit>>) {
        buttons.clear()
        actions.forEachIndexed { index, (icon, action) ->
            val button = circleButton(icon, action)
            buttons[icon] = button
            root.addView(button, railParams(index, actions.size))
        }
    }

    fun iconBitmap(
        icon: RailIcon,
        size: Int = dp(31),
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
            gearStrokeWidth = dpFloat(2.2f),
            questionTextSize = dp(25).toFloat(),
            northTextSize = dp(12).toFloat(),
            recordsDotRadius = dpFloat(1.2f),
            scopeDotRadius = dpFloat(2.3f),
            recordsCornerRadius = dpFloat(2f),
        )

    fun updateNorth(mapBearingDegrees: Double) {
        val button = buttons[RailIcon.North] ?: return
        val presentation = RailStateDisplay.northPresentation(mapBearingDegrees, blue)
        button.setImageBitmap(iconBitmap(RailIcon.North, iconColor = presentation.iconColor, redDot = presentation.redDot))
    }

    fun updateRecording(isRecording: Boolean) {
        val button = buttons[RailIcon.Play] ?: return
        val presentation = RailStateDisplay.recordingPresentation(isRecording, blue)
        button.setImageBitmap(iconBitmap(RailIcon.Play, iconColor = presentation.iconColor, redDot = presentation.redDot))
    }

    fun updateCache(canCacheCurrentLayer: Boolean) {
        val button = buttons[RailIcon.Drive] ?: return
        val presentation = RailStateDisplay.cachePresentation(canCacheCurrentLayer, blue, Color.rgb(155, 155, 160))
        button.setImageBitmap(iconBitmap(RailIcon.Drive, iconColor = presentation.iconColor, redDot = presentation.redDot))
        button.alpha = presentation.alpha
    }

    fun updateFilter(isActive: Boolean) {
        val button = buttons[RailIcon.Filter] ?: return
        button.setImageBitmap(iconBitmap(RailIcon.Filter, redDot = isActive, dotColor = Color.rgb(52, 199, 89)))
    }

    private fun circleButton(icon: RailIcon, action: () -> Unit): ImageView =
        ImageView(context).apply {
            setImageBitmap(iconBitmap(icon))
            scaleType = ImageView.ScaleType.CENTER
            background = AppDrawables.ovalButtonBackground(strokePx = dp(1))
            elevation = dp(4).toFloat()
            setOnClickListener { action() }
        }

    private fun railParams(index: Int, count: Int): FrameLayout.LayoutParams {
        val displayMetrics = context.resources.displayMetrics
        val heightDp = displayMetrics.heightPixels / displayMetrics.density
        val spec = RailLayoutDisplay.layoutSpec(heightDp = heightDp, compactUiScale = compactUiScale(), count = count)
        return railParams(top = spec.topDp + index * spec.spacingDp)
    }

    private fun railParams(top: Int): FrameLayout.LayoutParams =
        FrameLayout.LayoutParams(dp(44), dp(44), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(top)
            rightMargin = dp(16)
        }
}
