package ie.baregps.worldwide

import android.Manifest
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import ie.baregps.worldwide.data.BareGpsData
import ie.baregps.worldwide.data.BareGpsRepository
import ie.baregps.worldwide.data.Peak
import ie.baregps.worldwide.data.StartPlace
import ie.baregps.worldwide.data.StartPlaceProvider
import ie.baregps.worldwide.core.bearingDegrees as coreBearingDegrees
import ie.baregps.worldwide.core.GeoPoint
import ie.baregps.worldwide.core.GridCoordinateFormatter
import ie.baregps.worldwide.core.GridCoordinateSystem
import ie.baregps.worldwide.maps.WorldwideMapDownloadsDialog
import ie.baregps.worldwide.maps.WorldwideMapManager
import ie.baregps.worldwide.maps.WorldwideMapRegion
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private companion object {
        private const val TRAIL_MAXIMUM_HORIZONTAL_ACCURACY_METERS = RecordingLocationPolicy.MAXIMUM_HORIZONTAL_ACCURACY_METERS
        private const val TRAIL_MAXIMUM_VERTICAL_ACCURACY_METERS = RecordingLocationPolicy.MAXIMUM_VERTICAL_ACCURACY_METERS
        private const val TRAIL_MINIMUM_ASCENT_INCREMENT_METERS = RecordingLocationPolicy.MINIMUM_ASCENT_INCREMENT_METERS
        private const val TRAIL_ELEVATION_SMOOTHING_WINDOW = RecordingLocationPolicy.ELEVATION_SMOOTHING_WINDOW
        private val SETTINGS_START_PROVIDERS = listOf(
            StartPlaceProvider.MountainViews,
            StartPlaceProvider.SportIreland,
            StartPlaceProvider.Coillte,
            StartPlaceProvider.Outscape,
        )
    }

    private lateinit var mapView: MapView
    private lateinit var rootContainer: FrameLayout
    private var map: MapLibreMap? = null
    private lateinit var data: BareGpsData
    private val mapCoverageExecutor = Executors.newSingleThreadExecutor()
    private val mapCoverageHandler = Handler(Looper.getMainLooper())
    private var mapCoverageGeneration = 0
    private var mapStyleRequestGeneration = 0
    @Volatile private var mapCentreForStyle: GeoPoint? = null
    private val assetCache by lazy { AssetCache(this) }
    private val worldwideMapManager by lazy { WorldwideMapManager(this) }
    private val offlineCacheStore by lazy { OfflineCacheStore(filesDir, appPreferences) }
    private val mapStyleResolver by lazy {
        MapStyleResolver(
            cacheDir = cacheDir,
            assetCache = assetCache,
            rasterTileCacheDirectory = offlineCacheStore::rasterTileCacheDirectory,
            selectedLayerName = { mapSettings.selectedLayerName },
            showsTownlands = { mapSettings.showsTownlands },
            downloadedOpenBareMapDirectory = {
                val target = mapCentreForStyle
                if (target == null) worldwideMapManager.activePackageDirectory()
                else worldwideMapManager.packageDirectoryCovering(target.latitude, target.longitude)
            },
        )
    }
    private val mapWorkflowController: MapWorkflowController by lazy {
        MapWorkflowController(
            map = { map },
            resolveStyleUri = ::resolveMapStyleUri,
            selectedLayerName = { mapSettings.selectedLayerName },
            showsIrishGrid = { mapSettings.showsIrishGrid },
            maximumUsableZoom = { maximumUsableZoom },
            applyMapGestureLock = ::applyMapGestureLock,
            resetAttributionLabel = ::resetAttributionLabel,
            updateCacheRailButtonState = ::updateCacheRailButtonState,
            refreshMapOverlaysAfterStyleLoad = ::refreshMapOverlaysAfterStyleLoad,
            refreshOfflineRegionInventory = ::refreshOfflineRegionInventory,
            startSnailTrailUpdatesIfAllowed = ::startSnailTrailUpdatesIfAllowed,
            updateCurrentGridRefOverlay = ::updateCurrentGridRefOverlay,
            updateZoomSliderFromMap = ::updateZoomSliderFromMap,
            handleMarkerClick = ::handleMarkerClick,
            handleMapClick = ::handleMapClick,
            showMapPointActions = ::showMapPointActions,
            handleMapCameraIdle = ::handleMapCameraIdle,
            initialCameraTarget = {
                worldwideMapManager.activeRegion?.openingView()?.let { LatLng(it.latitude, it.longitude) }
            },
            initialCameraZoom = {
                worldwideMapManager.activeRegion?.openingView()?.zoom ?: 12.0
            },
        )
    }
    private val mapOverlayRefreshController: MapOverlayRefreshController by lazy {
        MapOverlayRefreshController(
            map = { map },
            applyIrishGridVisibility = ::applyIrishGridVisibility,
            applyOpenBareMapDetailVisibility = ::applyOpenBareMapDetailVisibility,
            addPeakMarkers = ::addPeakMarkers,
            addStartMarkers = ::addStartMarkers,
            reloadSavedWaypointMarkers = ::reloadSavedWaypointMarkers,
            refreshCachedAreaBorders = ::refreshCachedAreaBorders,
            refreshBreadcrumbTrailOverlay = ::refreshBreadcrumbTrailOverlay,
            refreshRecordingTrailOverlay = ::refreshRecordingTrailOverlay,
            refreshCurrentLocationMarker = ::refreshCurrentLocationMarker,
            redrawSelectedTrail = { calloutWorkflowController.redrawSelectedTrail() },
            redrawImportedGpx = { mapLibreMap ->
                importedGpxMapController.redraw(
                    map = mapLibreMap,
                    waypointMarkerColor = markerColor("waypoints"),
                    importedTrackColor = markerColor("importedTrack"),
                )
            },
            updateGoToOverlay = ::updateGoToOverlay,
            dismissActiveCallout = { calloutWorkflowController.dismiss() },
            redrawImportedGpxWithCurrentColors = importedGpxWorkflowController::redrawWithCurrentColors,
        )
    }
    private val panelDialogHost by lazy { PanelDialogHost(this, blue, ::dp) }
    private val permissionCoordinator: PermissionPromptCoordinator by lazy {
        PermissionPromptCoordinator(
            context = this,
            panelDialogHost = panelDialogHost,
            launchLocationPermission = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
            launchNotificationPermission = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
            onDefaultLocationGranted = { recenterOnCurrentLocation() },
            onLocationPermissionGranted = { startSnailTrailUpdatesIfAllowed() },
        )
    }
    private val batteryOptimizationPromptCoordinator: BatteryOptimizationPromptCoordinator by lazy {
        BatteryOptimizationPromptCoordinator(
            context = this,
            panelDialogHost = panelDialogHost,
            launchBatterySettings = batteryOptimizationSettingsLauncher::launch,
        )
    }
    private lateinit var currentGridRefLabel: TextView
    private var filterDialogCountLabel: TextView? = null
    private var filterDialogShareLabel: TextView? = null
    private lateinit var focusCrosshairView: View
    private var latestPanelDialog: AlertDialog? = null
    private lateinit var selectedTrailPill: MapOverlayPillViews
    private lateinit var goToPointPill: GoToPointPillViews
    private var hiddenGoToPointPillKey: String? = null
    private var recenterWhenGpsFixArrives = false
    private var importsWaypointCollection = false
    private lateinit var attributionLabel: TextView
    private val markerLayerController = MapMarkerLayerController()
    private val polylineLayerController = MapPolylineLayerController()
    private val currentLocationMarkerController = CurrentLocationMarkerController()
    private val mapOrientationController = MapOrientationController()
    private val mapStatusOverlayController = MapStatusOverlayController()
    private val savedWaypointActionCoordinator by lazy {
        SavedWaypointActionCoordinator(
            dismissWaypointsDialog = ::dismissWaypointsDialog,
            dismissGpxHandlingDialog = ::dismissGpxHandlingDialog,
        )
    }
    private val recordingActionFactory by lazy {
        RecordingActionFactory(
            primaryColor = blue,
            destructiveColor = Color.rgb(218, 55, 48),
            onStart = ::beginTrailRecording,
            onStop = ::stopTrailRecording,
            onSave = ::saveCurrentRecording,
            onDiscard = ::confirmDiscardTrailRecording,
            onRecordingUiChanged = ::updateRecordingUi,
        )
    }
    private val markerBitmapFactory by lazy { MarkerBitmapFactory(::dp, ::dp, blue, selectionHaloYellow) }
    private val currentLocationOverlayController by lazy {
        CurrentLocationOverlayController(
            context = this,
            markerBitmapFactory = markerBitmapFactory,
            currentLocationMarkerController = currentLocationMarkerController,
        )
    }
    private val currentLocationRecenterController by lazy {
        CurrentLocationRecenterController(
            permissionCoordinator = permissionCoordinator,
            latestFreshLocation = ::latestFreshLocation,
            latestKnownLocation = { latestKnownLocation },
            onLocation = ::recenterOnLocation,
            showNoFix = ::showNoCurrentLocationFixDialog,
        )
    }
    private val locationTrailWorkflowController: LocationTrailWorkflowController by lazy {
        LocationTrailWorkflowController(
            locationManager = { getSystemService(Context.LOCATION_SERVICE) as LocationManager },
            permissionCoordinator = permissionCoordinator,
            mapSettings = mapSettings,
            recordingSession = recordingSession,
            breadcrumbTrailState = breadcrumbTrailState,
            snailTrailLocationUpdateController = { snailTrailLocationUpdateController },
            latestLocation = { latestKnownLocation },
            setLatestLocation = { location -> latestKnownLocation = location },
            isFollowingUser = { isFollowingUser },
            setFollowingUser = { following -> isFollowingUser = following },
            mapZoom = { map?.cameraPosition?.zoom },
            isFreshLocation = ::isFreshLocation,
            updateCurrentLocationMarker = ::updateCurrentLocationMarker,
            applyMapOrientationMode = ::applyMapOrientationMode,
            refreshBreadcrumbTrailOverlay = ::refreshBreadcrumbTrailOverlay,
            refreshRecordingTrailOverlay = ::refreshRecordingTrailOverlay,
            updateRecordingUi = ::updateRecordingUi,
            updateCurrentGridRefOverlay = ::updateCurrentGridRefOverlay,
            updateGoToOverlay = ::updateGoToOverlay,
        )
    }
    private val mapDataMarkerRenderer by lazy {
        MapDataMarkerRenderer(
            context = this,
            markerLayerController = markerLayerController,
            markerBitmapFactory = markerBitmapFactory,
        )
    }
    private val importedGpxMapController by lazy {
        ImportedGpxMapController(
            context = this,
            dp = ::dp,
            markerLayerController = markerLayerController,
            polylineLayerController = polylineLayerController,
            markerBitmapFactory = markerBitmapFactory,
        )
    }
    private val savedWaypointMapController by lazy {
        SavedWaypointMapController(
            context = this,
            markerLayerController = markerLayerController,
            markerBitmapFactory = markerBitmapFactory,
        )
    }
    private val selectedProviderTrailController by lazy {
        SelectedProviderTrailController(
            context = this,
            dp = ::dp,
            polylineLayerController = polylineLayerController,
            providerColor = ::providerColor,
        )
    }
    private val goToLineController by lazy {
        GoToLineController(
            polylineLayerController = polylineLayerController,
            markerLayerController = markerLayerController,
            targetMarkerIcon = { color -> IconFactory.getInstance(this).fromBitmap(markerBitmapFactory.savedWaypoint(color)) },
        )
    }
    private val cacheProgressOverlayController by lazy { CacheProgressOverlayController() }
    private val zoomSliderController by lazy {
        ZoomSliderController(
            maximumZoom = maximumUsableZoom,
            currentZoom = { map?.cameraPosition?.zoom },
            animateZoomTo = { zoom -> map?.animateCamera(CameraUpdateFactory.zoomTo(zoom)) },
        )
    }
    private val scaleBarController by lazy {
        ScaleBarController(
            context = this,
            dp = ::dp,
            dpFloat = ::dp,
            distanceMeters = { lat1, lon1, lat2, lon2 ->
                ie.baregps.worldwide.core.distanceMeters(
                    ie.baregps.worldwide.core.GeoPoint(lat1, lon1),
                    ie.baregps.worldwide.core.GeoPoint(lat2, lon2),
                )
            },
        )
    }
    private val mapPassiveChromeBuilder by lazy {
        MapPassiveChromeBuilder(
            context = this,
            dp = ::dp,
            dpFloat = ::dp,
            blue = blue,
            green = green,
            zoomSliderController = zoomSliderController,
            scaleBarController = scaleBarController,
            roundedRect = ::roundedRect,
            borderRect = ::borderRect,
            attributionButtonBackground = ::attributionButtonBackground,
            gridBackgroundAlpha = { mapSettings.gridOpacity.backgroundAlpha },
            onClearSelectedTrail = { calloutWorkflowController.clearSelectedTrail() },
            onShowMapAttribution = ::showMapAttributionDialog,
        )
    }
    private val recordingStripController by lazy {
        RecordingStripController(
            context = this,
            dp = ::dp,
            dpFloat = ::dp,
            borderRect = ::borderRect,
            gridBackgroundAlpha = { mapSettings.gridOpacity.backgroundAlpha },
            showRecordingDialog = ::showGpxDialog,
        )
    }
    private val calloutCameraController by lazy {
        CalloutCameraController(
            dp = ::dp,
            density = { resources.displayMetrics.density },
            screenHeightPx = { rootContainer.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels },
        )
    }
    private val calloutHostController by lazy {
        CalloutHostController(
            context = this,
            dp = ::dp,
            screenWidthPx = { rootContainer.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels },
            screenHeightPx = { rootContainer.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels },
        )
    }
    private val calloutSelectionController = CalloutSelectionController()
    private val calloutCardBuilder by lazy { CalloutCardBuilder(this, ::dp, blue, green, orange) }
    private val calloutWorkflowController: CalloutWorkflowController by lazy {
        CalloutWorkflowController(
            rootContainer = { rootContainer },
            map = { map },
            maximumUsableZoom = { maximumUsableZoom },
            calloutSelectionController = calloutSelectionController,
            calloutCameraController = calloutCameraController,
            calloutHostController = calloutHostController,
            calloutCardBuilder = calloutCardBuilder,
            selectedProviderTrailController = selectedProviderTrailController,
            startPlaceRouteQueryController = startPlaceRouteQueryController,
            loggedPeakState = loggedPeakState,
            appPreferences = appPreferences,
            selectedTrailPill = { if (::selectedTrailPill.isInitialized) selectedTrailPill else null },
            refreshPeakMarkers = { mapOverlayRefreshController.refreshPeakMarkers() },
            refreshStartMarkers = { mapOverlayRefreshController.refreshStartMarkers() },
            expandedClassification = ::expandedClassificationText,
            providerColor = ::providerColor,
            startGoToPeak = ::startGoTo,
            openMountainViewsSummit = externalLinkLauncher::openMountainViewsSummit,
            openMountainViewsStart = externalLinkLauncher::openMountainViewsStart,
            openGoogleMapsDirections = externalLinkLauncher::openGoogleMapsDirections,
            showRouteUnavailable = { name -> showAppDialog("Route", "Route geometry is unavailable.", listOf(name)) },
        )
    }
    private val rightRailController by lazy {
        RightRailController(
            context = this,
            dp = ::dp,
            dpFloat = ::dp,
            blue = blue,
        )
    }
    private val gpxStorage: GpxFileStore by lazy { GpxStorage(this) }
    private val gpxImportManager by lazy { GpxImportManager(contentResolver, gpxStorage) }
    private val savedGpxFileActionCoordinator by lazy {
        SavedGpxFileActionCoordinator(
            dismissLatestPanel = { latestPanelDialog?.dismiss() },
            dismissGpxHandlingDialog = ::dismissGpxHandlingDialog,
        )
    }
    private val savedGpxFileListBuilder by lazy {
        SavedGpxFileListBuilder(
            context = this,
            gpxStorage = gpxStorage,
            recordingSummary = { locations ->
                RecordingSummaryMapper.summary(
                    points = locations,
                    currentElevationMeters = null,
                    smoothingWindow = TRAIL_ELEVATION_SMOOTHING_WINDOW,
                    ascentThresholdMeters = TRAIL_MINIMUM_ASCENT_INCREMENT_METERS,
                )
            },
            distanceText = ::formattedDistance,
            durationText = ::formatDuration,
            ascentText = ::formattedRecordingAscent,
        )
    }
    private val weatherService by lazy { WeatherService() }
    private val weatherGridBuilder by lazy { WeatherGridBuilder(this, ::dp, ::borderRect) }
    private val weatherDialogBuilder by lazy { WeatherDialogBuilder(this, ::dp, weatherGridBuilder, blue, ::openUri) }
    private val weatherDialogController by lazy {
        WeatherDialogController(
            panelDialogHost = panelDialogHost,
            weatherService = weatherService,
            weatherDialogBuilder = weatherDialogBuilder,
            mapCenter = { map?.cameraPosition?.target ?: LatLng(53.40, -8.10) },
            peaks = { data.peaks },
            runOnUiThread = { action -> runOnUiThread(action) },
            showPanelDialog = ::showPanelDialog,
            showErrorDialog = ::showAppDialog,
        )
    }
    private val externalLinkLauncher by lazy { ExternalLinkLauncher(this) }
    private val mapLayerDialogBuilder by lazy { MapLayerDialogBuilder(this, ::dp, blue) }
    private val mapAttributionDialogBuilder by lazy { MapAttributionDialogBuilder(this, ::dp) }
    private val aboutDialogBuilder by lazy { AboutDialogBuilder(this, ::dp, ::dp, blue) }
    private val savedWaypointStore: SavedWaypointRepository by lazy { SavedWaypointStore(appPreferences) }
    private val waypointCollectionStore by lazy { WaypointCollectionStore(appPreferences) }
    private val waypointDialogBuilder by lazy { WaypointDialogBuilder(this, ::dp, blue, panelDialogHost) }
    private val savedWaypointWorkflowController: SavedWaypointWorkflowController by lazy {
        SavedWaypointWorkflowController(
            waypointDialogBuilder = waypointDialogBuilder,
            savedWaypointStore = savedWaypointStore,
            savedWaypointActionCoordinator = savedWaypointActionCoordinator,
            savedWaypointMapController = savedWaypointMapController,
            map = { map },
            waypointMarkerColor = { markerColor("waypoints") },
            importedWaypointMarkerColor = { markerColor("importedWaypoints") },
            importedWaypoints = waypointCollectionStore::visibleWaypoints,
            importedWaypointSubtitle = { waypoint -> WorldwideCoordinates.reference(waypoint.latitude, waypoint.longitude, appPreferences).orEmpty() },
            refreshWaypointsDialog = { waypointsDialogController.refresh { latestPanelDialog = it } },
            startGoTo = ::startGoTo,
        )
    }
    private val waypointsDialogController by lazy {
        WaypointsDialogController(
            panelDialogHost = panelDialogHost,
            waypointDialogBuilder = waypointDialogBuilder,
            waypoints = savedWaypointWorkflowController::sortedWaypoints,
            subtitle = savedWaypointWorkflowController::subtitle,
            onGoTo = { waypoint -> savedWaypointActionCoordinator.goTo { startGoTo(waypoint) } },
            onRename = { waypoint -> savedWaypointActionCoordinator.edit { savedWaypointWorkflowController.promptRename(waypoint) } },
            onDelete = { waypoint -> savedWaypointActionCoordinator.edit { savedWaypointWorkflowController.confirmDelete(waypoint) } },
        )
    }
    private val mapPointActionsController by lazy {
        MapPointActionsController(
            panelDialogHost = panelDialogHost,
            waypointDialogBuilder = waypointDialogBuilder,
            onShown = { latestPanelDialog = it },
            onGoTo = ::startGoTo,
            onSaveWaypoint = { coordinate -> savedWaypointWorkflowController.promptSave(coordinate) },
        )
    }
    private val searchSuggestionRowBuilder by lazy { SearchSuggestionRowBuilder(this, ::dp, blue, orange, ::providerColor) }
    private val searchSuggestionProvider by lazy {
        SearchSuggestionProvider(this)
    }
    private val searchChromeController by lazy {
        SearchChromeController(
            context = this,
            dp = ::dp,
            blue = blue,
            borderRect = ::borderRect,
            roundedRect = ::roundedRect,
            searchIcon = { rightRailController.iconBitmap(RailIcon.Search, dp(28), blue) },
            goToCoordinatesIcon = { rightRailController.iconBitmap(RailIcon.Pin, dp(28), blue) },
            rowBuilder = searchSuggestionRowBuilder,
            search = searchSuggestionProvider::search,
            onSubmit = ::focusSearchResult,
            onSelected = ::selectSearchSuggestion,
            onGoToCoordinates = ::showGoToCoordinatesDialog,
        )
    }
    private val searchSelectionController by lazy {
        SearchSelectionController(
            searchChromeController = searchChromeController,
            map = { map },
            mapView = { mapView },
            maximumUsableZoom = { maximumUsableZoom },
            showPeakCallout = calloutWorkflowController::showPeak,
            showStartCallout = calloutWorkflowController::showStart,
            dismissActiveCallout = calloutWorkflowController::dismiss,
        )
    }
    private val gpxDialogBuilder by lazy { GpxDialogBuilder(this, ::dp, blue, ::borderRect, panelDialogHost) }
    private val goToCoordinatesDialogBuilder by lazy { GoToCoordinatesDialogBuilder(this, ::dp, blue) }
    private val importedGpxWorkflowController by lazy {
        ImportedGpxWorkflowController(
            gpxImportManager = gpxImportManager,
            gpxDialogBuilder = gpxDialogBuilder,
            importedGpxMapController = importedGpxMapController,
            map = { map },
            waypointMarkerColor = { markerColor("waypoints") },
            importedTrackColor = { markerColor("importedTrack") },
            refreshGpxHandlingDialogIfOpen = ::refreshGpxHandlingDialogIfOpen,
            showAppDialog = ::showAppDialog,
        )
    }
    private val gpxHandlingDialogBuilder by lazy { GpxHandlingDialogBuilder(this, ::dp, blue, gpxDialogBuilder) }
    private val gpxHandlingDialogController by lazy {
        GpxHandlingDialogController(
            panelDialogHost = panelDialogHost,
            gpxDialogBuilder = gpxDialogBuilder,
            gpxHandlingDialogBuilder = gpxHandlingDialogBuilder,
            recordingStatusPresentation = ::recordingStatusPresentation,
            recordingMetricRows = ::recordingMetricRows,
            recordingActions = ::recordingActions,
            recordingState = { recordingSession.state },
            hasTrackPoints = { recordingSession.hasTrackPoints },
            isMapInteractionLocked = { mapSettings.isInteractionLocked },
            onMapInteractionLock = { settingsWorkflowController.toggleMapInteractionLock() },
        )
    }
    private val filesDialogBuilder by lazy { FilesDialogBuilder(this, ::dp, blue) }
    private val savedGpxDialogBuilder by lazy { SavedGpxDialogBuilder(this, ::dp, blue, panelDialogHost) }
    private val savedGpxFileWorkflowController by lazy {
        SavedGpxFileWorkflowController(
            actionCoordinator = savedGpxFileActionCoordinator,
            gpxImportManager = gpxImportManager,
            gpxStorage = gpxStorage,
            savedGpxDialogBuilder = savedGpxDialogBuilder,
            exportSharer = exportSharer,
            handleImportResult = importedGpxWorkflowController::handleImportResult,
            refreshSavedGpxFilesDialog = ::refreshSavedGpxFilesDialog,
            showAppDialog = ::showAppDialog,
        )
    }
    private val savedGpxFilesDialogController by lazy {
        SavedGpxFilesDialogController(
            panelDialogHost = panelDialogHost,
            savedGpxDialogBuilder = savedGpxDialogBuilder,
            items = savedGpxFileListBuilder::items,
            onEmpty = { showAppDialog("Saved GPX Files", "No saved GPX files yet.", emptyList()) },
            onOpen = savedGpxFileWorkflowController::open,
            onShare = savedGpxFileWorkflowController::share,
            onRename = savedGpxFileWorkflowController::promptRename,
            onDelete = savedGpxFileWorkflowController::confirmDelete,
        )
    }
    private val goToDialogBuilder by lazy { GoToDialogBuilder(this, ::dp, blue) }
    private val goToLineDialogController by lazy {
        GoToLineDialogController(
            panelDialogHost = panelDialogHost,
            goToDialogBuilder = goToDialogBuilder,
            target = { goToSessionState.target },
            latestLocation = { latestKnownLocation },
            distanceText = ::formattedDistance,
            bearingText = ::formattedBearing,
            clearTarget = ::clearGoToTarget,
            onShown = { latestPanelDialog = it },
        )
    }
    private val cachingDialogBuilder by lazy { CachingDialogBuilder(this, ::dp, blue) }
    private val cachingDialogController by lazy {
        CachingDialogController(
            panelDialogHost = panelDialogHost,
            cachingDialogBuilder = cachingDialogBuilder,
            selectedDetailLevel = { appSelectionState.cacheDetailLevel },
            cachedAreas = { cachedOfflineAreaState.areas },
            selectedLayerName = { mapSettings.selectedLayerName },
            totalCachedText = { formatByteCount(cachedOfflineAreaState.totalBytes()) },
            areaDetailText = { area -> CacheDisplay.areaDetailText(area, ::formatByteCount) },
            onDetailLevelSelected = settingsWorkflowController::selectCacheDetailLevel,
            onSaveArea = { offlineCacheWorkflowController.promptToSaveArea(activeOfflineRegion) },
            onFocusArea = offlineCacheWorkflowController::focus,
            onRenameOrRetry = offlineCacheWorkflowController::renameOrRetry,
            onDeleteArea = offlineCacheWorkflowController::confirmDelete,
            onDeleteAll = offlineCacheWorkflowController::confirmDeleteAll,
        )
    }
    private val cachedAreaDialogBuilder by lazy { CachedAreaDialogBuilder(this, ::dp, panelDialogHost) }
    private val cachedOfflineAreaFactory by lazy { CachedOfflineAreaFactory(appPreferences) }
    private val offlineRegionInventoryLoader by lazy {
        OfflineRegionInventoryLoader(
            offlineManager = OfflineManager.getInstance(this),
            areaFactory = cachedOfflineAreaFactory,
        )
    }
    private val offlineRegionInventoryController by lazy {
        OfflineRegionInventoryController(
            loader = offlineRegionInventoryLoader,
            cachedOfflineAreaState = cachedOfflineAreaState,
            setActiveRegion = { region -> activeOfflineRegion = region },
            observeOfflineRegion = ::observeOfflineRegion,
            refreshCachedAreaBorders = ::refreshCachedAreaBorders,
            updateCacheProgressOverlay = ::updateCacheProgressOverlay,
            showCacheProgress = ::showCacheProgress,
        )
    }
    private val settingsControlBuilder by lazy { SettingsControlBuilder(this, ::dp, blue) }
    private val settingsWorkflowController by lazy {
        SettingsWorkflowController(
            mapSettings = mapSettings,
            appSelectionState = appSelectionState,
            startPlaceFilterState = startPlaceFilterState,
            appPreferences = appPreferences,
            applyMapGestureLock = ::applyMapGestureLock,
            isRecording = { recordingSession.isRecording },
            recenterForRecording = ::recenterForActiveRecordingLock,
            refreshPeakMarkers = mapOverlayRefreshController::refreshPeakMarkers,
            refreshStartMarkers = mapOverlayRefreshController::refreshStartMarkers,
            dismissActiveCallout = calloutWorkflowController::dismiss,
            applyIrishGridVisibility = ::applyIrishGridVisibility,
            applyGridOpacity = ::applyGridOpacity,
            applyOpenBareMapDetailVisibility = ::applyOpenBareMapDetailVisibility,
            applySelectedLayer = ::applySelectedLayer,
            startSnailTrailUpdatesIfAllowed = ::startSnailTrailUpdatesIfAllowed,
            stopSnailTrailUpdates = ::stopSnailTrailUpdates,
            clearBreadcrumbTrail = breadcrumbTrailState::clear,
            refreshBreadcrumbTrailOverlay = ::refreshBreadcrumbTrailOverlay,
            applyMapOrientationMode = ::applyMapOrientationMode,
            showCachingDialog = ::showCachingDialog,
        )
    }
    private val settingsDialogBuilder by lazy { SettingsDialogBuilder(this, ::dp, blue) }
    private val settingsDialogController by lazy {
        SettingsDialogController(
            panelDialogHost = panelDialogHost,
            settingsDialogBuilder = settingsDialogBuilder,
            mapSettings = mapSettings,
            appSelectionState = appSelectionState,
            selectedCoordinateSystem = { appPreferences.loadCoordinateSystem() },
            onMapOrientationDescriptionView = { mapOrientationDescriptionView = it },
            addMapOrientationSegmented = { mapOrientationSegmented() },
            addGridOpacitySegmented = { gridOpacitySegmented() },
            addMarkerColorRow = { groupTitle, option -> markerColorRow(groupTitle, option) },
            addTrackRecordingQualitySegmented = { trackRecordingQualitySegmented() },
            onTrackRecordingDescriptionView = { trackRecordingDescriptionView = it },
            onMapInteractionLock = settingsWorkflowController::toggleMapInteractionLock,
            onShowIrishGrid = settingsWorkflowController::toggleIrishGridVisibility,
            onOpenBareMapDetail = settingsWorkflowController::toggleOpenBareMapDetail,
            onShowSnailTrail = settingsWorkflowController::toggleSnailTrailVisibility,
            onOpenBareMapDownloads = ::showOpenBareMapDownloads,
            onCoordinateSystemSelected = ::selectCoordinateSystem,
            onShown = { latestPanelDialog = it },
        )
    }
    private val nearestHundredDialogBuilder by lazy { NearestHundredDialogBuilder(this, ::dp, blue, panelDialogHost) }
    private val nearestHundredWorkflowController by lazy {
        NearestHundredWorkflowController(
            permissionCoordinator = permissionCoordinator,
            nearestHundredState = nearestHundredState,
            hillFilterState = hillFilterState,
            appPreferences = appPreferences,
            nearestHundredDialogBuilder = nearestHundredDialogBuilder,
            panelDialogHost = panelDialogHost,
            peaks = { data.peaks },
            latestLocation = { latestKnownLocation },
            refreshLatestLocation = ::updateLatestKnownLocation,
            mapCenter = { map?.cameraPosition?.target ?: LatLng(53.40, -8.10) },
            coordinateForIrishGridReference = ::coordinateForIrishGridReference,
            irishGridReferenceForCoordinate = ::irishGridReferenceForCoordinate,
            refreshPeakMarkers = mapOverlayRefreshController::refreshPeakMarkers,
            saveCurrentFilterSelections = ::saveCurrentFilterSelections,
            updateStatusView = ::updateNearestHundredStatusView,
            showAppDialog = ::showAppDialog,
        )
    }
    private val logRegisterDialogBuilder by lazy { LogRegisterDialogBuilder(this, ::dp, blue, panelDialogHost) }
    private val logRegisterDialogController: LogRegisterDialogController by lazy {
        LogRegisterDialogController(
            panelDialogHost = panelDialogHost,
            logRegisterDialogBuilder = logRegisterDialogBuilder,
            query = { logRegisterQuery },
            setQuery = { query -> logRegisterQuery = query },
            peaks = { data.peaks },
            loggedPeakIds = { loggedPeakState.ids },
            logSummaryText = ::logSummaryText,
            addSummarySchemaSegmented = { summarySchemaSegmented() },
            toggleLoggedPeak = calloutWorkflowController::toggleLoggedPeakWithoutReopening,
            showShareDialog = { hillExportWorkflowController.showLogRegisterShareDialog() },
            onShown = { latestPanelDialog = it },
        )
    }
    private val filterDialogBuilder by lazy { FilterDialogBuilder(this, ::dp, blue) }
    private val hillFilterWorkflowController: HillFilterWorkflowController by lazy {
        HillFilterWorkflowController(
            hillFilterState = hillFilterState,
            saveCurrentFilterSelections = ::saveCurrentFilterSelections,
            refreshPeakMarkers = mapOverlayRefreshController::refreshPeakMarkers,
            updateFilterDialogLabels = ::updateFilterDialogLabels,
            showNearestHundredSetupDialog = ::showNearestHundredSetupDialog,
            showFiltersDialog = ::showFiltersDialog,
        )
    }
    private val rasterTileDownloadRunner by lazy { RasterTileDownloadRunner(offlineCacheStore::rasterTileCacheDirectory) }
    private val rasterTileCacheDownloadController by lazy {
        RasterTileCacheDownloadController(
            cachedOfflineAreaState = cachedOfflineAreaState,
            rasterTileDownloadRunner = rasterTileDownloadRunner,
            formatByteCount = ::formatByteCount,
            refreshCachedAreaBorders = ::refreshCachedAreaBorders,
            refreshCachingDialogIfOpen = ::refreshCachingDialogIfOpen,
            showCacheProgress = ::showCacheProgress,
            showNoTilesFailure = {
                showAppDialog("Caching Failed", "No map tiles were found for this visible area.", emptyList())
            },
            applySelectedLayer = ::applySelectedLayer,
        )
    }
    private val offlineCacheWorkflowController: OfflineCacheWorkflowController by lazy {
        OfflineCacheWorkflowController(
            appPreferences = appPreferences,
            cachedOfflineAreaState = cachedOfflineAreaState,
            cachedAreaDialogBuilder = cachedAreaDialogBuilder,
            cachedOfflineAreaRenameController = cachedOfflineAreaRenameController,
            cachedOfflineAreaDeleteController = cachedOfflineAreaDeleteController,
            rasterTileCacheDownloadController = rasterTileCacheDownloadController,
            map = { map },
            selectedLayerName = { mapSettings.selectedLayerName },
            selectedDetailLevel = { appSelectionState.cacheDetailLevel },
            maximumUsableZoom = { maximumUsableZoom },
            setActiveRegion = { region -> activeOfflineRegion = region },
            observeOfflineRegion = ::observeOfflineRegion,
            showCacheProgress = ::showCacheProgress,
            refreshOfflineRegionInventory = ::refreshOfflineRegionInventory,
            refreshCachingDialogIfOpen = ::refreshCachingDialogIfOpen,
            areaDetailText = { area -> CacheDisplay.areaDetailText(area, ::formatByteCount) },
            showAppDialog = ::showAppDialog,
            dp = ::dp,
        )
    }
    private val offlineRegionDownloadObserver by lazy {
        OfflineRegionDownloadObserver(
            store = offlineCacheStore,
            formatByteCount = ::formatByteCount,
            showCacheProgress = ::showCacheProgress,
            onRegionFinished = ::clearActiveOfflineRegionIfMatches,
            refreshInventory = ::refreshOfflineRegionInventory,
        )
    }
    private val exportSharer by lazy {
        ExportSharer(
            context = this,
            packageName = packageName,
            onFailure = { message -> showAppDialog("Share Unavailable", message, emptyList()) },
            onStarted = ::showExportPreparingDialog,
            onFinished = ::dismissExportPreparingDialog,
        )
    }
    private val hillExportCoordinator by lazy {
        HillExportCoordinator(
            exportSharer = exportSharer,
            currentHillFilterDescription = ::currentHillFilterDescription,
            orderedClassificationCodes = ::orderedClassificationCodes,
            logSummaryText = ::logSummaryText,
        )
    }
    private val hillExportWorkflowController: HillExportWorkflowController by lazy {
        HillExportWorkflowController(
            logRegisterDialogController = logRegisterDialogController,
            hillExportCoordinator = hillExportCoordinator,
            filteredPeaks = ::filteredPeaks,
            allPeaks = { data.peaks },
            loggedPeakIds = { loggedPeakState.ids },
        )
    }
    private val cachedOfflineAreaState by lazy { CachedOfflineAreaState(offlineCacheStore) }
    private val breadcrumbTrailState = BreadcrumbTrailState()
    private val goToSessionState = GoToSessionState()
    private var latestKnownLocation: Location? = null
    private var exportPreparingDialog: AlertDialog? = null
    private var logRegisterQuery = ""
    private val mapSettings = MapSettingsState()
    private val hillFilterState = HillFilterState()
    private var isFollowingUser = false
    private val loggedPeakState = LoggedPeakState()
    private val startPlaceFilterState = StartPlaceFilterState()
    private val startPlaceRouteQueryController by lazy {
        StartPlaceRouteQueryController(
            data = { data },
            visibleProviders = { startPlaceFilterState.visibleProviders },
            minimumRouteLengthMeters = { startPlaceFilterState.minimumRouteLengthMeters },
        )
    }
    private val appSelectionState = AppSelectionState()
    private val nearestHundredState = NearestHundredState()
    private var mapOrientationDescriptionView: TextView? = null
    private var nearestHundredStatusView: TextView? = null
    private var nearestHundredUnsetView: TextView? = null
    private var trackRecordingDescriptionView: TextView? = null
    private val markerColorState by lazy { MarkerColorState(::defaultMarkerColor) }
    private var activeOfflineRegion: OfflineRegion? = null
    private val cachedOfflineAreaDeleteController by lazy {
        CachedOfflineAreaDeleteController(
            cachedOfflineAreaState = cachedOfflineAreaState,
            clearActiveRegionIfMatches = ::clearActiveOfflineRegionIfMatches,
            clearActiveRegion = { activeOfflineRegion = null },
            refreshCachedAreaBorders = ::refreshCachedAreaBorders,
            showCachingDialog = ::showCachingDialog,
            refreshOfflineRegionInventory = ::refreshOfflineRegionInventory,
            showCacheProgress = ::showCacheProgress,
        )
    }
    private val cachedOfflineAreaRenameController by lazy {
        CachedOfflineAreaRenameController(
            appPreferences = appPreferences,
            cachedAreas = { cachedOfflineAreaState.areas },
            refreshOfflineRegionInventory = ::refreshOfflineRegionInventory,
            refreshCachingDialogIfOpen = ::refreshCachingDialogIfOpen,
        )
    }
    private val recordingSession = RecordingSession()
    private val recordingMetricRowFactory by lazy {
        RecordingMetricRowFactory(
            recordingSession = recordingSession,
            latestLocation = { latestKnownLocation },
            durationMillis = ::recordingDurationMillis,
            distanceFormatter = ::formattedDistance,
            durationFormatter = ::formatDuration,
            ascentFormatter = ::formattedRecordingAscent,
            elevationFormatter = ::formattedElevation,
        )
    }
    private val recordingServiceController by lazy { RecordingServiceController(this) }
    private val recordingPersistenceController: RecordingPersistenceController by lazy {
        RecordingPersistenceController(
            panelDialogHost = panelDialogHost,
            recordingSession = recordingSession,
            recordingServiceController = recordingServiceController,
            breadcrumbTrailState = breadcrumbTrailState,
            gpxDialogBuilder = gpxDialogBuilder,
            gpxStorage = gpxStorage,
            stopTrailRecording = ::stopTrailRecording,
            setLatestLocation = { location -> latestKnownLocation = location },
            updateCurrentLocationMarker = ::updateCurrentLocationMarker,
            refreshBreadcrumbTrailOverlay = ::refreshBreadcrumbTrailOverlay,
            refreshRecordingTrailOverlay = ::refreshRecordingTrailOverlay,
            updateRecordingUi = ::updateRecordingUi,
            updateCurrentGridRefOverlay = ::updateCurrentGridRefOverlay,
            updateGoToOverlay = ::updateGoToOverlay,
            showAppDialog = ::showAppDialog,
        )
    }
    private val recordingHandler = Handler(Looper.getMainLooper())
    private val recordingUiTicker by lazy {
        RecordingUiTicker(
            handler = recordingHandler,
            refresh = ::updateRecordingUi,
            isRecording = { recordingSession.isRecording },
        )
    }
    private val recordingLifecycleController by lazy {
        RecordingLifecycleController(
            permissionCoordinator = permissionCoordinator,
            recordingSession = recordingSession,
            recordingServiceController = recordingServiceController,
            recordingUiTicker = recordingUiTicker,
            selectedQuality = { appSelectionState.trackRecordingQuality },
            hasEnabledLocationProvider = ::hasEnabledGpsProvider,
            syncActiveRecordingFromServiceFile = recordingPersistenceController::syncActiveRecordingFromServiceFile,
            applyMapGestureLock = ::applyMapGestureLock,
            stopSnailTrailUpdates = ::stopSnailTrailUpdates,
            startSnailTrailUpdatesIfAllowed = ::startSnailTrailUpdatesIfAllowed,
            updateRecordingUi = ::updateRecordingUi,
            showNoLocationProvider = ::showNoLocationProviderDialog,
            continueAfterBatteryWarning = batteryOptimizationPromptCoordinator::continueAfterWarning,
        )
    }
    private val snailTrailLocationUpdateController: LocationUpdateController by lazy {
        LocationUpdateController(
            locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager,
            isFreshLocation = ::isFreshLocation,
            minimumTimeMillis = 5_000L,
            minimumDistanceMeters = 5f,
            onLocation = { location, updateGoTo -> locationTrailWorkflowController.updateSnailTrailLocation(location, updateGoTo) },
        )
    }
    private val goToLocationUpdateController: LocationUpdateController by lazy {
        LocationUpdateController(
            locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager,
            isFreshLocation = ::isFreshLocation,
            minimumTimeMillis = 1_000L,
            minimumDistanceMeters = 1f,
            onLocation = { location, appendBreadcrumb -> goToWorkflowController.updateLocation(location, appendBreadcrumb) },
        )
    }
    private val gpsReadinessLocationUpdateController: LocationUpdateController by lazy {
        LocationUpdateController(
            locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager,
            isFreshLocation = ::isFreshLocation,
            minimumTimeMillis = 1_000L,
            minimumDistanceMeters = 0f,
            onLocation = { location, _ -> updateGpsReadinessLocation(location) },
        )
    }
    private val goToWorkflowController: GoToWorkflowController by lazy {
        GoToWorkflowController(
            permissionCoordinator = permissionCoordinator,
            goToSessionState = goToSessionState,
            goToLineController = goToLineController,
            goToLocationUpdateController = goToLocationUpdateController,
            map = { map },
            latestLocation = { latestKnownLocation },
            setLatestLocation = { location -> latestKnownLocation = location },
            goToColor = { markerColor("goToLine") },
            lineTapThresholdPx = { dp(22f) },
            updateLatestKnownLocation = ::updateLatestKnownLocation,
            updateCurrentLocationMarker = ::updateCurrentLocationMarker,
            appendBreadcrumbLocation = ::appendBreadcrumbLocation,
            updateCurrentGridRefOverlay = ::updateCurrentGridRefOverlay,
            updateGoToPointPill = ::updateGoToPointPill,
            showGoToLineDialog = ::showGoToLineDialog,
        )
    }
    private var irelandPlaces: List<IrelandPlace> = emptyList()
    private val compactUiScale: Float by lazy {
        val metrics = resources.displayMetrics
        val widthDp = metrics.widthPixels / metrics.density
        val heightDp = metrics.heightPixels / metrics.density
        when {
            heightDp < 680f || widthDp < 340f -> 0.88f
            heightDp < 720f -> 0.92f
            else -> 1.0f
        }
    }
    private val locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionCoordinator.handleLocationPermissionResult(granted)
    }
    private val notificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionCoordinator.handleNotificationPermissionResult(granted)
    }
    private val batteryOptimizationSettingsLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        batteryOptimizationPromptCoordinator.handleSettingsReturn()
    }
    private val recordingPointReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != RecordingForegroundService.ACTION_POINT_RECORDED) return
            val accepted = intent.getBooleanExtra(RecordingForegroundService.EXTRA_LOCATION_ACCEPTED, false)
            val hadTrackPointsBeforeBroadcast = recordingSession.hasTrackPoints
            locationFromRecordingBroadcast(intent)?.let { location ->
                latestKnownLocation = location
                updateCurrentLocationMarker(location)
                val shouldRecenter = RecordingBroadcastMapPolicy.shouldRecenter(
                    accepted = accepted,
                    hadTrackPointsBeforeBroadcast = hadTrackPointsBeforeBroadcast,
                    recenterWhenGpsFixArrives = recenterWhenGpsFixArrives,
                )
                if (shouldRecenter) {
                    recenterWhenGpsFixArrives = false
                    recenterOnLocation(location)
                } else if (RecordingBroadcastMapPolicy.shouldFollow(accepted, isFollowingUser, shouldRecenter)) {
                    applyMapOrientationMode(location, null)
                }
                updateCurrentGridRefOverlay()
                updateGoToOverlay()
            }
            recordingPersistenceController.syncActiveRecordingFromServiceFile()
            updateRecordingUi()
        }
    }
    private val gpxImportLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val collectionImport = importsWaypointCollection
        importsWaypointCollection = false
        uri?.let { if (collectionImport) importWaypointCollection(it) else importedGpxWorkflowController.importFromUri(it) }
    }

    private val blue = Color.rgb(0, 122, 255)
    private val green = Color.rgb(0, 166, 90)
    private val orange = Color.rgb(255, 132, 28)
    private val selectionHaloYellow = Color.rgb(255, 214, 10)
    private val maximumUsableZoom = 16.0
    private val appPreferences: AppPreferences by lazy { AppPreferences(getPreferences(Context.MODE_PRIVATE)) }
    private val highestHundredIds by lazy { HillSelectionSets.highestHundredIds(data.peaks) }
    private val rangeHighpointIds by lazy { HillSelectionSets.rangeHighpointIds(data.peaks) }
    private val provinceTopFiftyIds by lazy { HillSelectionSets.provinceTopFiftyIds(data.peaks) }
    private val hillFilterEvaluator: HillFilterEvaluator
        get() = HillFilterEvaluator(
            peaks = data.peaks,
            highestHundredIds = highestHundredIds,
            localHundredPeakIds = nearestHundredState.localPeakIds,
            rangeHighpointIds = rangeHighpointIds,
            provinceTopFiftyIds = provinceTopFiftyIds,
        )

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        MapLibre.setConnected(true)
        data = BareGpsRepository.load(this)
        irelandPlaces = IrelandPlaceLoader(this).load()
        loggedPeakState.load(appPreferences)
        nearestHundredState.load(appPreferences, data.peaks)
        startPlaceFilterState.load(appPreferences)
        mapSettings.load(appPreferences, ::offlineSafeLayerName)
        hillFilterState.load(appPreferences)
        appSelectionState.load(appPreferences)
        markerColorState.load(appPreferences, AppPalette.markerColorOptions() + AppPalette.trackColorOptions())
        restoreActiveRecordingState()

        val root = FrameLayout(this)
        rootContainer = root
        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)
        root.addView(mapView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        val worldwideSplash = WorldwideSplashViewBuilder(this, ::dp).create()
        root.addView(worldwideSplash, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        var mapChromeReady = false
        var windowFocused = false
        var splashDismissalScheduled = false
        val scheduleSplashDismissal = {
            if (mapChromeReady && windowFocused && !splashDismissalScheduled) {
                splashDismissalScheduled = true
                worldwideSplash.postDelayed({
                    root.removeView(worldwideSplash)
                }, 900L)
            }
        }
        worldwideSplash.viewTreeObserver.addOnWindowFocusChangeListener { hasFocus ->
            windowFocused = hasFocus
            scheduleSplashDismissal()
        }
        setContentView(root)

        mapView.getMapAsync { mapLibreMap ->
            map = mapLibreMap
            configureMap(mapLibreMap)
            addMapChrome(root)
            worldwideSplash.bringToFront()
            mapChromeReady = true
            scheduleSplashDismissal()
        }
    }

    private fun offlineSafeLayerName(savedLayerName: String): String {
        if (savedLayerName == "OpenBareMap" || hasActiveInternetConnection()) return savedLayerName
        return "OpenBareMap"
    }

    private fun hasActiveInternetConnection(): Boolean {
        val connectivityManager = getSystemService(ConnectivityManager::class.java) ?: return false
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun configureMap(mapLibreMap: MapLibreMap) {
        mapWorkflowController.configure(mapLibreMap)
    }

    private fun handleMarkerClick(marker: Marker): Boolean {
        markerLayerController.peakFor(marker)?.let {
            calloutWorkflowController.showPeak(it)
            return true
        }
        markerLayerController.startFor(marker)?.let {
            calloutWorkflowController.showStart(it)
            return true
        }
        markerLayerController.waypointFor(marker)?.let {
            val collection = waypointCollectionStore.collectionForWaypoint(it.id)
            if (collection == null) savedWaypointWorkflowController.showActions(it) else showCollectionWaypointActions(collection, it)
            return true
        }
        return false
    }

    private fun handleMapClick(coordinate: LatLng): Boolean {
        if (handleGoToLineTap(coordinate)) return true
        isFollowingUser = false
        calloutWorkflowController.dismiss()
        return false
    }

    private fun handleMapCameraIdle() {
        if (mapSettings.selectedLayerName == "OpenBareMap") {
            val target = map?.cameraPosition?.target
            if (target != null) {
                val generation = ++mapCoverageGeneration
                val latitude = target.latitude
                val longitude = target.longitude
                mapCoverageExecutor.execute {
                    val coveringPackagePath = worldwideMapManager
                        .packageDirectoryCovering(latitude, longitude)
                        ?.absolutePath
                    mapCoverageHandler.post {
                        if (
                            !isDestroyed &&
                            generation == mapCoverageGeneration &&
                            mapSettings.selectedLayerName == "OpenBareMap" &&
                            coveringPackagePath != mapStyleResolver.appliedOpenBareMapPackagePath
                        ) {
                            mapWorkflowController.applySelectedLayer()
                        }
                    }
                }
            }
        }
        map?.let { mapDataMarkerRenderer.refreshZoomPresentation(it) }
        clampMapZoomIfNeeded()
        updateCurrentGridRefOverlay()
        updateScaleBarOverlay()
        updateZoomSliderFromMap()
        refreshCurrentLocationMarker()
        updateNorthUpButtonState()
    }

    private fun resolveMapStyleUri(layerName: String, onResolved: (String) -> Unit) {
        val generation = ++mapStyleRequestGeneration
        mapCentreForStyle = map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) }
        mapCoverageExecutor.execute {
            val styleUri = mapStyleResolver.styleUriForLayer(layerName)
            mapCoverageHandler.post {
                if (
                    !isDestroyed &&
                    generation == mapStyleRequestGeneration &&
                    mapSettings.selectedLayerName == layerName
                ) {
                    onResolved(styleUri)
                }
            }
        }
    }

    private fun addPeakMarkers(mapLibreMap: MapLibreMap) {
        mapDataMarkerRenderer.replacePeakMarkers(
            map = mapLibreMap,
            peaks = emptyList(),
            loggedPeakIds = loggedPeakState.ids,
            selectedPeakId = calloutSelectionController.selectedPeakId,
            showsHillMarkers = mapSettings.showsHillMarkers,
            markerColor = ::markerColor,
        )
        updateHillCount()
    }

    private fun addStartMarkers(mapLibreMap: MapLibreMap) {
        mapDataMarkerRenderer.replaceStartMarkers(
            map = mapLibreMap,
            starts = emptyList(),
            selectedStartPlaceKey = calloutSelectionController.selectedStartPlaceKey,
            providerColor = ::providerColor,
            selectionKey = ::startPlaceSelectionKey,
        )
    }

    private fun refreshCurrentLocationMarker() {
        currentLocationOverlayController.refresh(map, latestKnownLocation)
    }

    private fun updateCurrentLocationMarker(location: Location) {
        currentLocationOverlayController.update(map, location)
    }

    private fun addMapChrome(root: FrameLayout) {
        addSearchButton(root)
        addRightRail(root)
        addRecordingStrip(root)
        val chromeHandles = mapPassiveChromeBuilder.addTo(root)
        focusCrosshairView = chromeHandles.focusCrosshairView
        cacheProgressOverlayController.bind(chromeHandles.cacheProgressOverlayLabel)
        selectedTrailPill = chromeHandles.selectedTrailPill
        goToPointPill = chromeHandles.goToPointPill
        currentGridRefLabel = chromeHandles.currentGridRefLabel
        attributionLabel = chromeHandles.attributionLabel
        updateHillCount()
        updateCurrentGridRefOverlay()
        updateScaleBarOverlay()
    }

    private fun addSearchButton(root: FrameLayout) {
        searchChromeController.addTo(root)
    }

    private fun addRightRail(root: FrameLayout) {
        val actions = listOf(
            RailIcon.Question to { showAboutDialog() },
            RailIcon.Gear to { showSettingsDialog() },
            RailIcon.Folder to { showFilesDialog() },
            RailIcon.Drive to { showCachingDialog() },
            RailIcon.Play to { showGpxDialog() },
            RailIcon.Layers to { showLayerDialog() },
            RailIcon.North to { reorientMapNorthUp() },
            RailIcon.Scope to { requestRecenterOnCurrentLocation() },
        )
        rightRailController.addTo(root, actions)
        updateNorthUpButtonState()
        updateRecordingRailButtonState()
        updateCacheRailButtonState()
    }

    private fun addRecordingStrip(root: FrameLayout) {
        val strip = recordingStripController.createView()
        updateRecordingStrip()
        val screenWidthDp = resources.displayMetrics.widthPixels / resources.displayMetrics.density
        val stripWidthDp = recordingStripController.stripWidthDp(screenWidthDp)
        root.addView(strip, FrameLayout.LayoutParams(dp(stripWidthDp), dp(38), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = dp(164)
        })
    }

    private fun rebuildRecordingStrip() {
        if (!::rootContainer.isInitialized) return
        recordingStripController.stripView?.let(rootContainer::removeView)
        addRecordingStrip(rootContainer)
    }

    private fun showMapAttributionDialog() {
        showPanelDialog("Map Attribution") {
            mapAttributionDialogBuilder.build(this, mapSettings.selectedLayerName)
        }
    }

    private fun reorientMapNorthUp() {
        mapSettings.selectedOrientationMode = MapOrientationMode.NorthUp
        appPreferences.saveMapOrientationMode(mapSettings.selectedOrientationMode)
        applyMapOrientationMode()
        updateNorthUpButtonState()
    }

    private fun updateNorthUpButtonState() {
        rightRailController.updateNorth(map?.cameraPosition?.bearing ?: 0.0)
    }

    private fun updateRecordingRailButtonState() {
        rightRailController.updateRecording(recordingSession.isRecording && recordingSession.hasTrackPoints)
    }

    private fun updateCacheRailButtonState() {
        rightRailController.updateCache(CacheDisplay.canCacheLayer(mapSettings.selectedLayerName))
    }

    private fun recenterOnCarrauntoohil() {
        map?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(51.99945, -9.74269), 12.4)
        )
    }

    private fun requestRecenterOnCurrentLocation() {
        currentLocationRecenterController.requestRecenter()
    }

    @Suppress("MissingPermission")
    private fun recenterOnCurrentLocation() {
        currentLocationRecenterController.recenter()
    }

    @Suppress("MissingPermission")
    private fun latestFreshLocation(): Location? {
        return locationTrailWorkflowController.latestFreshLocation()
    }

    @Suppress("MissingPermission")
    private fun latestStartCandidateLocation(): Location? {
        if (!permissionCoordinator.hasFineLocationPermission()) return null
        return latestFreshLocation() ?: latestKnownLocation?.takeIf { isFreshLocation(it) }
    }

    private fun showNoCurrentLocationFixDialog() {
        showAppDialog(
            "Current Location",
            "No current GPS fix is available yet.",
            listOf("Open the app outdoors or wait for Android to provide a location fix, then try recenter again.")
        )
    }

    private fun recenterOnLocation(location: Location) {
        locationTrailWorkflowController.recenterOnLocation(location)
    }

    @Suppress("MissingPermission")
    private fun recenterRecordingOnResumeIfPossible() {
        locationTrailWorkflowController.recenterRecordingOnResumeIfPossible()
    }

    private fun beginTrailRecording() {
        recordingLifecycleController.begin()
        if (recordingSession.isRecording) stopGpsReadinessUpdates()
    }

    private fun restoreActiveRecordingState() {
        RecordingForegroundService.clearStaleActiveRecordingIfNeeded(this)
        recordingLifecycleController.restoreActiveState()
    }

    private fun hasEnabledLocationProvider(): Boolean {
        return locationTrailWorkflowController.hasEnabledLocationProvider()
    }

    private fun hasEnabledGpsProvider(): Boolean {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
    }

    private fun showNoLocationProviderDialog() {
        showAppDialog("GPS Recording", "GPS is not enabled.", listOf("Enable GPS/location in Android Settings, then start recording again."))
    }

    private fun stopTrailRecording() {
        recordingLifecycleController.stop()
    }

    private fun applyMapGestureLock() {
        val gesturesEnabled = MapInteractionPolicy.gesturesEnabled(mapSettings.isInteractionLocked)
        map?.uiSettings?.apply {
            setScrollGesturesEnabled(gesturesEnabled)
            setZoomGesturesEnabled(gesturesEnabled)
            setRotateGesturesEnabled(gesturesEnabled)
            setTiltGesturesEnabled(gesturesEnabled)
        }
    }

    private fun recenterForActiveRecordingLock() {
        val location = locationTrailWorkflowController.latestFreshLocation() ?: latestKnownLocation ?: return
        recenterOnLocation(location)
    }

    private fun discardTrailRecording() =
        recordingPersistenceController.discard()

    private fun confirmDiscardTrailRecording() =
        recordingPersistenceController.confirmDiscard()

    private fun saveCurrentRecording() =
        recordingPersistenceController.saveCurrentRecording()

    private fun syncActiveRecordingFromServiceFile() =
        recordingPersistenceController.syncActiveRecordingFromServiceFile()

    private fun isFreshLocation(location: Location): Boolean =
        RecordingLocationPolicy.isFreshLocation(location.time)

    @Suppress("MissingPermission")
    private fun startSnailTrailUpdatesIfAllowed() {
        locationTrailWorkflowController.startSnailTrailUpdatesIfAllowed()
    }

    @Suppress("MissingPermission")
    private fun startGpsReadinessUpdatesIfNeeded() {
        if (recordingSession.isRecording || gpsReadyToStart()) return
        if (!permissionCoordinator.hasFineLocationPermission() || !hasEnabledLocationProvider()) return
        gpsReadinessLocationUpdateController.start()
    }

    private fun stopGpsReadinessUpdates() {
        gpsReadinessLocationUpdateController.stop()
    }

    private fun updateGpsReadinessLocation(location: Location) {
        latestKnownLocation = Location(location)
        updateCurrentLocationMarker(location)
        if (recenterWhenGpsFixArrives) {
            recenterWhenGpsFixArrives = false
            recenterOnLocation(location)
        }
        updateRecordingUi()
        updateCurrentGridRefOverlay()
        updateGoToOverlay()
        if (gpsReadyToStart()) stopGpsReadinessUpdates()
    }

    private fun applyMapOrientationMode(location: Location? = latestKnownLocation, zoom: Double? = null) {
        mapOrientationController.apply(
            map = map,
            mode = mapSettings.selectedOrientationMode,
            isFollowingUser = isFollowingUser,
            location = location,
            zoom = zoom,
        )
    }

    private fun stopSnailTrailUpdates() {
        locationTrailWorkflowController.stopSnailTrailUpdates()
    }

    private fun updateSnailTrailLocation(location: Location, updateGoTo: Boolean) {
        locationTrailWorkflowController.updateSnailTrailLocation(location, updateGoTo)
    }

    private fun appendBreadcrumbLocation(location: Location) {
        locationTrailWorkflowController.appendBreadcrumbLocation(location)
    }

    private fun refreshBreadcrumbTrailOverlay() {
        val mapLibre = map ?: return
        polylineLayerController.replaceBreadcrumbTrail(
            map = mapLibre,
            points = if (mapSettings.showsSnailTrail) breadcrumbTrailState.coordinates else emptyList(),
            color = withAlpha(markerColor("snailTrail"), 190),
            width = 4f,
        )
    }

    private fun refreshRecordingTrailOverlay() {
        val mapLibre = map ?: return
        polylineLayerController.replaceRecordingTrailSegments(
            map = mapLibre,
            segments = recordingSession.segments.map { segment -> segment.map { LatLng(it.latitude, it.longitude) } },
            color = markerColor("recordedTrack"),
            width = 4.5f,
        )
    }

    private fun updateRecordingStrip() {
        val values = RecordingDisplay.stripValues(
            distanceMeters = recordingSession.distanceMeters,
            durationMillis = recordingDurationMillis(),
            ascentMeters = recordingSession.ascentMeters,
            elevationMeters = recordingSession.currentElevationMeters,
            distanceFormatter = ::formattedDistance,
            durationFormatter = ::formatDuration,
            ascentFormatter = ::formattedRecordingAscent,
            elevationFormatter = ::formattedElevation,
        )
        recordingStripController.update(
            time = values.time,
            distance = values.distance,
            ascent = values.ascent,
            elevation = values.elevation,
            isRecording = recordingSession.isRecording && recordingSession.hasTrackPoints,
        )
        gpxHandlingDialogController.updateControls()
    }

    private fun updateRecordingUi() {
        updateRecordingStrip()
        updateRecordingRailButtonState()
        gpxHandlingDialogController.updateRecordingUi()
    }

    private fun recordingStatusText(): String =
        recordingStatusPresentation().text

    private fun recordingStatusPresentation(): RecordingStatusPresentation =
        RecordingDisplay.statusPresentation(
            state = recordingSession.state,
            gpsReadiness = recordingGpsReadiness(),
            hasTrackPoints = recordingSession.hasTrackPoints,
        )

    private fun recordingGpsReadiness(): RecordingGpsReadiness {
        if (!permissionCoordinator.hasFineLocationPermission() || !hasEnabledLocationProvider()) {
            return RecordingGpsReadiness(true, "GPS ready.")
        }
        val location = latestStartCandidateLocation()
        return RecordingDisplay.gpsReadiness(
            hasFreshLocation = location != null,
            horizontalAccuracyMeters = location?.accuracy?.takeIf { location.hasAccuracy() },
            provider = location?.provider,
            distanceFormatter = ::formattedDistance,
        )
    }

    private fun gpsReadyToStart(): Boolean {
        if (recordingSession.locations.isNotEmpty()) return true
        return recordingGpsReadiness().ready
    }

    private fun locationFromRecordingBroadcast(intent: Intent): Location? {
        if (!intent.hasExtra(RecordingForegroundService.EXTRA_LOCATION_LATITUDE) ||
            !intent.hasExtra(RecordingForegroundService.EXTRA_LOCATION_LONGITUDE)
        ) {
            return null
        }
        return Location(intent.getStringExtra(RecordingForegroundService.EXTRA_LOCATION_PROVIDER) ?: LocationManager.GPS_PROVIDER).apply {
            latitude = intent.getDoubleExtra(RecordingForegroundService.EXTRA_LOCATION_LATITUDE, 0.0)
            longitude = intent.getDoubleExtra(RecordingForegroundService.EXTRA_LOCATION_LONGITUDE, 0.0)
            time = intent.getLongExtra(RecordingForegroundService.EXTRA_LOCATION_TIME, System.currentTimeMillis())
            val accuracy = intent.getFloatExtra(RecordingForegroundService.EXTRA_LOCATION_ACCURACY, Float.NaN)
            if (!accuracy.isNaN()) this.accuracy = accuracy
        }
    }

    private fun recordingDurationMillis(): Long =
        recordingSession.durationMillis()

    private fun formatDuration(durationMillis: Long): String =
        AppFormatters.duration(durationMillis)

    private fun showSavedGpxFilesDialog() {
        savedGpxFilesDialogController.show { latestPanelDialog = it }
    }

    private fun refreshSavedGpxFilesDialog() {
        savedGpxFilesDialogController.refresh { latestPanelDialog = it }
    }

    private fun showWaypointsDialog() {
        waypointsDialogController.show { latestPanelDialog = it }
    }

    private fun dismissWaypointsDialog() {
        waypointsDialogController.dismiss()
    }

    private fun dismissGpxHandlingDialog() {
        gpxHandlingDialogController.dismiss()
    }

    private fun nearestHundredStatusText(): String {
        return nearestHundredState.statusText()
    }

    private fun configureNearestHundredFromCurrentPosition() =
        nearestHundredWorkflowController.configureFromCurrentPosition()

    private fun configureNearestHundredFromMapCenter() =
        nearestHundredWorkflowController.configureFromMapCenter()

    private fun promptNearestHundredGridReference() =
        nearestHundredWorkflowController.promptGridReference()

    private fun updateNearestHundredStatusView() {
        nearestHundredStatusView?.apply {
            text = nearestHundredStatusText()
            setTextColor(if (nearestHundredState.isConfigured) Color.rgb(30, 126, 52) else Color.rgb(190, 36, 32))
        }
        nearestHundredUnsetView?.visibility = if (nearestHundredState.isConfigured) View.VISIBLE else View.GONE
    }

    private fun confirmClearNearestHundredConfiguration() =
        nearestHundredWorkflowController.confirmClear()

    private fun showMapPointActions(coordinate: LatLng) {
        mapPointActionsController.show(coordinate, selectedMapPointReference(coordinate))
    }

    private fun moveToWaypoint(waypoint: SavedWaypoint) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(waypoint.coordinate, maximumUsableZoom))
    }

    private fun startGoTo(waypoint: SavedWaypoint) {
        startGoToTarget(GoToTargetFactory.waypointTarget(waypoint, savedWaypointWorkflowController.subtitle(waypoint))) {
            moveToWaypoint(waypoint)
        }
    }

    private fun startGoTo(coordinate: LatLng) {
        val reference = selectedMapPointReference(coordinate)
        startGoToTarget(GoToTargetFactory.selectedMapPointTarget(coordinate, reference)) {
            map?.animateCamera(CameraUpdateFactory.newLatLngZoom(coordinate, maximumUsableZoom))
        }
    }

    private fun startGoToTarget(target: GoToTarget, focusTarget: () -> Unit) {
        goToWorkflowController.start(target, focusTarget)
    }

    private fun selectedMapPointReference(coordinate: LatLng): String =
        MapPointDisplay.referenceText(
            latitude = coordinate.latitude,
            longitude = coordinate.longitude,
            gridReferenceForCoordinate = ::worldwideCoordinateReference,
        )

    private fun reloadSavedWaypointMarkers() =
        savedWaypointWorkflowController.reloadMarkers()

    private fun showSearchDialog() {
        searchChromeController.toggle(expanded = true)
    }

    private fun toggleSearchTool(expanded: Boolean = !searchChromeController.isExpanded()) {
        searchChromeController.toggle(expanded)
    }

    private fun selectSearchSuggestion(suggestion: SearchSuggestion) {
        searchSelectionController.select(suggestion)
    }

    private fun showAboutDialog() = showPanelDialog("About BareGPS") {
        aboutDialogBuilder.build(this)
    }

    private fun showCachingDialog() {
        cachingDialogController.show { latestPanelDialog = it }
    }

    private fun showOpenBareMapDownloads() {
        latestPanelDialog?.dismiss()
        WorldwideMapDownloadsDialog(
            context = this,
            manager = worldwideMapManager,
            panelDialogHost = panelDialogHost,
            onShowRegion = ::showWorldwideMapRegion,
        ).show()
    }

    private fun showWorldwideMapRegion(region: WorldwideMapRegion) {
        mapSettings.selectedLayerName = "OpenBareMap"
        appPreferences.saveSelectedLayerName(mapSettings.selectedLayerName)
        val opening = region.openingView()
        map?.cameraPosition = org.maplibre.android.camera.CameraPosition.Builder()
            .target(LatLng(opening.latitude, opening.longitude))
            .zoom(opening.zoom)
            .build()
        mapWorkflowController.applySelectedLayer()
    }

    private fun showFiltersDialog(): Unit = showPanelDialog("Hill Filters") {
        val views = filterDialogBuilder.build(
            parent = this,
            selectedSchema = hillFilterState.selectedSchema,
            classificationSections = classificationSections(),
            heightBandOptions = heightBandOptions(),
            selectedClassificationCodes = hillFilterState.selectedClassificationCodes,
            selectedHeightBandIds = hillFilterState.selectedHeightBandIds,
            isNearestHundredConfigured = nearestHundredState.isConfigured,
            addSchemaSegmented = { filterSchemaSegmented() },
            onClassificationSelected = hillFilterWorkflowController::selectClassification,
            onHeightBandSelected = hillFilterWorkflowController::selectHeightBand,
            onShare = { hillExportWorkflowController.showFilteredListShareDialog() },
        )
        filterDialogCountLabel = views.countLabel
        filterDialogShareLabel = views.shareLabel
        updateFilterDialogLabels()
    }

    private fun showNearestHundredSetupDialog(): Unit = showPanelDialog("Nearest 100") {
        nearestHundredDialogBuilder.buildSetup(
            parent = this,
            statusText = nearestHundredStatusText(),
            onSetFromCurrentPosition = ::configureNearestHundredFromCurrentPosition,
            onSetFromMapCentre = ::configureNearestHundredFromMapCenter,
            onSetFromGridReference = ::promptNearestHundredGridReference,
        )
    }

    private fun showGpxDialog() {
        startGpsReadinessUpdatesIfNeeded()
        gpxHandlingDialogController.show(
            onShown = { latestPanelDialog = it },
            onVisible = {
                gpxHandlingDialogController.updateControls()
                startGpsReadinessUpdatesIfNeeded()
            },
            onDismiss = ::stopGpsReadinessUpdates,
        )
    }

    private fun showFilesDialog() = showPanelDialog("Files") {
        filesDialogBuilder.build(
            parent = this,
            hasImportedGpx = importedGpxWorkflowController.hasImportOnMap(),
            onImportGpx = {
                latestPanelDialog?.dismiss()
                launchGpxImport()
            },
            onSavedGpxFiles = {
                latestPanelDialog?.dismiss()
                showSavedGpxFilesDialog()
            },
            onSaveImportedGpx = {
                latestPanelDialog?.dismiss()
                importedGpxWorkflowController.saveCurrentImport()
            },
            onClearImportedGpx = {
                latestPanelDialog?.dismiss()
                importedGpxWorkflowController.clear()
            },
            onWaypointCollections = {
                latestPanelDialog?.dismiss()
                showWaypointCollections()
            },
            onWaypoints = {
                latestPanelDialog?.dismiss()
                showWaypointsDialog()
            },
        )
    }

    private fun recordingActions(): List<RecordingAction> =
        recordingActionFactory.actions()

    private fun launchGpxImport() {
        importsWaypointCollection = false
        gpxImportLauncher.launch(arrayOf("application/gpx+xml", "application/xml", "text/xml", "*/*"))
    }

    private fun launchWaypointCollectionImport() {
        importsWaypointCollection = true
        gpxImportLauncher.launch(arrayOf("application/gpx+xml", "application/xml", "text/xml", "*/*"))
    }

    private fun importWaypointCollection(uri: android.net.Uri) {
        gpxImportManager.importFromUri(uri).onSuccess { result ->
            if (result.imported.waypoints.isEmpty()) {
                showAppDialog("No Waypoints Found", "Choose a GPX file containing waypoint entries.", emptyList())
                return@onSuccess
            }
            promptText("Name Waypoint Collection", result.displayName, "Import") { name ->
                val now = System.currentTimeMillis()
                waypointCollectionStore.add(WaypointCollection(
                    id = java.util.UUID.randomUUID().toString(),
                    name = name.trim().ifBlank { result.displayName },
                    waypoints = result.imported.waypoints.map { point ->
                        SavedWaypoint(java.util.UUID.randomUUID().toString(), point.name, point.coordinate.latitude, point.coordinate.longitude, now)
                    },
                ))
                reloadSavedWaypointMarkers()
                showWaypointCollections()
            }
        }.onFailure { error ->
            showAppDialog("GPX Import Failed", error.localizedMessage ?: "Unable to import selected file.", emptyList())
        }
    }

    private fun showWaypointCollections() {
        val collections = waypointCollectionStore.collections()
        latestPanelDialog = panelDialogHost.showActionDialog(
            title = "Waypoint Collections",
            message = "Import GPX waypoints as a named collection. Display all collections or choose one.",
            actions = listOf(
                PanelDialogAction("Import Collection from GPX") { launchWaypointCollectionImport() },
                PanelDialogAction(if (waypointCollectionStore.showsAll()) "Showing All Collections" else "Show All Collections") {
                    waypointCollectionStore.showAll()
                    reloadSavedWaypointMarkers()
                },
            ) + collections.map { collection ->
                PanelDialogAction("${collection.name} (${collection.waypoints.size})") { showCollectionActions(collection) }
            } + PanelDialogAction("Done", PanelDialogActionRole.Cancel) {},
        )
    }

    private fun showCollectionActions(collection: WaypointCollection) {
        latestPanelDialog = panelDialogHost.showActionDialog(
            title = collection.name,
            actions = listOf(
                PanelDialogAction("View Waypoints") { showCollectionWaypoints(collection) },
                PanelDialogAction("Export GPX") { exportWaypointCollection(collection) },
                PanelDialogAction("Show This Collection") {
                    waypointCollectionStore.showOnly(collection.id)
                    reloadSavedWaypointMarkers()
                    collection.waypoints.firstOrNull()?.let { map?.animateCamera(CameraUpdateFactory.newLatLngZoom(it.coordinate, 12.0)) }
                },
                PanelDialogAction("Rename") {
                    promptText("Rename Collection", collection.name, "Save") { name ->
                        if (name.isNotBlank()) waypointCollectionStore.rename(collection.id, name.trim())
                        reloadSavedWaypointMarkers()
                        showWaypointCollections()
                    }
                },
                PanelDialogAction("Delete Collection", PanelDialogActionRole.Destructive) { confirmDeleteCollection(collection) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun showCollectionWaypoints(collection: WaypointCollection) {
        latestPanelDialog = panelDialogHost.showActionDialog(
            title = collection.name,
            message = if (collection.waypoints.isEmpty()) "No waypoints in this collection." else null,
            actions = collection.waypoints.map { waypoint ->
                PanelDialogAction(waypoint.name) { showCollectionWaypointActions(collection, waypoint) }
            } + PanelDialogAction("Done", PanelDialogActionRole.Cancel) {},
        )
    }

    private fun showCollectionWaypointActions(collection: WaypointCollection, waypoint: SavedWaypoint) {
        val reference = WorldwideCoordinates.reference(waypoint.latitude, waypoint.longitude, appPreferences).orEmpty()
        latestPanelDialog = panelDialogHost.showActionDialog(
            title = waypoint.name,
            message = listOf(collection.name, reference).filter(String::isNotBlank).joinToString("\n"),
            actions = listOf(
                PanelDialogAction("Go To") {
                    startGoToTarget(GoToTarget(waypoint.name, reference, waypoint.coordinate)) {
                        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(waypoint.coordinate, 14.0))
                    }
                },
                PanelDialogAction("Rename") {
                    promptText("Rename Waypoint", waypoint.name, "Save") { name ->
                        if (name.isNotBlank()) waypointCollectionStore.updateWaypoint(collection.id, waypoint.copy(name = name.trim()))
                        reloadSavedWaypointMarkers()
                        showCollectionWaypoints(waypointCollectionStore.collections().first { it.id == collection.id })
                    }
                },
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) {
                    waypointCollectionStore.deleteWaypoint(collection.id, waypoint.id)
                    reloadSavedWaypointMarkers()
                    waypointCollectionStore.collections().firstOrNull { it.id == collection.id }?.let(::showCollectionWaypoints)
                },
                PanelDialogAction("Manage Collection") { showCollectionActions(collection) },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun confirmDeleteCollection(collection: WaypointCollection) {
        latestPanelDialog = panelDialogHost.showActionDialog(
            title = "Delete ${collection.name}?",
            message = "Remove this collection from the app? The original GPX file is kept.",
            actions = listOf(
                PanelDialogAction("Delete", PanelDialogActionRole.Destructive) {
                    waypointCollectionStore.delete(collection.id)
                    reloadSavedWaypointMarkers()
                    showWaypointCollections()
                },
                PanelDialogAction("Cancel", PanelDialogActionRole.Cancel) {},
            ),
        )
    }

    private fun exportWaypointCollection(collection: WaypointCollection) {
        val directory = File(getExternalFilesDir(null), "Exports").apply { mkdirs() }
        val file = File(directory, "Waypoints-${collection.id}.gpx")
        val imported = GpxImport(
            waypoints = collection.waypoints.map { GpxWaypoint(it.name, it.coordinate) },
            trackSegments = emptyList(),
            encounteredContent = true,
        )
        file.writeText(GpxAndroidAdapter.importedXml(imported, collection.name))
        exportSharer.shareExistingFile(file, "application/gpx+xml", "Could not export this waypoint collection.")
    }

    private fun promptText(title: String, initial: String, confirmTitle: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply { setText(initial); selectAll(); setSingleLine(true) }
        latestPanelDialog = panelDialogHost.showInputDialog(
            title = title,
            input = input,
            primaryTitle = confirmTitle,
            onPrimary = { onConfirm(input.text.toString()) },
        )
    }

    private fun refreshGpxHandlingDialogIfOpen() {
        startGpsReadinessUpdatesIfNeeded()
        gpxHandlingDialogController.refreshIfOpen(
            onVisible = {
                gpxHandlingDialogController.updateControls()
                startGpsReadinessUpdatesIfNeeded()
            },
        )
    }

    private fun showWeatherDialog() {
        weatherDialogController.show()
    }

    private fun showLogRegisterDialog() {
        logRegisterDialogController.show()
    }

    private fun showLogRegisterSearchDialog() {
        logRegisterDialogController.showSearch()
    }

    private fun logRegisterPeaks(): List<Peak> {
        return LogRegisterSorter.sortedPeaks(
            peaks = data.peaks,
            query = logRegisterQuery,
            loggedPeakIds = loggedPeakState.ids,
        )
    }

    private fun currentHillFilterDescription(): String {
        return HillFilterDescription.current(
            schema = hillFilterState.selectedSchema,
            selectedClassificationCodes = hillFilterState.selectedClassificationCodes,
            selectedHeightBandIds = hillFilterState.selectedHeightBandIds,
            heightBandTitlesById = heightBandOptions().associate { it.id to it.title },
        )
    }

    private fun orderedClassificationCodes(peak: Peak): List<String> {
        return HillClassificationOrdering.orderedCodes(
            codes = classificationCodes(peak),
            preferredOrder = filterOptions().map { it.code },
        )
    }

    private fun showSettingsDialog() = settingsDialogController.show()

    private fun selectCoordinateSystem(system: GridCoordinateSystem?) {
        appPreferences.saveCoordinateSystem(system)
        updateCurrentGridRefOverlay()
        reloadSavedWaypointMarkers()
    }

    private fun showGoToCoordinatesDialog() {
        val centre = map?.cameraPosition?.target ?: LatLng(53.35, -6.26)
        val initialSystem = appPreferences.loadCoordinateSystem()
            ?: GridCoordinateFormatter.usageContext(GeoPoint(centre.latitude, centre.longitude)).preferredSystem
        showPanelDialog("GoTo Grid Reference") {
            goToCoordinatesDialogBuilder.build(this, initialSystem) { parsed ->
                latestPanelDialog?.dismiss()
                val coordinate = LatLng(parsed.coordinate.latitude, parsed.coordinate.longitude)
                startGoToTarget(
                    GoToTarget("Selected Coordinates", parsed.displayString, coordinate, showsMapMarker = true),
                ) {
                    map?.animateCamera(CameraUpdateFactory.newLatLngZoom(coordinate, 14.0.coerceAtMost(maximumUsableZoom)))
                }
            }
        }
    }

    private fun showLayerDialog() {
        val centre = map?.cameraPosition?.target
        val coveringRegion = centre?.let { worldwideMapManager.regionCovering(it.latitude, it.longitude) }
        val coveringTitle = coveringRegion?.title
        val openBareMapTitle = MapLayerDisplay.openBareMapTitle(
            hasInstalledRegions = worldwideMapManager.installedRegions().isNotEmpty(),
            selectedLayerName = mapSettings.selectedLayerName,
            coveringRegionTitle = coveringTitle,
        )
        showPanelDialog("Map Layer") {
            mapLayerDialogBuilder.build(
                parent = this,
                selectedLayerName = { mapSettings.selectedLayerName },
                currentDescription = MapLayerDisplay.currentDescription(mapSettings.selectedLayerName, coveringTitle),
                openBareMapTitle = openBareMapTitle,
                onSelected = { option ->
                    mapSettings.selectedLayerName = option
                    appPreferences.saveSelectedLayerName(mapSettings.selectedLayerName)
                    applySelectedLayer()
                    latestPanelDialog?.dismiss()
                },
            )
        }
    }

    private fun showAppDialog(title: String, subtitle: String, body: List<String>) {
        latestPanelDialog = panelDialogHost.showMessageDialog(title, subtitle, body)
    }

    private fun showExportPreparingDialog(fileName: String) {
        exportPreparingDialog?.dismiss()
        exportPreparingDialog = panelDialogHost.showLoadingDialog(
            title = "Preparing Share",
            message = ExportDisplay.preparingMessage(fileName),
        )
    }

    private fun dismissExportPreparingDialog() {
        exportPreparingDialog?.dismiss()
        exportPreparingDialog = null
    }

    private fun showPanelDialog(title: String, build: LinearLayout.() -> Unit) {
        latestPanelDialog = panelDialogHost.showPanelDialog(title = title, build = build)
    }

    private fun AlertDialog.showWithCenteredDone(): AlertDialog {
        return panelDialogHost.showWithCenteredDone(this)
    }

    private fun LinearLayout.markerColorRow(groupTitle: String, option: MarkerColorOption) {
        settingsControlBuilder.markerColorRow(
            parent = this,
            groupTitle = groupTitle,
            option = option,
            palette = markerColorState.palette(),
            selectedColor = markerColor(option.id),
            swatchBackground = ::swatchBackground,
            onSelected = { color ->
                markerColorState.select(option.id, color, appPreferences)
                mapOverlayRefreshController.refreshMarkerColors()
                mapOverlayRefreshController.refreshTrackColors()
            },
        )
    }

    private fun LinearLayout.mapOrientationSegmented() {
        val modes = MapOrientationMode.entries
        settingsControlBuilder.segmented(
            parent = this,
            options = modes,
            selected = mapSettings.selectedOrientationMode,
            title = { it.title },
            onSelected = { mode ->
                settingsWorkflowController.selectMapOrientationMode(mode)
                mapOrientationDescriptionView?.text = mapSettings.selectedOrientationMode.description
            },
        )
    }

    private fun LinearLayout.gridOpacitySegmented() {
        settingsControlBuilder.segmented(
            parent = this,
            options = GridOpacity.entries,
            selected = mapSettings.gridOpacity,
            title = { it.title },
            onSelected = settingsWorkflowController::selectGridOpacity,
        )
    }

    private fun LinearLayout.startPlaceRouteLengthSegmented() {
        val filters = StartPlaceRouteLengthFilter.entries
        settingsControlBuilder.segmented(
            parent = this,
            options = filters,
            selected = startPlaceFilterState.routeLengthFilter,
            title = { it.title },
            onSelected = { filter ->
                settingsWorkflowController.selectStartPlaceRouteLengthFilter(filter)
            },
        )
    }

    private fun LinearLayout.trackRecordingQualitySegmented() {
        val qualities = TrackRecordingQuality.entries
        settingsControlBuilder.segmented(
            parent = this,
            options = qualities,
            selected = appSelectionState.trackRecordingQuality,
            title = { it.title },
            onSelected = { quality ->
                settingsWorkflowController.selectTrackRecordingQuality(quality)
                trackRecordingDescriptionView?.text = appSelectionState.trackRecordingQuality.description
            },
        )
    }

    private fun recordingMetricRows(): List<RecordingMetricRow> =
        recordingMetricRowFactory.rows()

    private fun LinearLayout.filterSchemaSegmented() {
        filterSchemaSegmented(hillFilterState.selectedSchema) { schema ->
            hillFilterWorkflowController.selectSchema(schema)
        }
    }

    private fun LinearLayout.summarySchemaSegmented() {
        filterSchemaSegmented(appSelectionState.summarySchema) { schema ->
            appSelectionState.selectSummarySchema(schema, appPreferences)
            logRegisterDialogBuilder.updateSummary(logSummaryText())
        }
    }

    private fun LinearLayout.filterSchemaSegmented(selectedSchema: FilterSchema, onSelected: (FilterSchema) -> Unit) {
        settingsControlBuilder.segmented(
            parent = this,
            options = FilterSchema.entries,
            selected = selectedSchema,
            title = { it.title },
            onSelected = onSelected,
        )
    }

    private fun observeOfflineRegion(region: OfflineRegion, id: String) {
        offlineRegionDownloadObserver.observe(region, id)
    }

    private fun clearActiveOfflineRegionIfMatches(region: OfflineRegion) {
        if (activeOfflineRegion?.id == region.id) activeOfflineRegion = null
    }

    private fun refreshOfflineRegionInventory() {
        offlineRegionInventoryController.refresh()
    }

    private fun refreshCachedAreaBorders() {
        val mapLibre = map ?: return
        polylineLayerController.replaceCachedAreaOverlays(
            map = mapLibre,
            areas = cachedOfflineAreaState.areas,
            hatchColor = withAlpha(green, 112),
            borderColor = withAlpha(green, 190),
            hatchWidth = 1.45f,
            borderWidth = 2.7f,
        )
    }

    private fun formatByteCount(bytes: Long): String =
        android.text.format.Formatter.formatFileSize(this, bytes.coerceAtLeast(0L))

    private fun showCacheProgress(text: String) {
        cacheProgressOverlayController.showTransient(
            text = text,
            hasActiveDownload = { activeOfflineRegion != null },
        )
    }

    private fun refreshCachingDialogIfOpen() {
        cachingDialogController.refreshIfOpen { latestPanelDialog = it }
    }

    private fun updateCacheProgressOverlay(area: CachedOfflineArea?) {
        cacheProgressOverlayController.update(area, ::formatByteCount)
    }

    private fun updateHillCount() {
        updateCurrentGridRefOverlay()
    }

    private fun updateFilterDialogLabels() {
        val count = filteredPeaks().size
        filterDialogCountLabel?.text = FilterDialogDisplay.countText(hillFilterState.selectedSchema, count)
        filterDialogShareLabel?.text = FilterDialogDisplay.shareText(count)
    }

    private fun updateCurrentGridRefOverlay() {
        if (!::currentGridRefLabel.isInitialized) return
        mapStatusOverlayController.updateStatus(
            label = currentGridRefLabel,
            hillCount = filteredPeaks().size,
            currentLocation = latestKnownLocation,
            indicatedCoordinate = map?.cameraPosition?.target,
            gridReference = ::worldwideCoordinateReference,
            distanceText = ::formattedDistance,
        )
    }

    private fun worldwideCoordinateReference(latitude: Double, longitude: Double): String? =
        WorldwideCoordinates.reference(latitude, longitude, appPreferences)

    private fun clampMapZoomIfNeeded() {
        val mapLibre = map ?: return
        val zoom = mapLibre.cameraPosition.zoom
        if (zoom <= maximumUsableZoom) return
        mapLibre.animateCamera(CameraUpdateFactory.zoomTo(maximumUsableZoom))
    }

    private fun updateZoomSliderFromMap() {
        zoomSliderController.updateFromMap()
    }

    private fun updateScaleBarOverlay() {
        val width = rootContainer.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
        val height = rootContainer.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
        scaleBarController.update(map, width, height)
    }

    private fun filteredPeaks(): List<Peak> =
        hillFilterEvaluator.filteredPeaks(hillFilterState)

    private fun focusSearchResult(rawQuery: String) {
        searchSuggestionProvider.search(rawQuery, limit = 1) { suggestions, error ->
            val suggestion = suggestions.firstOrNull()
            when {
                suggestion != null -> selectSearchSuggestion(suggestion)
                error != null -> showAppDialog("Search", error, emptyList())
                else -> showAppDialog("Search", "No places found", listOf("Try adding a country or nearby town."))
            }
        }
    }

    private fun toggleLoggedPeak(peak: Peak) {
        loggedPeakState.toggle(peak.mvIndex, appPreferences)
        mapOverlayRefreshController.refreshPeakMarkers()
        showLogRegisterDialog()
    }

    private fun startGoTo(peak: Peak) {
        startGoToTarget(GoToTargetFactory.peakTarget(peak, ::formattedCompactElevation, ::gridReferenceText)) {
            map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(peak.latitude, peak.longitude), 14.5))
        }
    }

    @Suppress("MissingPermission")
    private fun updateLatestKnownLocation() {
        locationTrailWorkflowController.updateLatestKnownLocation()
    }

    private fun updateGoToOverlay() {
        goToWorkflowController.updateOverlay()
    }

    private fun updateGoToPointPill(target: GoToTarget?, location: Location?) {
        if (!::goToPointPill.isInitialized) return
        if (target?.showsMapMarker != true) {
            goToPointPill.root.visibility = View.GONE
            hiddenGoToPointPillKey = null
            return
        }
        val pillKey = goToPointPillKey(target)
        if (hiddenGoToPointPillKey == pillKey) {
            goToPointPill.root.visibility = View.GONE
            return
        }
        goToPointPill.label.text = GoToDisplay.pointPillText(
            current = location?.let { ie.baregps.worldwide.core.GeoPoint(it.latitude, it.longitude) },
            target = target,
            distanceText = ::formattedDistance,
            bearingText = ::formattedBearing,
        )
        goToPointPill.label.setTextColor(markerColor("goToLine"))
        goToPointPill.closeButton.setOnClickListener {
            hiddenGoToPointPillKey = pillKey
            goToPointPill.root.visibility = View.GONE
        }
        goToPointPill.root.visibility = View.VISIBLE
        goToPointPill.root.requestLayout()
    }

    private fun goToPointPillKey(target: GoToTarget): String =
        listOf(target.title, target.subtitle, target.coordinate.latitude, target.coordinate.longitude).joinToString("|")

    private fun handleGoToLineTap(coordinate: LatLng): Boolean {
        return goToWorkflowController.handleLineTap(coordinate)
    }

    private fun showGoToLineDialog() {
        goToLineDialogController.show()
    }

    private fun clearGoToTarget() {
        goToWorkflowController.clearTarget()
    }

    @Suppress("MissingPermission")
    private fun startGoToLocationUpdates() {
        goToWorkflowController.startLocationUpdates()
    }

    private fun stopGoToLocationUpdates() {
        goToWorkflowController.stopLocationUpdates()
    }

    private fun openUri(uri: String) {
        externalLinkLauncher.openUri(uri)
    }

    private fun providerColor(provider: StartPlaceProvider): Int =
        AppPalette.markerOptionIdForProvider(provider)?.let(::markerColor) ?: Color.GRAY

    private fun markerColor(optionID: String): Int =
        markerColorState.color(optionID)

    private fun defaultMarkerColor(optionID: String): Int =
        AppPalette.defaultMarkerColor(optionID, blue = blue, green = green, orange = orange)

    private fun expandedClassificationText(peak: Peak): String? =
        HillClassificationDisplay.cardText(orderedClassificationCodes(peak))

    private fun saveCurrentFilterSelections() {
        hillFilterState.save(appPreferences)
        updateFilterRailButtonState()
    }

    private fun updateFilterRailButtonState() {
        rightRailController.updateFilter(hillFilterState.hasActiveFilter)
    }

    private fun logSummaryText(): String {
        return LogSummaryBuilder.summaryText(
            schema = appSelectionState.summarySchema,
            peaks = data.peaks,
            loggedPeakIds = loggedPeakState.ids,
            classificationSections = classificationSections(),
            heightBandOptions = heightBandOptions(),
            classificationCodes = ::classificationCodes,
        )
    }

    private fun applySelectedLayer() {
        mapWorkflowController.applySelectedLayer()
    }

    private fun resetAttributionLabel() {
        if (::attributionLabel.isInitialized) {
            attributionLabel.text = "i"
        }
    }

    private fun refreshMapOverlaysAfterStyleLoad(mapLibreMap: MapLibreMap) {
        mapOverlayRefreshController.refreshAfterStyleLoad(mapLibreMap)
    }

    private fun applyIrishGridVisibility() {
        mapWorkflowController.applyIrishGridVisibility()
    }

    private fun applyGridOpacity() {
        recordingStripController.applyGridOpacity()
        if (::currentGridRefLabel.isInitialized) {
            currentGridRefLabel.background = roundedRect(
                Color.argb(mapSettings.gridOpacity.backgroundAlpha, 255, 255, 255),
                dp(10).toFloat(),
            )
        }
    }

    private fun applyOpenBareMapDetailVisibility() {
        mapWorkflowController.applyOpenBareMapDetailVisibility(mapSettings.visibleOpenBareMapDetails)
    }

    private fun classificationSections(): List<ClassificationSection> =
        hillFilterEvaluator.classificationSections()

    private fun filterOptions(): List<FilterOption> =
        hillFilterEvaluator.filterOptions()

    private fun heightBandOptions(): List<HeightBandOption> =
        hillFilterEvaluator.heightBandOptions()

    private fun classificationCodes(peak: Peak): Set<String> =
        hillFilterEvaluator.classificationCodes(peak)

    private fun startPlaceSelectionKey(start: StartPlace): String =
        listOf(start.provider.title, start.startNumber, start.gridReference, start.latitude, start.longitude)
            .joinToString("|")

    private fun roundedRect(color: Int, radius: Float) =
        AppDrawables.roundedRect(color, radius)

    private fun borderRect(color: Int, border: Int, width: Float, radius: Float) =
        AppDrawables.borderRect(color, border, width, radius)

    private fun swatchBackground(color: Int, selected: Boolean) =
        AppDrawables.swatchBackground(color, selected, selectedStrokePx = dp(2), normalStrokePx = dp(1))

    private fun withAlpha(color: Int, alpha: Int): Int =
        AppDrawables.withAlpha(color, alpha)

    private fun attributionButtonBackground() =
        AppDrawables.attributionButtonBackground(strokePx = dp(2))

    private fun ovalColor(color: Int) =
        AppDrawables.ovalColor(color)

    private fun dp(value: Int): Int = (value * compactUiScale * resources.displayMetrics.density).roundToInt()
    private fun dp(value: Float): Float = value * compactUiScale * resources.displayMetrics.density

    override fun onStart() {
        super.onStart()
        mapView.onStart()
        worldwideMapManager.startMonitoring()
        val filter = IntentFilter(RecordingForegroundService.ACTION_POINT_RECORDED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(recordingPointReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(recordingPointReceiver, filter)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        restoreActiveRecordingState()
        recenterRecordingOnResumeIfPossible()
        if (::mapView.isInitialized) refreshOfflineRegionInventory()
        startSnailTrailUpdatesIfAllowed()
        if (goToSessionState.isActive) startGoToLocationUpdates()
    }
    override fun onPause() {
        stopGoToLocationUpdates()
        stopSnailTrailUpdates()
        stopGpsReadinessUpdates()
        mapView.onPause()
        super.onPause()
    }
    override fun onStop() {
        runCatching { unregisterReceiver(recordingPointReceiver) }
        worldwideMapManager.stopMonitoring()
        mapView.onStop()
        super.onStop()
    }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onDestroy() {
        // GPX recording is owned by the foreground service and must survive Activity teardown.
        stopGoToLocationUpdates()
        stopSnailTrailUpdates()
        stopGpsReadinessUpdates()
        mapCoverageGeneration++
        mapStyleRequestGeneration++
        mapCoverageHandler.removeCallbacksAndMessages(null)
        mapCoverageExecutor.execute { mapStyleResolver.stop() }
        mapCoverageExecutor.shutdown()
        worldwideMapManager.close()
        searchSuggestionProvider.close()
        mapView.onDestroy()
        super.onDestroy()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
