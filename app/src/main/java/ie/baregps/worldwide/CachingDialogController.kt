package ie.baregps.worldwide

import android.app.AlertDialog

class CachingDialogController(
    private val panelDialogHost: PanelDialogHost,
    private val cachingDialogBuilder: CachingDialogBuilder,
    private val selectedDetailLevel: () -> CacheDetailLevel,
    private val cachedAreas: () -> List<CachedOfflineArea>,
    private val selectedLayerName: () -> String,
    private val hasActiveDownload: () -> Boolean,
    private val totalCachedText: () -> String,
    private val areaDetailText: (CachedOfflineArea) -> String,
    private val onDetailLevelSelected: (CacheDetailLevel) -> Unit,
    private val onSaveArea: () -> Unit,
    private val onFocusArea: (CachedOfflineArea) -> Unit,
    private val onRenameOrRetry: (CachedOfflineArea) -> Unit,
    private val onDeleteArea: (CachedOfflineArea) -> Unit,
    private val onDeleteAll: () -> Unit,
) {
    private var dialog: AlertDialog? = null

    fun show(onShown: (AlertDialog) -> Unit) {
        dialog?.takeIf { it.isShowing }?.dismiss()
        dialog = panelDialogHost.showPanelDialog(title = "Caching") {
            val layerName = selectedLayerName()
            val isDownloading = hasActiveDownload()
            cachingDialogBuilder.build(
                parent = this,
                selectedDetailLevel = selectedDetailLevel(),
                cachedAreas = cachedAreas(),
                cacheActionTitle = CacheDisplay.actionTitle(layerName, isDownloading),
                totalCachedText = totalCachedText(),
                areaDetailText = areaDetailText,
                onDetailLevelSelected = onDetailLevelSelected,
                onSaveArea = {
                    dialog?.dismiss()
                    onSaveArea()
                },
                onFocusArea = { area ->
                    dialog?.dismiss()
                    onFocusArea(area)
                },
                onRenameOrRetry = onRenameOrRetry,
                onDeleteArea = onDeleteArea,
                onDeleteAll = onDeleteAll,
            )
        }.also { shownDialog ->
            onShown(shownDialog)
            shownDialog.setOnDismissListener {
                if (dialog === shownDialog) dialog = null
            }
        }
    }

    fun refreshIfOpen(onShown: (AlertDialog) -> Unit) {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
            show(onShown)
        }
    }
}
