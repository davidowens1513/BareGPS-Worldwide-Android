package ie.baregps.worldwide

class MapSettingsState {
    var selectedLayerName: String = "OpenBareMap"
    var selectedOrientationMode: MapOrientationMode = MapOrientationMode.NorthUp
    var compassDamping: Float = CompassDamping.DEFAULT
    var isInteractionLocked: Boolean = false
    var showsSnailTrail: Boolean = false
    var showsIrishGrid: Boolean = true
    var gridOpacity: GridOpacity = GridOpacity.SemiTransparent
    var visibleOpenBareMapDetails: Set<OpenBareMapDetail> = OpenBareMapDetail.defaultVisible

    fun load(preferences: AppPreferences, layerNameSanitizer: (String) -> String) {
        selectedLayerName = layerNameSanitizer(preferences.loadSelectedLayerName())
        selectedOrientationMode = preferences.loadMapOrientationMode()
        compassDamping = preferences.loadCompassDamping()
        isInteractionLocked = preferences.loadMapInteractionLocked()
        showsSnailTrail = preferences.loadShowsSnailTrail()
        showsIrishGrid = preferences.loadShowsIrishGrid()
        gridOpacity = preferences.loadGridOpacity()
        visibleOpenBareMapDetails = preferences.loadVisibleOpenBareMapDetails()
    }
}
