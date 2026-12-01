package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.data.StartPlaceProvider

class SettingsDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    private val dialogTextBuilder = DialogTextBuilder(context, dp)

    fun build(
        parent: LinearLayout,
        selectedMapOrientationDescription: String,
        isMapInteractionLocked: Boolean,
        showsHillMarkers: Boolean,
        showsIrishGrid: Boolean,
        showsTownlands: Boolean,
        onMapOrientationDescriptionView: (TextView) -> Unit,
        nearestHundredStatusText: String,
        hasNearestHundredConfiguration: Boolean,
        onNearestHundredStatusView: (TextView) -> Unit,
        onNearestHundredUnsetView: (TextView) -> Unit,
        markerOptions: List<MarkerColorOption>,
        trackOptions: List<MarkerColorOption>,
        showsSnailTrail: Boolean,
        startProviders: List<StartPlaceProvider>,
        visibleStartProviders: Set<StartPlaceProvider>,
        visibleStartPlaceCount: (StartPlaceProvider) -> Int,
        recordingStatusText: String,
        selectedTrackRecordingDescription: String,
        onTrackRecordingDescriptionView: (TextView) -> Unit,
        addMapOrientationSegmented: LinearLayout.() -> Unit,
        addMarkerColorRow: LinearLayout.(String, MarkerColorOption) -> Unit,
        addStartPlaceRouteLengthSegmented: LinearLayout.() -> Unit,
        addTrackRecordingQualitySegmented: LinearLayout.() -> Unit,
        onMapInteractionLock: () -> Unit,
        onShowHillMarkers: () -> Unit,
        onShowIrishGrid: () -> Unit,
        onShowTownlands: () -> Unit,
        onSetNearestFromCurrent: () -> Unit,
        onSetNearestFromMapCentre: () -> Unit,
        onSetNearestFromGridReference: () -> Unit,
        onClearNearestHundred: () -> Unit,
        onShowSnailTrail: () -> Unit,
        onToggleStartProvider: (StartPlaceProvider) -> Unit,
        onOpenBareMapDownloads: () -> Unit,
    ) {
        parent.card {
            heading("OpenBareMap")
            sectionText("Download hiking maps for offline use. Downloads use Wi-Fi by default and continue after this dialog is closed.")
            actionLink("OpenBareMap Downloads", onOpenBareMapDownloads)
        }
        parent.card {
            heading("Map Orientation")
            sectionText("Choose whether the map stays north-up or follows the phone heading.")
            addMapOrientationSegmented()
            onMapOrientationDescriptionView(sectionText(selectedMapOrientationDescription))
        }
        parent.card {
            heading("Map Interaction")
            sectionText("When locked, the map keeps the selected orientation and ignores pan, pinch, and rotate gestures.")
            checkboxRow("Map interaction lock", isMapInteractionLocked, onClick = onMapInteractionLock)
        }
        parent.card {
            heading("Map Detail")
            sectionText("Control whether map detail markers are shown.")
            checkboxRow("Show Hill Markers", showsHillMarkers, onClick = onShowHillMarkers)
            checkboxRow("Show Grid Lines", showsIrishGrid, onClick = onShowIrishGrid)
            checkboxRow("Show Townlands", showsTownlands, onClick = onShowTownlands)
        }
        parent.card {
            heading("Nearest 100")
            sectionText("Generates a hill list from the nearest 100 hills to the chosen location.")
            statusBox(
                text = nearestHundredStatusText,
                color = if (hasNearestHundredConfiguration) Color.rgb(30, 126, 52) else Color.rgb(190, 36, 32),
                onCreated = onNearestHundredStatusView,
            )
            actionLink("Set from Current Position", onSetNearestFromCurrent)
            actionLink("Set from Map Centre", onSetNearestFromMapCentre)
            actionLink("Set from Grid Reference", onSetNearestFromGridReference)
            destructiveActionLink("Unset Nearest 100", onClearNearestHundred).apply {
                visibility = if (hasNearestHundredConfiguration) View.VISIBLE else View.GONE
                onNearestHundredUnsetView(this)
            }
        }
        parent.card {
            heading("Colours")
            smallHeading("Markers")
            markerOptions.take(3).forEach { option -> addMarkerColorRow("Markers", option) }
            smallHeading("Start Points")
            markerOptions.drop(3).forEach { option -> addMarkerColorRow("Start Points", option) }
            smallHeading("Tracks")
            trackOptions.forEach { option -> addMarkerColorRow("Tracks", option) }
        }
        parent.card {
            heading("Snail Trail")
            sectionText("Show a short recent movement trail behind your current position.")
            checkboxRow("Show Snail Trail", showsSnailTrail, onClick = onShowSnailTrail)
        }
        parent.card {
            heading("Visible Start Places")
            sectionText("Control which start-place datasets are shown on the map.")
            startProviders.forEach { provider ->
                checkboxRow(
                    text = "${provider.title}  (${visibleStartPlaceCount(provider)})",
                    checked = provider in visibleStartProviders,
                    verticalPaddingDp = 1,
                    selectorSizeDp = 36,
                ) {
                    onToggleStartProvider(provider)
                }
            }
            smallHeading("Provider Routes (Exclude routes below)")
            addStartPlaceRouteLengthSegmented()
        }
        parent.card {
            heading("Recording Quality")
            sectionText("Choose how frequently GPX recording points are sampled.")
            smallHeading("Track Recording")
            addTrackRecordingQualitySegmented()
            onTrackRecordingDescriptionView(sectionText(selectedTrackRecordingDescription))
        }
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
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(72, 72, 78))
            letterSpacing = 0.02f
            setPadding(0, dp(10), 0, dp(5))
        })
    }

    private fun LinearLayout.sectionText(text: String): TextView {
        return dialogTextBuilder.sectionText(this, text)
    }

    private fun LinearLayout.statusBox(text: String, color: Int, onCreated: (TextView) -> Unit) {
        val statusView = TextView(context).apply {
            this.text = text
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            gravity = Gravity.CENTER
            background = AppDrawables.borderRect(Color.WHITE, Color.rgb(218, 218, 224), 1f, dp(9).toFloat())
            setPadding(dp(10), dp(9), dp(10), dp(9))
        }
        onCreated(statusView)
        addView(statusView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        (statusView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(8), 0, dp(8))
    }

    private fun LinearLayout.checkboxRow(
        text: String,
        checked: Boolean,
        verticalPaddingDp: Int = 8,
        selectorSizeDp: Int = 44,
        onClick: () -> Unit,
    ) {
        var checkedState = checked
        lateinit var selector: RadioButton
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(verticalPaddingDp), 0, dp(verticalPaddingDp))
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
            addView(selector, LinearLayout.LayoutParams(dp(selectorSizeDp), dp(selectorSizeDp)))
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

    private fun LinearLayout.destructiveActionLink(text: String, onClick: () -> Unit): TextView {
        val link = TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
        }
        addView(link)
        return link
    }

    private fun LinearLayout.blueButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(blue, dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.redButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(Color.rgb(218, 55, 48), dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }
}
