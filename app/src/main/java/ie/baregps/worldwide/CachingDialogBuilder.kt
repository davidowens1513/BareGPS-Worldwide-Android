package ie.baregps.worldwide

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class CachingDialogBuilder(
    private val context: Context,
    private val dp: (Int) -> Int,
    private val blue: Int,
) {
    private val dialogTextBuilder = DialogTextBuilder(context, dp)

    fun build(
        parent: LinearLayout,
        selectedDetailLevel: CacheDetailLevel,
        cachedAreas: List<CachedOfflineArea>,
        cacheActionTitle: String,
        canCacheCurrentLayer: Boolean,
        totalCachedText: String,
        areaDetailText: (CachedOfflineArea) -> String,
        onDetailLevelSelected: (CacheDetailLevel) -> Unit,
        onSaveArea: () -> Unit,
        onFocusArea: (CachedOfflineArea) -> Unit,
        onRenameOrRetry: (CachedOfflineArea) -> Unit,
        onDeleteArea: (CachedOfflineArea) -> Unit,
        onDeleteAll: () -> Unit,
    ) {
        parent.sectionText("Save the currently visible map area for offline use. Saved areas are named, reloaded on launch, and outlined on the map. Cached map coverage is indicated by the green marker on the caching button. Caching is only available for OpenTopoMap and Satellite layers.")
        parent.heading("Cache Level")
        parent.cacheDetailSegmented(selectedDetailLevel, onDetailLevelSelected)
        parent.sectionText("Light uses fewer tiles. Deep caching uses more tiles and takes longer, but gives higher zoom detail.")
        parent.cacheSaveButton(cacheActionTitle, canCacheCurrentLayer, onSaveArea)
        parent.heading("Saved Cached Areas")
        if (cachedAreas.isEmpty()) {
            parent.sectionText("No offline areas saved yet.")
        } else {
            parent.smallHeading("Total cached: $totalCachedText")
            cachedAreas.forEach { area ->
                parent.cacheAreaRow(area, areaDetailText, onFocusArea, onRenameOrRetry, onDeleteArea)
            }
            parent.redButton("Delete All Caches", onDeleteAll)
        }
    }

    private fun LinearLayout.cacheDetailSegmented(selectedDetailLevel: CacheDetailLevel, onSelected: (CacheDetailLevel) -> Unit) {
        val levels = CacheDetailLevel.entries
        val selected = levels.indexOf(selectedDetailLevel).coerceAtLeast(0)
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = AppDrawables.roundedRect(Color.rgb(232, 232, 236), dp(16).toFloat())
            levels.forEachIndexed { index, level ->
                addView(TextView(context).apply {
                    text = level.title
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(if (index == selected) Color.WHITE else blue)
                    background = if (index == selected) AppDrawables.roundedRect(blue, dp(14).toFloat()) else null
                    setPadding(0, dp(8), 0, dp(8))
                    setOnClickListener { onSelected(level) }
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
        }
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.cacheSaveButton(title: String, enabled: Boolean, onSaveArea: () -> Unit) {
        addView(TextView(context).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(if (enabled) blue else Color.rgb(172, 172, 178), dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            isEnabled = enabled
            alpha = if (enabled) 1.0f else 0.78f
            if (enabled) setOnClickListener { onSaveArea() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.cacheAreaRow(
        area: CachedOfflineArea,
        areaDetailText: (CachedOfflineArea) -> String,
        onFocusArea: (CachedOfflineArea) -> Unit,
        onRenameOrRetry: (CachedOfflineArea) -> Unit,
        onDeleteArea: (CachedOfflineArea) -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
            isClickable = true
            setOnClickListener { onFocusArea(area) }
        }
        row.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(context).apply {
                text = area.name
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.BLACK)
            })
            addView(TextView(context).apply {
                text = areaDetailText(area)
                textSize = 13f
                setTextColor(Color.rgb(140, 140, 145))
            })
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(TextView(context).apply {
            text = if (area.status == CachedAreaStatus.Ready) "Rename" else "Retry"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (area.status == CachedAreaStatus.Downloading) Color.LTGRAY else blue)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(6), dp(8), dp(6))
            isEnabled = area.status != CachedAreaStatus.Downloading
            setOnClickListener { onRenameOrRetry(area) }
        })
        row.addView(TextView(context).apply {
            text = "Delete"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(6), 0, dp(6))
            setOnClickListener { onDeleteArea(area) }
        })
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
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
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.GRAY)
            setPadding(0, dp(8), 0, dp(4))
        })
    }

    private fun LinearLayout.sectionText(text: String) {
        dialogTextBuilder.sectionText(this, text)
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
