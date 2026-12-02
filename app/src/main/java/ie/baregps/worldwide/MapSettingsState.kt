package ie.baregps.worldwide

class MapSettingsState {
    var selectedLayerName: String = "OpenBareMap"
    var selectedOrientationMode: MapOrientationMode = MapOrientationMode.NorthUp
    var isInteractionLocked: Boolean = false
    var showsSnailTrail: Boolean = true
    var showsIrishGrid: Boolean = true
    var gridOpacity: GridOpacity = GridOpacity.SemiTransparent
    var visibleOpenBareMapDetails: Set<OpenBareMapDetail> = OpenBareMapDetail.defaultVisible

    fun load(preferences: AppPreferences, layerNameSanitizer: (String) -> String) {
        selectedLayerName = layerNameSanitizer(preferences.loadSelectedLayerName())
        selectedOrientationMode = preferences.loadMapOrientationMode()
        isInteractionLocked = preferences.loadMapInteractionLocked()
        showsSnailTrail = preferences.loadShowsSnailTrail()
        showsIrishGrid = preferences.loadShowsIrishGrid()
        gridOpacity = preferences.loadGridOpacity()
        visibleOpenBareMapDetails = preferences.loadVisibleOpenBareMapDetails()
    }
}
