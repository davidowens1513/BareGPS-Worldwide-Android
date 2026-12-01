package ie.baregps.worldwide.maps

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import ie.baregps.worldwide.AppDrawables
import ie.baregps.worldwide.R

class WorldwideMapDownloadsDialog(
    private val context: Context,
    private val manager: WorldwideMapManager,
    private val onShowRegion: (WorldwideMapRegion) -> Unit,
) {
    private lateinit var dialog: AlertDialog
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private lateinit var search: EditText
    private lateinit var allMapsButton: TextView
    private lateinit var downloadedButton: TextView
    private var downloadedOnly = false
    private val blue = Color.rgb(0, 122, 255)
    private val openGroups = linkedSetOf<String>()
    private val stateListener: (WorldwideMapTransferState) -> Unit = {
        if (::dialog.isInitialized && dialog.isShowing) rebuild()
    }

    fun show() {
        search = EditText(context).apply {
            hint = "Search maps or groups"
            isSingleLine = true
            textSize = 15f
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = AppDrawables.borderRect(Color.WHITE, Color.rgb(198, 198, 202), 1f, dp(10).toFloat())
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = rebuild()
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        status = TextView(context).apply {
            textSize = 13f
            setTextColor(Color.rgb(99, 99, 105))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(5), dp(8), dp(7))
        }
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(4))
            addView(header(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(search, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(filterSegments(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(status, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(ScrollView(context).apply { addView(list) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(TextView(context).apply {
                text = "View full map coverage on OpenBareMap.com"
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(blue)
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(6))
                setOnClickListener {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openbaremap.com/maps/")))
                }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(TextView(context).apply {
                text = "Done"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(blue)
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(12))
                setOnClickListener { dialog.dismiss() }
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        dialog = AlertDialog.Builder(context).setView(content).create()
        dialog.setOnDismissListener { manager.removeListener(stateListener) }
        manager.addListener(stateListener)
        rebuild()
        dialog.show()
        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setDimAmount(0.35f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }

    private fun header() = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, 0, 0, dp(12))
        addView(ImageView(context).apply {
            setImageResource(R.drawable.baregps_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = AppDrawables.roundedRect(Color.TRANSPARENT, dp(5).toFloat())
            foreground = AppDrawables.borderRect(Color.TRANSPARENT, Color.rgb(198, 198, 202), 1f, dp(5).toFloat())
            clipToOutline = true
        }, LinearLayout.LayoutParams(dp(24), dp(24)))
        addView(TextView(context).apply {
            text = "OpenBareMap Downloads"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            leftMargin = dp(10)
            rightMargin = dp(10)
        })
        addView(TextView(context).apply {
            text = "•••"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            contentDescription = "Download options"
            setOnClickListener { showOptions() }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
    }

    private fun filterSegments() = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        background = AppDrawables.roundedRect(Color.rgb(232, 232, 236), dp(10).toFloat())
        setPadding(dp(2), dp(2), dp(2), dp(2))
        allMapsButton = segment("All Maps", selected = true) {
            downloadedOnly = false
            updateSegments()
            rebuild()
        }
        downloadedButton = segment("Downloaded", selected = false) {
            downloadedOnly = true
            updateSegments()
            rebuild()
        }
        addView(allMapsButton, LinearLayout.LayoutParams(0, dp(36), 1f))
        addView(downloadedButton, LinearLayout.LayoutParams(0, dp(36), 1f))
    }.also { it.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) } }

    private fun segment(label: String, selected: Boolean, onClick: () -> Unit) = TextView(context).apply {
        text = label
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(if (selected) Color.WHITE else blue)
        background = if (selected) AppDrawables.roundedRect(blue, dp(8).toFloat()) else null
        setOnClickListener { onClick() }
    }

    private fun updateSegments() {
        allMapsButton.setTextColor(if (!downloadedOnly) Color.WHITE else blue)
        allMapsButton.background = if (!downloadedOnly) AppDrawables.roundedRect(blue, dp(8).toFloat()) else null
        downloadedButton.setTextColor(if (downloadedOnly) Color.WHITE else blue)
        downloadedButton.background = if (downloadedOnly) AppDrawables.roundedRect(blue, dp(8).toFloat()) else null
    }

    private fun showOptions() {
        val busy = manager.state is WorldwideMapTransferState.Downloading || manager.state is WorldwideMapTransferState.Installing
        val labels = buildList {
            add("Check for New Maps")
            add(if (manager.wiFiOnly) "Use Wi-Fi or Mobile Data" else "Use Wi-Fi Only")
            if (busy) add("Cancel Download")
        }.toTypedArray()
        AlertDialog.Builder(context)
            .setTitle("Download Options")
            .setItems(labels) { _, which ->
                when (labels[which]) {
                    "Check for New Maps" -> manager.refreshCatalog()
                    "Use Wi-Fi or Mobile Data" -> manager.wiFiOnly = false
                    "Use Wi-Fi Only" -> manager.wiFiOnly = true
                    "Cancel Download" -> manager.cancel()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun rebuild() {
        if (!::list.isInitialized) return
        val state = manager.state
        status.text = when (state) {
            WorldwideMapTransferState.Idle -> ""
            WorldwideMapTransferState.Refreshing -> "Checking for new maps…"
            is WorldwideMapTransferState.Downloading -> "${state.status} · ${(state.progress * 100).toInt()}%"
            is WorldwideMapTransferState.Installing -> "Checking and installing · ${(state.progress * 100).toInt()}%"
            is WorldwideMapTransferState.Complete -> state.message
            is WorldwideMapTransferState.Failed -> state.message
        }
        status.visibility = if (status.text.isBlank()) View.GONE else View.VISIBLE

        val terms = search.text.toString().trim().lowercase().split(Regex("\\s+")).filter(String::isNotBlank)
        val regions = manager.regions.filter { region ->
            (!downloadedOnly || manager.isInstalled(region) || manager.hasUpdate(region)) &&
                terms.all { term -> "${region.title} ${region.group?.title.orEmpty()}".lowercase().contains(term) }
        }
        val groups = regions.groupBy { it.group ?: WorldwideMapGroup("", "Other areas", Int.MAX_VALUE) }
            .toList()
            .sortedWith(compareBy<Pair<WorldwideMapGroup, List<WorldwideMapRegion>>> { it.first.order }.thenBy { it.first.title })
        list.removeAllViews()
        if (groups.isEmpty()) {
            list.addView(body(if (downloadedOnly) "No maps downloaded" else "No maps found"))
            return
        }
        groups.forEach { (group, maps) ->
            val expanded = terms.isNotEmpty() || downloadedOnly || group.id in openGroups
            list.addView(groupHeader(group, maps.size, expanded))
            if (expanded) maps.sortedBy { it.title }.forEach { list.addView(mapRow(it, state)) }
        }
    }

    private fun groupHeader(group: WorldwideMapGroup, count: Int, expanded: Boolean): View =
        TextView(context).apply {
            text = "${if (expanded) "▼" else "▶"}  ${group.title}  ($count)"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(45, 45, 50))
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(8).toFloat())
            setPadding(dp(10), dp(11), dp(10), dp(11))
            setOnClickListener {
                if (group.id in openGroups) openGroups.remove(group.id) else openGroups.add(group.id)
                rebuild()
            }
        }

    private fun mapRow(region: WorldwideMapRegion, transfer: WorldwideMapTransferState): View {
        val installed = manager.isInstalled(region)
        val update = manager.hasUpdate(region)
        val active = when (transfer) {
            is WorldwideMapTransferState.Downloading -> transfer.regionId == region.id
            is WorldwideMapTransferState.Installing -> transfer.regionId == region.id
            else -> false
        }
        val details = when {
            active && transfer is WorldwideMapTransferState.Installing -> "Checking and installing…"
            active && transfer is WorldwideMapTransferState.Downloading -> "Downloading · ${(transfer.progress * 100).toInt()}%"
            update -> "Downloaded · update available · ${formatSize(region.bytes)} · v${region.version}"
            installed -> "Downloaded · v${region.version}"
            else -> "${formatSize(region.bytes)} · v${region.version}"
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(6), 0, dp(6))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(body(region.title).apply { setTextColor(Color.BLACK) })
                addView(body(details).apply { textSize = 12f; setTextColor(Color.rgb(99, 99, 105)) })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(Button(context).apply {
                text = when {
                    active -> "Cancel"
                    installed || update -> "Manage"
                    else -> "Download"
                }
                isEnabled = transfer !is WorldwideMapTransferState.Refreshing &&
                    (active || installed || update || transfer !is WorldwideMapTransferState.Downloading && transfer !is WorldwideMapTransferState.Installing)
                setOnClickListener {
                    when {
                        active -> manager.cancel()
                        installed || update -> showManage(region, update)
                        else -> manager.download(region)
                    }
                }
            })
        }
    }

    private fun showManage(region: WorldwideMapRegion, update: Boolean) {
        val labels = buildList {
            add("Show on Map")
            if (update) add("Download Update")
            add("Remove Download")
        }.toTypedArray()
        AlertDialog.Builder(context).setTitle(region.title).setItems(labels) { _, which ->
            when (labels[which]) {
                "Show on Map" -> if (manager.select(region)) {
                    dialog.dismiss()
                    onShowRegion(region)
                }
                "Download Update" -> manager.download(region)
                "Remove Download" -> manager.remove(region)
            }
        }.setNegativeButton("Cancel", null).show()
    }

    private fun body(value: String) = TextView(context).apply {
        text = value
        textSize = 14f
        setPadding(dp(4), dp(3), dp(4), dp(3))
    }

    private fun formatSize(bytes: Long): String = Formatter.formatShortFileSize(context, bytes)
    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
}
