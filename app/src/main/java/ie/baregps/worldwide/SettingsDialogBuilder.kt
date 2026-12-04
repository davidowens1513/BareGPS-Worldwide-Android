package ie.baregps.worldwide

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.core.GridCoordinateSystem

class SettingsDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    private val dialogTextBuilder = DialogTextBuilder(context, dp)

    fun build(
        parent: LinearLayout,
        selectedCoordinateSystem: GridCoordinateSystem?,
        selectedMapOrientationDescription: String,
        compassDamping: Float,
        isMapInteractionLocked: Boolean,
        showsIrishGrid: Boolean,
        visibleOpenBareMapDetails: Set<OpenBareMapDetail>,
        onMapOrientationDescriptionView: (TextView) -> Unit,
        markerOptions: List<MarkerColorOption>,
        trackOptions: List<MarkerColorOption>,
        showsSnailTrail: Boolean,
        selectedTrackRecordingDescription: String,
        onTrackRecordingDescriptionView: (TextView) -> Unit,
        addMapOrientationSegmented: LinearLayout.() -> Unit,
        addGridOpacitySegmented: LinearLayout.() -> Unit,
        addMarkerColorRow: LinearLayout.(String, MarkerColorOption) -> Unit,
        addTrackRecordingQualitySegmented: LinearLayout.() -> Unit,
        onCompassDampingChanged: (Float) -> Unit,
        onMapInteractionLock: () -> Unit,
        onShowIrishGrid: () -> Unit,
        onOpenBareMapDetail: (OpenBareMapDetail) -> Unit,
        onShowSnailTrail: () -> Unit,
        onOpenBareMapDownloads: () -> Unit,
        onCoordinateSystemSelected: (GridCoordinateSystem?) -> Unit,
    ) {
        parent.card {
            heading("Grid Reference")
            sectionText("Choose the coordinate format shown on the map and in waypoint details.")
            coordinateSystemDropdown(selectedCoordinateSystem, onCoordinateSystemSelected)
        }
        parent.card {
            heading("Grid Opacity")
            sectionText("Choose the background opacity of the recording metrics grid and the current-position information grid.")
            addGridOpacitySegmented()
        }
        parent.card {
            heading("Map Orientation")
            sectionText("Choose whether the map stays north-up or rotates toward your heading.")
            addMapOrientationSegmented()
            onMapOrientationDescriptionView(sectionText(selectedMapOrientationDescription))
        }
        parent.card {
            heading("Compass Damping")
            sectionText("Adjust how strongly live compass readings are smoothed. More damping steadies the compass but makes it respond more slowly.")
            compassDampingSlider(compassDamping, onCompassDampingChanged)
        }
        parent.card {
            heading("Map Interaction")
            sectionText("Control whether the map accepts pan, pinch, and rotate gestures.")
            checkboxRow("Map interaction lock", isMapInteractionLocked, onClick = onMapInteractionLock)
            sectionText("When locked, the map keeps the selected orientation and ignores pan, pinch, and rotate gestures.")
        }
        parent.card {
            heading("OpenBareMap")
            sectionText("Manage downloads, installation and updates of OpenBareMap, to allow use of the app while out of cellular or Wi-Fi coverage.")
            actionLink("Manage OpenBareMap", onOpenBareMapDownloads)
            sectionText("Control detail shown on OpenBareMap. These settings do not affect OpenTopoMap, OpenStreetMap, or Satellite.")
            checkboxRow("Show Grid Lines", showsIrishGrid, onClick = onShowIrishGrid)
            OpenBareMapDetail.entries.forEach { detail ->
                checkboxRow(detail.title, detail in visibleOpenBareMapDetails) { onOpenBareMapDetail(detail) }
            }
        }
        parent.card {
            heading("Track Recording")
            sectionText("Choose how densely the app records GPX points while walking.")
            addTrackRecordingQualitySegmented()
            onTrackRecordingDescriptionView(sectionText(selectedTrackRecordingDescription))
        }
        parent.card {
            heading("Snail Trail")
            sectionText("Control whether the lightweight non-recording trail is shown on the map.")
            checkboxRow("Show Snail Trail", showsSnailTrail, onClick = onShowSnailTrail)
        }
        parent.card {
            heading("Colours")
            sectionText("Choose colours for markers, points and lines.")
            smallHeading("Markers")
            markerOptions.forEach { option -> addMarkerColorRow("Markers", option) }
            smallHeading("Tracks")
            trackOptions.forEach { option -> addMarkerColorRow("Tracks", option) }
        }
    }

    private fun LinearLayout.card(build: LinearLayout.() -> Unit) {
        val cardView = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14))
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), Color.rgb(198, 198, 202), 1f, dp(12).toFloat())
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

    private fun LinearLayout.coordinateSystemDropdown(
        selected: GridCoordinateSystem?,
        onSelected: (GridCoordinateSystem?) -> Unit,
    ) {
        val choices = listOf<GridCoordinateSystem?>(null) + GridCoordinateSystem.entries
        val titles = choices.map { it?.title ?: "Automatic" }
        var currentSelection = selected
        val adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, titles) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                (super.getView(position, convertView, parent) as TextView).apply {
                    textSize = 14f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.BLACK)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
                (super.getDropDownView(position, convertView, parent) as TextView).apply {
                    textSize = 14f
                    setTextColor(Color.BLACK)
                    setPadding(dp(16), dp(12), dp(16), dp(12))
                }
        }.apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        val spinner = Spinner(context, Spinner.MODE_DROPDOWN).apply {
            this.adapter = adapter
            contentDescription = "Grid Reference format"
            minimumHeight = dp(44)
            backgroundTintList = ColorStateList.valueOf(blue)
            setSelection(choices.indexOf(selected).coerceAtLeast(0), false)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val choice = choices[position]
                    if (choice == currentSelection) return
                    currentSelection = choice
                    onSelected(choice)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
        addView(spinner, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.compassDampingSlider(
        damping: Float,
        onChanged: (Float) -> Unit,
    ) {
        addView(SeekBar(context).apply {
            max = CompassDamping.MAX_PROGRESS
            progress = CompassDamping.progress(damping)
            contentDescription = "Compass damping"
            minimumHeight = dp(44)
            thumbTintList = ColorStateList.valueOf(blue)
            progressTintList = ColorStateList.valueOf(blue)
            progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(198, 198, 202))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) onChanged(CompassDamping.fromProgress(progress))
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

        addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(sliderLabel("No damping", Gravity.START), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(sliderLabel("Maximum", Gravity.END), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun sliderLabel(text: String, gravity: Int): TextView = TextView(context).apply {
        this.text = text
        textSize = 12f
        setTextColor(Color.rgb(72, 72, 78))
        this.gravity = gravity
    }

    private fun LinearLayout.checkboxRow(
        text: String,
        checked: Boolean,
        verticalPaddingDp: Int = 8,
        selectorSizeDp: Int = 51,
        onClick: () -> Unit,
    ) {
        var checkedState = checked
        lateinit var selector: IosSwitchView
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(verticalPaddingDp), 0, dp(verticalPaddingDp))
            isClickable = true
            setOnClickListener {
                onClick()
                checkedState = !checkedState
                selector.isOn = checkedState
            }
            addView(TextView(context).apply {
                this.text = text
                textSize = 13f
                setTextColor(Color.BLACK)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            selector = IosSwitchView(context).apply { isOn = checked }
            addView(selector, LinearLayout.LayoutParams(dp(selectorSizeDp), dp(31)))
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
