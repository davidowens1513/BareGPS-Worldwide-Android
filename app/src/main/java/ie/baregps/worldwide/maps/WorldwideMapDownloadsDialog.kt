package ie.baregps.worldwide.maps

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding
import ie.baregps.worldwide.AppDrawables
import ie.baregps.worldwide.PanelDialogAction
import ie.baregps.worldwide.PanelDialogActionRole
import ie.baregps.worldwide.PanelDialogHost
import ie.baregps.worldwide.R
import java.util.Locale

internal object WorldwideMapDownloadsPresentation {
    fun details(
        region: WorldwideMapRegion,
        installed: Boolean,
        update: Boolean,
        installedVersion: String?,
        transfer: WorldwideMapTransferState,
        formatSize: (Long) -> String,
    ): String {
        val active = when (transfer) {
            is WorldwideMapTransferState.Downloading -> transfer.regionId == region.id
            is WorldwideMapTransferState.Installing -> transfer.regionId == region.id
            else -> false
        }
        return when {
            active && transfer is WorldwideMapTransferState.Installing -> "Checking and installing…"
            active && transfer is WorldwideMapTransferState.Downloading -> "Downloading · ${(transfer.progress * 100).toInt()}%"
            update -> {
                val installedLine = "Downloaded · v${installedVersion ?: "unknown"}"
                "$installedLine\nUpdate available · ${formatSize(region.bytes)} · v${region.version}"
            }
            installed -> "Downloaded · v${installedVersion ?: region.version}"
            else -> "${formatSize(region.bytes)} · v${region.version}"
        }
    }
}

