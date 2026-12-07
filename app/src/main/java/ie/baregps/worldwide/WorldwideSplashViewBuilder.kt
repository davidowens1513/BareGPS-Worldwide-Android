package ie.baregps.worldwide

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WorldwideSplashViewBuilder(
    private val context: android.content.Context,
    private val dp: (Int) -> Int,
) {
    fun create(): FrameLayout {
        val splash = FrameLayout(context).apply {
            isClickable = true
            elevation = dp(100).toFloat()
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }

        splash.addView(ImageView(context).apply {
            setImageResource(R.drawable.launch_screen_purple)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)

        val title = TextView(context).apply {
            text = "BareGPS"
            gravity = Gravity.CENTER
            setTextColor(Color.argb(189, 255, 255, 255))
            textSize = 40f
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = true
            setSingleLine(true)
        }
        splash.addView(title, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        ).apply {
            leftMargin = dp(24)
            rightMargin = dp(24)
        })

        val tagline = TextView(context).apply {
            text = "Go your own way."
            gravity = Gravity.CENTER
            setTextColor(Color.argb(189, 255, 255, 255))
            textSize = 19f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            includeFontPadding = false
            setSingleLine(true)
        }
        splash.addView(tagline, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        ).apply {
            leftMargin = dp(36)
            rightMargin = dp(36)
        })

        val versionLabel = TextView(context).apply {
            text = "Ver 2.0.2"
            setTextColor(Color.WHITE)
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            includeFontPadding = false
            setSingleLine(true)
        }
        splash.addView(versionLabel, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.START,
        ).apply {
            leftMargin = dp(16)
            bottomMargin = dp(3)
        })
        ViewCompat.setOnApplyWindowInsetsListener(versionLabel) { view, windowInsets ->
            val navigationInset = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            val params = view.layoutParams as FrameLayout.LayoutParams
            params.bottomMargin = navigationInset + dp(3)
            view.layoutParams = params
            windowInsets
        }
        ViewCompat.requestApplyInsets(versionLabel)

        splash.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            val titleCenterY = splash.height * 0.75f
            title.y = titleCenterY - title.height / 2f
            tagline.y = title.y + title.height + dp(8)
        }
        return splash
    }
}
