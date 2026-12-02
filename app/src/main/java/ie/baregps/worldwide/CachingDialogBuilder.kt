package ie.baregps.worldwide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.widget.ImageView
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
        parent.cacheSaveButton(cacheActionTitle, onSaveArea)
        parent.heading("Saved Cached Areas")
        if (cachedAreas.isEmpty()) {
            parent.sectionText("No offline areas saved yet.")
        } else {
            parent.smallHeading("Total cached: $totalCachedText")
            cachedAreas.forEach { area ->
                parent.cacheAreaRow(area, areaDetailText, onFocusArea, onRenameOrRetry, onDeleteArea)
            }
            parent.plainRedButton("Delete All Caches", onDeleteAll)
        }
    }

    private fun LinearLayout.cacheDetailSegmented(selectedDetailLevel: CacheDetailLevel, onSelected: (CacheDetailLevel) -> Unit) {
        val levels = CacheDetailLevel.entries
        val selected = levels.indexOf(selectedDetailLevel).coerceAtLeast(0)
        val buttons = mutableListOf<TextView>()
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = AppDrawables.roundedRect(Color.rgb(232, 232, 236), dp(16).toFloat())
            levels.forEachIndexed { index, level ->
                val button = TextView(context).apply {
                    text = level.title
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(if (index == selected) Color.WHITE else blue)
                    background = if (index == selected) AppDrawables.roundedRect(blue, dp(14).toFloat()) else null
                    setPadding(0, dp(8), 0, dp(8))
                    setOnClickListener {
                        buttons.forEachIndexed { buttonIndex, segment ->
                            val isSelected = buttonIndex == index
                            segment.setTextColor(if (isSelected) Color.WHITE else blue)
                            segment.background = if (isSelected) AppDrawables.roundedRect(blue, dp(14).toFloat()) else null
                        }
                        onSelected(level)
                    }
                }
                buttons += button
                addView(button, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
        }
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    private fun LinearLayout.cacheSaveButton(title: String, onSaveArea: () -> Unit) {
        addView(TextView(context).apply {
            text = title
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = AppDrawables.roundedRect(blue, dp(14).toFloat())
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener { onSaveArea() }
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
                typeface = Typeface.DEFAULT
                setTextColor(Color.BLACK)
                maxLines = 1
            })
            addView(TextView(context).apply {
                text = areaDetailText(area)
                textSize = 13f
                setTextColor(Color.rgb(140, 140, 145))
                maxLines = 2
            })
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val primaryIcon = if (area.status == CachedAreaStatus.Ready) CacheRowIcon.Rename else CacheRowIcon.Retry
        row.addView(cacheIconButton(
            icon = primaryIcon,
            description = if (area.status == CachedAreaStatus.Ready) "Rename ${area.name}" else "Retry ${area.name}",
            color = if (area.status == CachedAreaStatus.Downloading) Color.rgb(199, 199, 204) else blue,
            isEnabled = area.status != CachedAreaStatus.Downloading
        ) { onRenameOrRetry(area) })
        row.addView(cacheIconButton(
            icon = CacheRowIcon.Delete,
            description = "Delete ${area.name}",
            color = Color.rgb(218, 55, 48),
            isEnabled = true,
        ) { onDeleteArea(area) })
        addView(row, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        addView(android.view.View(context).apply {
            setBackgroundColor(Color.rgb(229, 229, 234))
        }, LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
    }

    private fun cacheIconButton(
        icon: CacheRowIcon,
        description: String,
        color: Int,
        isEnabled: Boolean,
        onClick: () -> Unit,
    ): ImageView = ImageView(context).apply {
        setImageBitmap(cacheIconBitmap(icon, dp(18), color))
        contentDescription = description
        setPadding(dp(5), dp(5), dp(5), dp(5))
        this.isEnabled = isEnabled
        isClickable = isEnabled
        isFocusable = true
        alpha = if (isEnabled) 1f else 0.65f
        if (isEnabled) setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply { leftMargin = dp(6) }
    }

    private fun cacheIconBitmap(icon: CacheRowIcon, size: Int, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = size * 0.10f
        }
        val w = size.toFloat()
        when (icon) {
            CacheRowIcon.Rename -> {
                canvas.drawLine(w * 0.24f, w * 0.76f, w * 0.70f, w * 0.30f, paint)
                canvas.drawLine(w * 0.62f, w * 0.22f, w * 0.78f, w * 0.38f, paint)
                val tip = Path().apply {
                    moveTo(w * 0.20f, w * 0.80f)
                    lineTo(w * 0.29f, w * 0.57f)
                    lineTo(w * 0.43f, w * 0.71f)
                    close()
                }
                canvas.drawPath(tip, paint)
            }
            CacheRowIcon.Retry -> {
                val arc = RectF(w * 0.20f, w * 0.20f, w * 0.80f, w * 0.80f)
                canvas.drawArc(arc, -60f, 285f, false, paint)
                val arrow = Path().apply {
                    moveTo(w * 0.68f, w * 0.16f)
                    lineTo(w * 0.82f, w * 0.24f)
                    lineTo(w * 0.75f, w * 0.39f)
                }
                canvas.drawPath(arrow, paint)
            }
            CacheRowIcon.Delete -> {
                canvas.drawRoundRect(RectF(w * 0.29f, w * 0.34f, w * 0.71f, w * 0.82f), w * 0.04f, w * 0.04f, paint)
                canvas.drawLine(w * 0.22f, w * 0.27f, w * 0.78f, w * 0.27f, paint)
                canvas.drawLine(w * 0.40f, w * 0.19f, w * 0.60f, w * 0.19f, paint)
                canvas.drawLine(w * 0.42f, w * 0.44f, w * 0.42f, w * 0.72f, paint)
                canvas.drawLine(w * 0.58f, w * 0.44f, w * 0.58f, w * 0.72f, paint)
            }
        }
        return bitmap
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

    private fun LinearLayout.plainRedButton(text: String, onClick: () -> Unit) {
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(218, 55, 48))
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(12))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }
}

private enum class CacheRowIcon {
    Rename,
    Retry,
    Delete,
}