class WorldwideMapDownloadsDialog(
    private val context: Context,
    private val manager: WorldwideMapManager,
    private val panelDialogHost: PanelDialogHost,
    private val onShowRegion: (WorldwideMapRegion) -> Unit,
) {
    private enum class IconKind { Search, Close, Menu, ChevronDown, ChevronRight, Download, Cancel }

    private lateinit var dialog: Dialog
    private lateinit var list: LinearLayout
    private lateinit var listScroll: ScrollView
    private lateinit var status: TextView
    private lateinit var search: EditText
    private lateinit var searchClear: ImageView
    private lateinit var allMapsButton: TextView
    private lateinit var downloadedButton: TextView
    private var downloadedOnly = false
    private val blue = Color.rgb(0, 122, 255)
    private val secondaryText = Color.rgb(99, 99, 105)
    private val separator = Color.rgb(198, 198, 202)
    private val openGroups = linkedSetOf<String>()
    private val firstMapViews = mutableMapOf<String, View>()
    private val stateListener: (WorldwideMapTransferState) -> Unit = {
        if (::dialog.isInitialized && dialog.isShowing) rebuild()
    }

    fun show() {
        search = searchField()
        status = TextView(context).apply {
            textSize = 13f
            setTextColor(secondaryText)
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        listScroll = ScrollView(context).apply {
            isFillViewport = true
            addView(list, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = AppDrawables.borderRect(Color.WHITE, separator, 1f, dp(16).toFloat())
            setPadding(dp(10), dp(6), dp(10), dp(6))
            addView(header(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(searchBar(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(filterSegments(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(status, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            addView(listScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(footer(), LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        val shell = FrameLayout(context).apply {
            setPadding(dp(12), dp(10), dp(12), dp(10))
            addView(card, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        }

        dialog = Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(shell)
            setCanceledOnTouchOutside(false)
            setOnDismissListener {
                hideKeyboard()
                manager.removeListener(stateListener)
            }
        }
        manager.addListener(stateListener)
        rebuild()
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setDimAmount(0.35f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    private fun header(): View = FrameLayout(context).apply {
        minimumHeight = dp(44)
        addView(ImageView(context).apply {
            setImageResource(R.drawable.baregps_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = AppDrawables.roundedRect(Color.TRANSPARENT, dp(5).toFloat())
            foreground = AppDrawables.borderRect(Color.TRANSPARENT, separator, 1f, dp(5).toFloat())
            clipToOutline = true
        }, FrameLayout.LayoutParams(dp(24), dp(24), Gravity.START or Gravity.CENTER_VERTICAL).apply {
            leftMargin = dp(6)
        })
        addView(TextView(context).apply {
            text = "OpenBareMap Downloads"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            maxLines = 2
        }, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply {
            leftMargin = dp(48)
            rightMargin = dp(48)
        })
        addView(
            iconButton(IconKind.Menu, "Map download options") { anchor -> showOptions(anchor) },
            FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END or Gravity.CENTER_VERTICAL),
        )
    }

    private fun searchBar(): View = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(10).toFloat())
        setPadding(dp(10), 0, dp(6), 0)
        addView(ImageView(context).apply {
            setImageBitmap(iconBitmap(IconKind.Search, dp(18), secondaryText))
            contentDescription = null
        }, LinearLayout.LayoutParams(dp(22), dp(44)))
        addView(search, LinearLayout.LayoutParams(0, dp(44), 1f))
        searchClear = ImageView(context).apply {
            setImageBitmap(iconBitmap(IconKind.Close, dp(18), secondaryText))
            contentDescription = "Clear search"
            visibility = View.GONE
            setPadding(dp(3))
            setOnClickListener { search.text.clear() }
        }
        addView(searchClear, LinearLayout.LayoutParams(dp(34), dp(44)))
    }

    private fun searchField(): EditText = EditText(context).apply {
        hint = "Search maps or groups"
        isSingleLine = true
        textSize = 15f
        setTextColor(Color.BLACK)
        setHintTextColor(Color.rgb(118, 118, 124))
        background = null
        setPadding(dp(6), 0, dp(6), 0)
        imeOptions = EditorInfo.IME_ACTION_DONE
        setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard()
                clearFocus()
                true
            } else {
                false
            }
        }
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (::searchClear.isInitialized) searchClear.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                rebuild()
                if (::listScroll.isInitialized) listScroll.scrollTo(0, 0)
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun filterSegments(): View = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        background = AppDrawables.roundedRect(Color.rgb(232, 232, 236), dp(9).toFloat())
        setPadding(dp(2))
        allMapsButton = segment("All Maps", selected = true) {
            downloadedOnly = false
            updateSegments()
            rebuild()
            listScroll.scrollTo(0, 0)
            hideKeyboard()
        }
        downloadedButton = segment("Downloaded", selected = false) {
            downloadedOnly = true
            updateSegments()
            rebuild()
            listScroll.scrollTo(0, 0)
            hideKeyboard()
        }
        addView(allMapsButton, LinearLayout.LayoutParams(0, dp(34), 1f))
        addView(downloadedButton, LinearLayout.LayoutParams(0, dp(34), 1f))
    }

    private fun segment(label: String, selected: Boolean, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(if (selected) Color.BLACK else Color.rgb(72, 72, 78))
            background = if (selected) AppDrawables.borderRect(Color.WHITE, separator, 1f, dp(7).toFloat()) else null
            setOnClickListener { onClick() }
        }

    private fun updateSegments() {
        updateSegment(allMapsButton, selected = !downloadedOnly)
        updateSegment(downloadedButton, selected = downloadedOnly)
    }

    private fun updateSegment(view: TextView, selected: Boolean) {
        view.setTextColor(if (selected) Color.BLACK else Color.rgb(72, 72, 78))
        view.background = if (selected) AppDrawables.borderRect(Color.WHITE, separator, 1f, dp(7).toFloat()) else null
    }

    private fun footer(): View = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        addView(TextView(context).apply {
            val full = "View full map coverage on OpenBareMap.com"
            val link = "OpenBareMap.com"
            text = SpannableString(full).apply {
                val start = full.indexOf(link)
                setSpan(ForegroundColorSpan(blue), start, start + link.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(StyleSpan(Typeface.BOLD), start, start + link.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            textSize = 13f
            setTextColor(secondaryText)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(12), dp(8), dp(10))
            setOnClickListener {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openbaremap.com/maps/"))) }
            }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        addView(TextView(context).apply {
            text = "Done"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            minWidth = dp(64)
            setPadding(dp(12), dp(10), dp(12), dp(12))
            setOnClickListener { dialog.dismiss() }
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(44)))
    }

    private fun showOptions(anchor: View) {
        val state = manager.state
        val busy = state is WorldwideMapTransferState.Downloading || state is WorldwideMapTransferState.Installing
        val refreshing = state is WorldwideMapTransferState.Refreshing
        PopupMenu(context, anchor).apply {
            menu.add(0, MENU_REFRESH, 0, if (refreshing) "Checking Map List…" else "Check for New Maps").apply {
                isEnabled = !busy && !refreshing
            }
            val connection = menu.addSubMenu("Download connection")
            connection.setGroupCheckable(MENU_CONNECTION_GROUP, true, true)
            connection.add(MENU_CONNECTION_GROUP, MENU_WIFI_ONLY, 0, "Wi-Fi Only").apply {
                isCheckable = true
                isChecked = manager.wiFiOnly
                isEnabled = !busy
            }
            connection.add(MENU_CONNECTION_GROUP, MENU_WIFI_OR_MOBILE, 1, "Wi-Fi or Mobile Data").apply {
                isCheckable = true
                isChecked = !manager.wiFiOnly
                isEnabled = !busy
            }
            if (busy) menu.add(0, MENU_CANCEL, 2, "Cancel Download")
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_REFRESH -> manager.refreshCatalog()
                    MENU_WIFI_ONLY -> manager.wiFiOnly = true
                    MENU_WIFI_OR_MOBILE -> manager.wiFiOnly = false
                    MENU_CANCEL -> manager.cancel()
                    else -> return@setOnMenuItemClickListener false
                }
                rebuild()
                true
            }
            show()
        }
    }

    private fun rebuild() {
        if (!::list.isInitialized || !::search.isInitialized) return
        val state = manager.state
        status.text = when (state) {
            WorldwideMapTransferState.Idle -> ""
            WorldwideMapTransferState.Refreshing -> "Checking Map List…"
            is WorldwideMapTransferState.Downloading -> "${state.status} · ${(state.progress * 100).toInt()}%"
            is WorldwideMapTransferState.Installing -> "Checking and installing · ${(state.progress * 100).toInt()}%"
            is WorldwideMapTransferState.Complete -> state.message
            is WorldwideMapTransferState.Failed -> state.message
        }
        status.visibility = if (status.text.isBlank()) View.GONE else View.VISIBLE

        val terms = search.text.toString().trim().lowercase(Locale.getDefault())
            .split(Regex("\\s+")).filter(String::isNotBlank)
        val regions = manager.regions.filter { region ->
            (!downloadedOnly || manager.isInstalled(region) || manager.hasUpdate(region)) &&
                terms.all { term ->
                    "${region.catalogueSearchText} ${region.group?.title.orEmpty()}".lowercase(Locale.getDefault()).contains(term)
                }
        }
        val groups = regions.groupBy { it.group ?: WorldwideMapGroup("", "Other areas", Int.MAX_VALUE) }
            .toList()
            .sortedWith(compareBy<Pair<WorldwideMapGroup, List<WorldwideMapRegion>>> { it.first.order }.thenBy { it.first.title })

        list.removeAllViews()
        firstMapViews.clear()
        if (groups.isEmpty()) {
            list.addView(body(if (downloadedOnly) "No maps downloaded" else "No maps found").apply {
                gravity = Gravity.CENTER
                setTextColor(secondaryText)
                setPadding(dp(12), dp(30), dp(12), dp(30))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            return
        }
        groups.forEach { (group, maps) ->
            val expanded = terms.isNotEmpty() || downloadedOnly || group.id in openGroups
            list.addView(groupHeader(group, expanded, canToggle = terms.isEmpty() && !downloadedOnly))
            if (expanded) {
                maps.sortedBy { it.displayTitle }.forEachIndexed { index, region ->
                    val row = mapRow(region, state)
                    if (index == 0) firstMapViews[group.id] = row
                    list.addView(row)
                    list.addView(separatorView())
                }
            }
        }
    }

    private fun groupHeader(group: WorldwideMapGroup, expanded: Boolean, canToggle: Boolean): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = AppDrawables.roundedRect(Color.rgb(242, 242, 247), dp(4).toFloat())
            minimumHeight = dp(44)
            setPadding(dp(14), 0, dp(12), 0)
            addView(TextView(context).apply {
                text = group.title
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(45, 45, 50))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(ImageView(context).apply {
                setImageBitmap(iconBitmap(if (expanded) IconKind.ChevronDown else IconKind.ChevronRight, dp(16), secondaryText))
                visibility = if (canToggle) View.VISIBLE else View.INVISIBLE
            }, LinearLayout.LayoutParams(dp(24), dp(44)))
            if (canToggle) {
                isClickable = true
                contentDescription = "${group.title}, ${if (expanded) "Expanded" else "Collapsed"}"
                setOnClickListener {
                    val opening = group.id !in openGroups
                    if (opening) openGroups.add(group.id) else openGroups.remove(group.id)
                    rebuild()
                    if (opening) listScroll.post { scrollFirstMapIntoView(group.id) }
                }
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
        val details = WorldwideMapDownloadsPresentation.details(
            region = region,
            installed = installed,
            update = update,
            installedVersion = manager.installedVersion(region),
            transfer = transfer,
            formatSize = ::formatSize,
        )
        val actionKind = when {
            active -> IconKind.Cancel
            installed || update -> IconKind.Menu
            else -> IconKind.Download
        }
        val actionDescription = when {
            active -> "Cancel download for ${region.displayTitle}"
            installed || update -> "Manage ${region.displayTitle}"
            else -> "Download ${region.displayTitle}"
        }
        val enabled = transfer !is WorldwideMapTransferState.Refreshing &&
            (active || installed || update || transfer !is WorldwideMapTransferState.Downloading && transfer !is WorldwideMapTransferState.Installing)

        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(72)
            setPadding(dp(18), dp(4), 0, dp(4))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(body(region.displayTitle).apply {
                    textSize = 15f
                    setTextColor(Color.BLACK)
                })
                region.catalogueContext?.let { contextLine ->
                    addView(body(contextLine).apply {
                        textSize = 12f
                        setTextColor(secondaryText)
                        maxLines = 2
                    })
                }
                addView(body(details).apply {
                    textSize = 12f
                    setTextColor(secondaryText)
                    maxLines = 2
                })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(iconButton(actionKind, actionDescription) {
                when {
                    active -> manager.cancel()
                    installed || update -> showManage(region, update)
                    else -> manager.download(region)
                }
            }.apply {
                isEnabled = enabled
                alpha = if (enabled) 1f else 0.4f
            }, LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                leftMargin = dp(6)
                rightMargin = dp(2)
            })
        }
    }

    private fun showManage(region: WorldwideMapRegion, update: Boolean) {
        val actions = buildList {
            add(PanelDialogAction("Show on Map") {
                if (manager.select(region)) {
                    dialog.dismiss()
                    onShowRegion(region)
                }
            })
            if (update) add(PanelDialogAction("Download Update") { manager.download(region) })
            add(PanelDialogAction("Delete Download", PanelDialogActionRole.Destructive) {
                showDeleteConfirmation(region)
            })
            add(PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {})
        }
        panelDialogHost.showActionDialog(
            title = region.displayTitle,
            message = "Show this region on the map, or manage its download. Downloaded maps switch automatically as you pan.",
            actions = actions,
        )
    }

    private fun showDeleteConfirmation(region: WorldwideMapRegion) {
        panelDialogHost.showActionDialog(
            title = "Delete Download?",
            message = "Remove the downloaded ${region.displayTitle} map from this device?",
            actions = listOf(
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) { manager.remove(region) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun iconButton(kind: IconKind, description: String, onClick: (View) -> Unit): ImageView =
        ImageView(context).apply {
            setImageBitmap(iconBitmap(kind, dp(20), blue))
            scaleType = ImageView.ScaleType.CENTER
            background = AppDrawables.borderRect(Color.rgb(242, 242, 247), separator, 1f, dp(8).toFloat())
            setPadding(dp(10))
            contentDescription = description
            setOnClickListener { onClick(this) }
        }

    private fun separatorView(): View = View(context).apply {
        setBackgroundColor(Color.rgb(229, 229, 234))
    }.also {
        it.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)).apply {
            leftMargin = dp(18)
        }
    }

    private fun scrollFirstMapIntoView(groupId: String) {
        val target = firstMapViews[groupId] ?: return
        val visibleBottom = listScroll.scrollY + listScroll.height
        if (target.bottom <= visibleBottom) return
        val destination = (target.top - listScroll.height / 2).coerceAtLeast(0)
        listScroll.smoothScrollTo(0, destination)
    }

    private fun body(value: String): TextView = TextView(context).apply {
        text = value
        textSize = 14f
        setPadding(dp(4), dp(2), dp(4), dp(2))
    }

    private fun hideKeyboard() {
        val token = if (::search.isInitialized) search.windowToken else null
        (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(token, 0)
    }

    private fun formatSize(bytes: Long): String = android.text.format.Formatter.formatShortFileSize(context, bytes)

    private fun iconBitmap(kind: IconKind, size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = size.toFloat()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = w * 0.10f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        when (kind) {
            IconKind.Search -> {
                canvas.drawCircle(w * 0.43f, w * 0.42f, w * 0.25f, paint)
                canvas.drawLine(w * 0.61f, w * 0.61f, w * 0.82f, w * 0.82f, paint)
            }
            IconKind.Close -> {
                canvas.drawCircle(w / 2f, w / 2f, w * 0.40f, paint)
                canvas.drawLine(w * 0.36f, w * 0.36f, w * 0.64f, w * 0.64f, paint)
                canvas.drawLine(w * 0.64f, w * 0.36f, w * 0.36f, w * 0.64f, paint)
            }
            IconKind.Menu -> {
                paint.style = Paint.Style.FILL
                listOf(0.28f, 0.50f, 0.72f).forEach { x -> canvas.drawCircle(w * x, w / 2f, w * 0.075f, paint) }
            }
            IconKind.ChevronDown, IconKind.ChevronRight -> {
                val path = Path()
                if (kind == IconKind.ChevronDown) {
                    path.moveTo(w * 0.25f, w * 0.38f)
                    path.lineTo(w * 0.50f, w * 0.63f)
                    path.lineTo(w * 0.75f, w * 0.38f)
                } else {
                    path.moveTo(w * 0.38f, w * 0.25f)
                    path.lineTo(w * 0.63f, w * 0.50f)
                    path.lineTo(w * 0.38f, w * 0.75f)
                }
                canvas.drawPath(path, paint)
            }
            IconKind.Download -> {
                canvas.drawLine(w * 0.50f, w * 0.14f, w * 0.50f, w * 0.63f, paint)
                canvas.drawLine(w * 0.28f, w * 0.44f, w * 0.50f, w * 0.66f, paint)
                canvas.drawLine(w * 0.72f, w * 0.44f, w * 0.50f, w * 0.66f, paint)
                canvas.drawRoundRect(RectF(w * 0.20f, w * 0.75f, w * 0.80f, w * 0.87f), w * 0.03f, w * 0.03f, paint)
            }
            IconKind.Cancel -> {
                canvas.drawCircle(w / 2f, w / 2f, w * 0.38f, paint)
                canvas.drawLine(w * 0.34f, w * 0.34f, w * 0.66f, w * 0.66f, paint)
                canvas.drawLine(w * 0.66f, w * 0.34f, w * 0.34f, w * 0.66f, paint)
            }
        }
        return bitmap
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    private companion object {
        const val MENU_REFRESH = 1
        const val MENU_WIFI_ONLY = 2
        const val MENU_WIFI_OR_MOBILE = 3
        const val MENU_CANCEL = 4
        const val MENU_CONNECTION_GROUP = 10
    }
}
