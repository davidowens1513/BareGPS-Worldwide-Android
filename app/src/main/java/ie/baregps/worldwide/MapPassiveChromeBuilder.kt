package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

data class MapPassiveChromeHandles(
    val focusCrosshairView: View,
    val cacheProgressOverlayLabel: TextView,
    val currentGridRefLabel: TextView,
    val attributionLabel: TextView,
)

class MapPassiveChromeBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val blue: Int,
    private val green: Int,
    private val zoomSliderController: ZoomSliderController,
    private val scaleBarController: ScaleBarController,
    private val roundedRect: (Int, Float) -> Drawable,
    private val borderRect: (Int, Int, Float, Float) -> Drawable,
    private val attributionButtonBackground: () -> Drawable,
    private val gridBackgroundAlpha: () -> Int,
    private val onShowMapAttribution: () -> Unit,
) {
    fun addTo(root: FrameLayout): MapPassiveChromeHandles {
        addLogo(root)
        addZoomSlider(root)
        val focusCrosshairView = addFocusCrosshair(root)
        val cacheProgressOverlayLabel = addCacheProgressOverlay(root)
        val currentGridRefLabel = addCurrentGridRef(root)
        addScale(root)
        val attributionLabel = addAttribution(root)
        return MapPassiveChromeHandles(
            focusCrosshairView = focusCrosshairView,
            cacheProgressOverlayLabel = cacheProgressOverlayLabel,
            currentGridRefLabel = currentGridRefLabel,
            attributionLabel = attributionLabel,
        )
    }

    private fun addLogo(root: FrameLayout) {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(context).apply {
            setImageResource(R.drawable.baregps_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = roundedRect(Color.TRANSPARENT, dp(5).toFloat())
            foreground = borderRect(Color.TRANSPARENT, Color.argb(97, 255, 255, 255), 0.8f, dp(5).toFloat())
            clipToOutline = true
        }
        box.addView(logo, LinearLayout.LayoutParams(dp(24), dp(24)))
        box.addView(TextView(context).apply {
            text = "BareGPS"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(98, 0, 186))
            includeFontPadding = false
            setShadowLayer(dpFloat(1.25f), 0f, dpFloat(0.5f), Color.argb(140, 0, 0, 0))
            setSingleLine(true)
            setPadding(dp(8), 0, 0, 0)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(box, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply {
            topMargin = dp(32)
            leftMargin = dp(14)
        })
    }

    private fun addZoomSlider(root: FrameLayout) {
        val slider = zoomSliderController.createSlider(context, blue)
        val borderedSlider = FrameLayout(context).apply {
            rotation = -90f
            background = borderRect(Color.argb(24, 255, 255, 255), Color.argb(190, 0, 0, 0), 1.1f, dp(12).toFloat())
            setPadding(dp(4), 0, dp(4), 0)
            addView(slider, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        }
        root.addView(
            borderedSlider,
            FrameLayout.LayoutParams(dp(220), dp(30), Gravity.START or Gravity.CENTER_VERTICAL).apply {
                leftMargin = -dp(94)
            }
        )
    }

    private fun addFocusCrosshair(root: FrameLayout): View {
        val focusCrosshairView = FocusCrosshairView(context, dpFloat)
        root.addView(focusCrosshairView, FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER))
        return focusCrosshairView
    }

    private fun addCacheProgressOverlay(root: FrameLayout): TextView {
        val label = TextView(context).apply {
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            background = roundedRect(Color.argb(145, 255, 255, 255), dp(10).toFloat())
            setPadding(dp(10), dp(4), dp(10), dp(4))
            visibility = View.GONE
        }
        root.addView(
            label,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
                bottomMargin = dp(202)
            }
        )
        return label
    }

    private fun addCurrentGridRef(root: FrameLayout): TextView {
        val label = TextView(context).apply {
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(88, 88, 94))
            gravity = Gravity.CENTER
            background = roundedRect(Color.argb(gridBackgroundAlpha(), 255, 255, 255), dp(10).toFloat())
            includeFontPadding = false
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        root.addView(
            label,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
                bottomMargin = dp(48)
            }
        )
        return label
    }

    private fun addScale(root: FrameLayout) {
        val scaleContainer = scaleBarController.createView()
        root.addView(
            scaleContainer,
            FrameLayout.LayoutParams(dp(356), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
                bottomMargin = dp(136)
            }
        )
    }

    private fun addAttribution(root: FrameLayout): TextView {
        val label = TextView(context).apply {
            text = "i"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextColor(blue)
            background = attributionButtonBackground()
            setOnClickListener { onShowMapAttribution() }
        }
        root.addView(label, FrameLayout.LayoutParams(dp(30), dp(30), Gravity.BOTTOM or Gravity.START).apply {
            leftMargin = dp(8)
            bottomMargin = dp(52)
        })
        return label
    }
}
