package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.data.TrailOverview

class CalloutCardBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
    private val green: Int,
    private val orange: Int,
) {
    fun buildPeak(
        peak: Peak,
        isLogged: Boolean,
        expandedClassification: String?,
        nearbyStarts: List<StartPlace>,
        providerColor: (StartPlaceProvider) -> Int,
        onGoTo: () -> Unit,
        onToggleLogged: () -> Unit,
        onOpenMountainViews: () -> Unit,
        onOpenStart: (StartPlace) -> Unit,
    ): View = calloutCard(widthDp = 282).apply {
        row {
            addView(triangleIcon(orange), LinearLayout.LayoutParams(dp(24), dp(24)))
            addView(TextView(context).apply {
                text = "${peak.name} • ${formattedCompactElevation(peak.heightM)}"
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        AppFormatters.alternateHillNameForDisplay(peak)?.let {
            calloutInfo("($it)", 12f, bold = true)
        }
        calloutInfo(peak.rangeName, 13f, bold = true, color = Color.BLACK)
        if (!isLogged) {
            expandedClassification?.let { calloutInfo(it, 12f, bold = true, allowWrap = true) }
        }
        calloutInfo("Prom.: ${formattedProminence(peak.prominenceM)} • Dist.: n/a", 12f, bold = true)
        calloutInfo("Grid Ref: ${gridReferenceText(peak.projectedEastingMeters, peak.projectedNorthingMeters)}", 13f, bold = true, color = Color.BLACK)
        calloutInfo("Data: Hills: MountainViews.ie", 11.5f, bold = false)
        row {
            calloutButton("Go To", onGoTo)
            calloutButton(if (isLogged) "Unlog" else "Log it", onToggleLogged)
            mvIconButton(onOpenMountainViews)
        }
        divider()
        row {
            addView(walkIconView(green), LinearLayout.LayoutParams(dp(24), dp(24)))
        }
        if (nearbyStarts.isEmpty()) {
            muted("None within 6.0 km", 13f, bold = false)
        } else {
            for (chunk in nearbyStarts.chunked(2)) {
                row {
                    chunk.forEach { start ->
                        calloutPill(StartPlaceRouteMatcher.fullDisplayName(start), providerColor(start.provider), Color.rgb(232, 248, 236)) {
                            onOpenStart(start)
                        }
                    }
                    if (chunk.size == 1) {
                        addView(View(context), LinearLayout.LayoutParams(0, dp(28), 1f).apply {
                            leftMargin = dp(4)
                        })
                    }
                }
            }
        }
    }

    fun buildStart(
        start: StartPlace,
        providerColor: (StartPlaceProvider) -> Int,
        providerTrails: List<TrailOverview>,
        nearbyPeaks: List<Peak>,
        onShowProviderTrail: (TrailOverview) -> Unit,
        onOpenMountainViewsStart: () -> Unit,
        onOpenPeak: (Peak) -> Unit,
        onDirections: () -> Unit,
    ): View = calloutCard(widthDp = 282).apply {
        val startColor = providerColor(start.provider)
        row {
            addView(View(context).apply {
                background = AppDrawables.roundedRect(startColor, dp(3).toFloat())
            }, LinearLayout.LayoutParams(dp(4), dp(24)).apply { rightMargin = dp(8) })
            addView(walkIconView(startColor), LinearLayout.LayoutParams(dp(24), dp(24)).apply { rightMargin = dp(8) })
            addView(TextView(context).apply {
                text = SearchSuggestionBuilder.startPlaceDisplayTitle(start)
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val shortName = StartPlaceRouteMatcher.shortDisplayName(start)
        if (shortName.isNotBlank() && shortName != SearchSuggestionBuilder.startPlaceDisplayTitle(start)) {
            muted("Short Name: $shortName", 13f, bold = true)
        }
        calloutInfo("Grid Ref: ${start.gridReference.ifBlank { "Not supplied" }}", 12.5f, bold = true, color = Color.BLACK)
        calloutInfo(start.heightM?.let { "Height: ${formattedCompactElevation(it)}" } ?: "Height: Not supplied", 12f, bold = true)
        if (start.status.isNotBlank()) {
            calloutInfo("Status: ${start.status}", 12f, bold = true)
        }
        calloutInfo("Parking: ${start.parking.ifBlank { "Not supplied" }}", 12f, bold = true)
        if (providerTrails.isNotEmpty()) {
            divider()
            providerTrails.take(5).forEach { trail ->
                routeSummaryBox(trail, titleColor = providerColor(trail.provider)) { onShowProviderTrail(trail) }
            }
        }
        row {
            addView(triangleIcon(green), LinearLayout.LayoutParams(dp(24), dp(24)))
            addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            if (start.provider == StartPlaceProvider.MountainViews && start.startNumber.isNotBlank()) {
                mvIconButton(onOpenMountainViewsStart)
            }
        }
        if (nearbyPeaks.isEmpty()) {
            muted("None within 6.0 km", 13f, bold = false)
        } else {
            nearbyPeaks.forEach { peak ->
                row {
                    calloutPill(peak.name, orange, Color.rgb(255, 243, 224)) {
                        onOpenPeak(peak)
                    }
                    val distance = ie.baregps.worldwide.core.distanceMeters(
                        ie.baregps.worldwide.core.GeoPoint(start.latitude, start.longitude),
                        ie.baregps.worldwide.core.GeoPoint(peak.latitude, peak.longitude),
                    )
                    val ascent = start.heightM?.let { formattedElevation(peak.heightM - it).replace(" ", "") + "↑, " }.orEmpty()
                    muted("${formattedDistance(distance).replace(" ", "")}, $ascent${formattedBearing(start.latitude, start.longitude, peak.latitude, peak.longitude)}", 12f, bold = false)
                }
            }
        }
        muted(AppFormatters.startPlaceData(start, nearbyPeaks.isNotEmpty()), 13f, bold = false)
        calloutWideButton("Directions (Google Maps)", onDirections)
    }

    private fun calloutCard(widthDp: Int): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = AppDrawables.borderRect(Color.argb(248, 255, 255, 255), Color.argb(135, 205, 205, 212), 0.8f, dp(14).toFloat())
            elevation = dp(8).toFloat()
            layoutParams = FrameLayout.LayoutParams(dp(widthDp), ViewGroup.LayoutParams.WRAP_CONTENT)
        }

    private fun LinearLayout.row(build: LinearLayout.() -> Unit) {
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(4))
            build()
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.muted(text: String, size: Float, bold: Boolean) {
        addView(TextView(context).apply {
            this.text = text
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(Color.rgb(142, 142, 147))
            setPadding(0, dp(3), 0, dp(3))
        })
    }

    private fun LinearLayout.calloutInfo(
        text: String,
        size: Float,
        bold: Boolean,
        color: Int = Color.rgb(142, 142, 147),
        allowWrap: Boolean = false,
    ) {
        addView(TextView(context).apply {
            this.text = text
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(color)
            includeFontPadding = false
            setPadding(0, dp(1), 0, dp(1))
            if (allowWrap) {
                maxLines = 3
            } else {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
        })
    }

    private fun LinearLayout.divider() {
        val dividerView = View(context).apply {
            setBackgroundColor(Color.rgb(225, 225, 230))
        }
        addView(dividerView, LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
        (dividerView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(8), 0, dp(8))
    }

    private fun LinearLayout.calloutButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(Color.rgb(229, 243, 255), dp(10).toFloat())
            setPadding(dp(10), dp(9), dp(10), dp(9))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            rightMargin = dp(8)
        })
    }

    private fun LinearLayout.mvIconButton(onClick: () -> Unit) {
        addView(ImageView(context).apply {
            setImageResource(R.drawable.region_data_provider)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(8))
            background = AppDrawables.roundedRect(Color.rgb(229, 243, 255), dp(10).toFloat())
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
            rightMargin = dp(8)
        })
    }

    private fun LinearLayout.calloutWideButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(Color.rgb(229, 243, 255), dp(10).toFloat())
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.calloutPill(
        text: String,
        color: Int,
        backgroundColor: Int,
        onClick: () -> Unit,
    ) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            background = AppDrawables.roundedRect(backgroundColor, dp(13).toFloat())
            setPadding(dp(6), dp(5), dp(6), dp(5))
            setSingleLine(true)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            includeFontPadding = false
            minHeight = dp(26)
            maxWidth = dp(128)
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(0, dp(28), 1f).apply {
            leftMargin = dp(4)
            rightMargin = dp(4)
        })
    }

    private fun LinearLayout.routeSummaryBox(trail: TrailOverview, titleColor: Int, onClick: () -> Unit) {
        val routeBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = AppDrawables.borderRect(Color.rgb(246, 246, 248), Color.argb(190, 184, 184, 190), 1.2f, dp(8).toFloat())
            setPadding(dp(9), dp(8), dp(9), dp(8))
            isClickable = true
            setOnClickListener { onClick() }
            addView(TextView(context).apply {
                text = trail.name
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(titleColor)
                setSingleLine(true)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                includeFontPadding = false
            })
            addView(TextView(context).apply {
                text = AppFormatters.routeDetail(trail)
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(84, 84, 90))
                setSingleLine(true)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                includeFontPadding = false
                setPadding(0, dp(4), 0, 0)
            })
        }
        addView(routeBox, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        (routeBox.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(4), 0, dp(4))
    }

    private fun triangleIcon(color: Int): View =
        ImageView(context).apply {
            setImageBitmap(MapBitmaps.triangle(color, dp(24)))
        }

    private fun walkIconView(color: Int): ImageView =
        ImageView(context).apply {
            setImageBitmap(MapBitmaps.walkingCircle(color, dp(24)))
        }
}
