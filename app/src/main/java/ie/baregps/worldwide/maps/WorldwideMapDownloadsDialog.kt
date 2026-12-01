package ie.baregps.worldwide.maps

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.TextWatcher
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class WorldwideMapDownloadsDialog(
    private val context: Context,
    private val manager: WorldwideMapManager,
    private val onShowRegion: (WorldwideMapRegion) -> Unit,
) {
    private lateinit var dialog: AlertDialog
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private lateinit var search: EditText
    private lateinit var downloadedOnly: CheckBox
    private lateinit var wiFiOnly: CheckBox
    private lateinit var refreshButton: Button
    private val openGroups = linkedSetOf<String>()
    private val stateListener: (WorldwideMapTransferState) -> Unit = {
        if (::dialog.isInitialized && dialog.isShowing) rebuild()
    }

    fun show() {
        search = EditText(context).apply {
            hint = "Search maps or groups"
            isSingleLine = true
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = rebuild()
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        downloadedOnly = CheckBox(context).apply {
            text = "Downloaded"
            setOnCheckedChangeListener { _, _ -> rebuild() }
        }
        wiFiOnly = CheckBox(context).apply {
            text = "Wi-Fi only"
            isChecked = manager.wiFiOnly
            setOnCheckedChangeListener { _, checked -> manager.wiFiOnly = checked }
        }
        status = TextView(context).apply {
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(dp(8), dp(4), dp(8), dp(6))
        }
        refreshButton = Button(context).apply {
            text = "Check for New Maps"
            setOnClickListener { manager.refreshCatalog() }
        }
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val filters = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(downloadedOnly, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(wiFiOnly)
        }
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(4), dp(12), 0)
            addView(search, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(filters, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(refreshButton, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(status, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(ScrollView(context).apply { addView(list) }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        }
        dialog = AlertDialog.Builder(context)
            .setTitle("OpenBareMap Downloads")
            .setView(content)
            .setPositiveButton("Done", null)
            .create()
        dialog.setOnDismissListener { manager.removeListener(stateListener) }
        dialog.setOnShowListener {
            dialog.window?.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        manager.addListener(stateListener)
        rebuild()
        dialog.show()
    }

    private fun rebuild() {
        if (!::list.isInitialized) return
        val state = manager.state
        wiFiOnly.isEnabled = state !is WorldwideMapTransferState.Downloading && state !is WorldwideMapTransferState.Installing
        refreshButton.isEnabled = state !is WorldwideMapTransferState.Downloading && state !is WorldwideMapTransferState.Installing && state !is WorldwideMapTransferState.Refreshing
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
            (!downloadedOnly.isChecked || manager.isInstalled(region) || manager.hasUpdate(region)) &&
                terms.all { term -> "${region.title} ${region.group?.title.orEmpty()}".lowercase().contains(term) }
        }
        val groups = regions.groupBy { it.group ?: WorldwideMapGroup("", "Other areas", Int.MAX_VALUE) }
            .toList()
            .sortedWith(compareBy<Pair<WorldwideMapGroup, List<WorldwideMapRegion>>> { it.first.order }.thenBy { it.first.title })
        list.removeAllViews()
        if (groups.isEmpty()) {
            list.addView(body(if (downloadedOnly.isChecked) "No maps downloaded" else "No maps found"))
            return
        }
        groups.forEach { (group, maps) ->
            val expanded = terms.isNotEmpty() || downloadedOnly.isChecked || group.id in openGroups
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
            setBackgroundColor(Color.rgb(238, 238, 242))
            setPadding(dp(10), dp(12), dp(10), dp(12))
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
            setPadding(dp(24), dp(7), dp(4), dp(7))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(body(region.title).apply { setTextColor(Color.BLACK) })
                addView(body(details).apply { textSize = 12f; setTextColor(Color.DKGRAY) })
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
