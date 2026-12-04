package ie.baregps.worldwide

import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.view.Window
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Button
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class AboutDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val dpFloat: (Float) -> Float,
    private val blue: Int,
) {
    private var expandedContent: LinearLayout? = null
    private var expandedChevron: TextView? = null

    private val androidSetupEmphasis = listOf(
        "BareGPS Worldwide Android Setup Guide",
        "Location Permission",
        "Notifications",
        "Battery Saving",
        "Location Accuracy",
        "Offline Maps",
        "Caching Maps",
        "Compass and Go-To",
        "Starting GPX Recording",
        "Phone Power Settings",
        "Quick Pre-Walk Checklist",
        "Allow all the time",
        "Allow only while using the app",
        "Use precise location",
        "Turn notifications on",
        "Unrestricted",
        "Allow background activity",
        "Sleeping apps",
        "Deep sleeping apps",
        "Turn Location on",
        "Google Location Accuracy",
        "OpenBareMap",
        "OpenTopo",
        "Satellite",
        "OpenStreetMap",
        "Battery Saver",
    )

    fun build(parent: LinearLayout) {
        expandedContent = null
        expandedChevron = null
        parent.addView(TextView(context).apply {
            text = "Worldwide maps, GPX recording and waypoint collections."
            textSize = 13f
            setTextColor(Color.rgb(99, 99, 105))
            gravity = Gravity.CENTER
            includeFontPadding = false
            setPadding(dp(6), 0, dp(6), dp(10))
        })
        val sections = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = AppDrawables.borderRect(
                color = Color.rgb(247, 247, 250),
                border = Color.rgb(198, 198, 202),
                width = dpFloat(1f),
                radius = dp(10).toFloat(),
            )
        }
        val overview = AboutContent.overview
        sections.aboutSection(overview.title, overview.paragraphs, initiallyExpanded = true)
        val features = AboutContent.features
        sections.aboutSection(features.title, features.paragraphs)
        sections.aboutRecordingSection()
        sections.aboutMenusSection()
        AboutContent.postMenuSections.forEach { section ->
            sections.aboutSection(section)
        }
        parent.addView(sections, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        parent.addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(aboutLink("Privacy Policy", PRIVACY_URL), LinearLayout.LayoutParams(0, dp(42), 1f))
            addView(aboutLink("Support", SUPPORT_URL), LinearLayout.LayoutParams(0, dp(42), 1f))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.aboutSection(
        title: String,
        paragraphs: List<String>,
        initiallyExpanded: Boolean = false,
    ) {
        aboutCustomSection(title, initiallyExpanded) {
            val emphasizedPhrases = if (title == "Android Setup") androidSetupEmphasis else emptyList()
            paragraphs.forEach { bodyText(it, emphasizedPhrases) }
        }
    }

    private fun LinearLayout.aboutSection(section: AboutTextSection) {
        aboutCustomSection(section.title) {
            val emphasizedPhrases = if (section.title == "Android Setup") androidSetupEmphasis else emptyList()
            section.warningText?.let { text -> warningText(text) }
            section.paragraphs.forEachIndexed { index, paragraph ->
                bodyText(paragraph, emphasizedPhrases)
                if (index == 0) {
                    section.imageResourceName?.let { resourceName -> aboutImage(resourceName) }
                }
            }
            section.bottomLink?.let { link ->
                sectionLink(link)
            }
        }
    }

    private fun LinearLayout.aboutCustomSection(
        title: String,
        initiallyExpanded: Boolean = false,
        build: LinearLayout.() -> Unit,
    ) {
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (initiallyExpanded) View.VISIBLE else View.GONE
            setPadding(dp(12), dp(8), dp(12), dp(10))
            build()
        }
        lateinit var chevron: TextView
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(10).toFloat())
            setPadding(dp(12), dp(6), dp(10), dp(6))
            minimumHeight = dp(36)
            addView(TextView(context).apply {
                text = title
                textSize = 15.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
                includeFontPadding = false
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            chevron = TextView(context).apply {
                text = if (initiallyExpanded) "▾" else "▸"
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(90, 90, 96))
                gravity = Gravity.CENTER
                includeFontPadding = false
            }
            addView(chevron, LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.WRAP_CONTENT))
            setOnClickListener {
                val isOpening = content.visibility != View.VISIBLE
                if (isOpening) {
                    expandedContent?.visibility = View.GONE
                    expandedChevron?.text = "▸"
                    content.visibility = View.VISIBLE
                    chevron.text = "▾"
                    expandedContent = content
                    expandedChevron = chevron
                } else {
                    content.visibility = View.GONE
                    chevron.text = "▸"
                    expandedContent = null
                    expandedChevron = null
                }
            }
        }
        if (initiallyExpanded) {
            expandedContent = content
            expandedChevron = chevron
        }
        addView(header, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (header.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(2), 0, dp(2))
        }
        addView(content, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (content.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, 0, dp(4))
        }
    }

    private fun LinearLayout.aboutRecordingSection() {
        val recording = AboutContent.recording
        aboutCustomSection(recording.title) {
            recording.paragraphs.forEachIndexed { index, paragraph ->
                if (index % 2 == 0) subheading(paragraph) else bodyText(paragraph)
            }
        }
    }

    private fun LinearLayout.aboutMenusSection() {
        aboutCustomSection("Menus") {
            AboutContent.menuItems.forEach { item ->
                val menuRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.TOP
                    background = AppDrawables.roundedRect(Color.argb(165, 255, 255, 255), dp(8).toFloat())
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    addView(ImageView(context).apply {
                        setImageBitmap(railIconBitmap(item.icon, dp(26), blue))
                        scaleType = ImageView.ScaleType.CENTER
                    }, LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(10) })
                    addView(LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(TextView(context).apply {
                            text = item.title
                            textSize = 13.5f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(Color.BLACK)
                            includeFontPadding = false
                        })
                        addView(TextView(context).apply {
                            text = item.detail
                            textSize = 12.5f
                            setTextColor(Color.rgb(95, 95, 101))
                            setPadding(0, dp(2), 0, 0)
                        })
                    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                }
                addView(menuRow, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
                    (menuRow.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(4), 0, dp(4))
                }
            }
        }
    }

    private fun LinearLayout.bodyText(text: String, emphasizedPhrases: List<String> = emptyList()) {
        addView(TextView(context).apply {
            this.text = emphasizedText(text, emphasizedPhrases)
            textSize = 13f
            setTextColor(Color.rgb(80, 80, 86))
            gravity = Gravity.START
            setLineSpacing(dpFloat(1f), 1.0f)
            setPadding(0, dp(2), 0, dp(4))
        })
    }

    private fun LinearLayout.warningText(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.START
            setLineSpacing(dpFloat(1f), 1.0f)
            setPadding(0, dp(2), 0, dp(8))
        })
    }

    private fun LinearLayout.subheading(text: String) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            includeFontPadding = false
            setPadding(0, dp(5), 0, dp(1))
        })
    }

    private fun aboutLink(label: String, url: String) = TextView(context).apply {
        text = label
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(blue)
        gravity = Gravity.CENTER
        setOnClickListener { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    private fun LinearLayout.sectionLink(link: AboutLink) {
        val text = SpannableStringBuilder(link.prefix).append(link.label)
        val linkStart = link.prefix.length
        text.setSpan(
            object : ClickableSpan() {
                override fun onClick(widget: View) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                }

                override fun updateDrawState(drawState: android.text.TextPaint) {
                    drawState.color = blue
                    drawState.isUnderlineText = true
                }
            },
            linkStart,
            text.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        addView(TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(Color.rgb(80, 80, 86))
            gravity = Gravity.START
            movementMethod = LinkMovementMethod.getInstance()
            highlightColor = Color.TRANSPARENT
            setLineSpacing(dpFloat(1f), 1.0f)
            setPadding(0, dp(4), 0, dp(4))
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.aboutImage(resourceName: String) {
        val resourceId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
        if (resourceId == 0) return
        val imageView = ImageView(context).apply {
            setImageResource(resourceId)
            contentDescription = "OpenBareMap legend. Tap to enlarge."
            setOnClickListener { showEnlargedLegend(resourceId) }
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.WHITE)
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }
        addView(imageView, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).also {
            (imageView.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(6), 0, dp(8))
        }
    }

    private fun showEnlargedLegend(resourceId: Int) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val image = context.resources.openRawResource(resourceId).use { it.readBytes() }
        val encoded = Base64.encodeToString(image, Base64.NO_WRAP)
        val viewer = WebView(context).apply {
            contentDescription = "Enlarged OpenBareMap legend. Pinch to zoom and drag to move."
            settings.apply {
                javaScriptEnabled = false
                allowFileAccess = false
                allowContentAccess = false
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
            }
            loadDataWithBaseURL(null, """
                <!doctype html><html><head>
                <meta name="viewport" content="width=device-width, initial-scale=1, minimum-scale=1, maximum-scale=5">
                <style>html,body{margin:0;background:white}img{display:block;width:100%;height:auto}</style>
                </head><body><img alt="OpenBareMap legend" src="data:image/png;base64,$encoded"></body></html>
            """.trimIndent(), "text/html", "UTF-8", null)
        }
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            addView(Button(context).apply {
                text = "Close legend"
                setOnClickListener { dialog.dismiss() }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = "Pinch to zoom · Drag to move"
                gravity = Gravity.CENTER
                setTextColor(Color.DKGRAY)
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(viewer, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        dialog.setContentView(layout)
        dialog.setOnDismissListener { viewer.destroy() }
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    private fun emphasizedText(text: String, phrases: List<String>): CharSequence {
        if (phrases.isEmpty()) return text
        val spannable = SpannableString(text)
        phrases.forEach { phrase ->
            var start = text.indexOf(phrase)
            while (start >= 0) {
                spannable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    start,
                    start + phrase.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
                start = text.indexOf(phrase, start + phrase.length)
            }
        }
        return spannable
    }

    private fun railIconBitmap(icon: RailIcon, size: Int, iconColor: Int) =
        RailIconBitmaps.bitmap(
            icon = icon,
            size = size,
            iconColor = iconColor,
            redDot = false,
            strokeWidth = dpFloat(2.5f),
            recordsDotRadius = dpFloat(1.2f),
            recordsCornerRadius = dpFloat(2f),
        )

    private companion object {
        const val PRIVACY_URL = "https://mixolydian-flyingfish-56d.notion.site/BareGPS-Privacy-Policy-3410e3f94c3580dda5d6fa7b1a2b3f05"
        const val SUPPORT_URL = "https://mixolydian-flyingfish-56d.notion.site/BareGPS-Support-Page-3410e3f94c35801a996fc2730f39e5f5"
    }
}
