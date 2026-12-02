package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
    val selectedTrailPill: MapOverlayPillViews,
    val goToPointPill: GoToPointPillViews,
    val currentGridRefLabel: TextView,
    val attributionLabel: TextView,
)

data class MapOverlayPillViews(
    val root: LinearLayout,
    val label: TextView,
    val closeButton: ImageView,
)

data class GoToPointPillViews(
    val root: LinearLayout,
    val label: TextView,
    val closeButton: ImageView,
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
    private val onClearSelectedTrail: () -> Unit,
    private val onShowMapAttribution: () -> Unit,
) {
    fun addTo(root: FrameLayout): MapPassiveChromeHandles {
        addLogo(root)
        addZoomSlider(root)
        val focusCrosshairView = addFocusCrosshair(root)
        val cacheProgressOverlayLabel = addCacheProgressOverlay(root)
        val selectedTrailPill = addSelectedTrailPill(root)
        val goToPointPill = addGoToPointPill(root)
        val currentGridRefLabel = addCurrentGridRef(root)
        addScale(root)
        val attributionLabel = addAttribution(root)
        return MapPassiveChromeHandles(
            focusCrosshairView = focusCrosshairView,
            cacheProgressOverlayLabel = cacheProgressOverlayLabel,
            selectedTrailPill = selectedTrailPill,
            goToPointPill = goToPointPill,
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

    private fun addSelectedTrailPill(root: FrameLayout): MapOverlayPillViews {
        val pill = overlayPillContainer().apply {
            setPadding(dp(12), dp(7), dp(8), dp(7))
        }
        val label = overlayPillLabel(maxWidthDp = 244)
        val closeButton = ImageView(context).apply {
            setImageBitmap(closeBoxBitmap(blue))
            scaleType = ImageView.ScaleType.CENTER
            setPadding(dp(7), 0, 0, 0)
            setOnClickListener { onClearSelectedTrail() }
        }
        pill.addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        pill.addView(closeButton, LinearLayout.LayoutParams(dp(28), dp(24)))
        root.addView(
            pill,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = dp(78)
            }
        )
        return MapOverlayPillViews(root = pill, label = label, closeButton = closeButton)
    }

    private fun addGoToPointPill(root: FrameLayout): GoToPointPillViews {
        val pill = overlayPillContainer().apply {
            setPadding(dp(12), dp(7), dp(8), dp(7))
        }
        val label = overlayPillLabel(maxWidthDp = 244)
        val closeButton = ImageView(context).apply {
            setImageBitmap(closeBoxBitmap(blue))
            scaleType = ImageView.ScaleType.CENTER
            setPadding(dp(7), 0, 0, 0)
        }
        pill.addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        pill.addView(closeButton, LinearLayout.LayoutParams(dp(28), dp(24)))
        val heightDp = context.resources.displayMetrics.heightPixels / context.resources.displayMetrics.density
        root.addView(
            pill,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = dp((heightDp * 0.25f).toInt().coerceAtLeast(132))
            }
        )
        return GoToPointPillViews(root = pill, label = label, closeButton = closeButton)
    }

    private fun overlayPillContainer(): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = borderRect(Color.argb(238, 255, 255, 255), Color.rgb(184, 184, 188), 1f, dp(16).toFloat())
            visibility = View.GONE
        }

    private fun overlayPillLabel(maxWidthDp: Int): TextView =
        TextView(context).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setSingleLine(true)
            maxWidth = dp(maxWidthDp)
        }

    private fun closeBoxBitmap(color: Int): Bitmap {
        val size = dp(18)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = dpFloat(1.8f)
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val inset = dpFloat(2.2f)
        canvas.drawRoundRect(inset, inset, size - inset, size - inset, dpFloat(3f), dpFloat(3f), paint)
        canvas.drawLine(size * 0.36f, size * 0.36f, size * 0.64f, size * 0.64f, paint)
        canvas.drawLine(size * 0.64f, size * 0.36f, size * 0.36f, size * 0.64f, paint)
        return bitmap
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
