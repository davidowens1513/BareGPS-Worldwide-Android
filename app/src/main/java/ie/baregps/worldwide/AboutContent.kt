package ie.baregps.worldwide

data class AboutLink(val label: String, val url: String, val prefix: String = "")
data class AboutTextSection(
    val title: String,
    val paragraphs: List<String>,
    val imageResourceName: String? = null,
    val warningText: String? = null,
    val bottomLink: AboutLink? = null,
)
data class AboutMenuItem(val icon: RailIcon, val title: String, val detail: String)

object AboutContent {
    val overview = AboutTextSection("Overview", listOf(
        "BareGPS helps you record and navigate walks anywhere in the world.",
        "The app provides full GPX recording, importing, Go-To and saving and exporting/sharing facilities.",
        "It provides an optional bespoke hiking-focused layer (OpenBareMap - certain regions only) to ensure coverage in areas of reduced cellular signal, as well as providing caching to allow offline access to OpenTopoMap or Satellite layers.",
        "This is free software. Comments and requests are welcome.",
    ))

    val features = AboutTextSection("Features", listOf(
        "The app allows you to:",
        "• import, record, save, reopen, and share GPX tracks, with selectable recording detail levels.",
        "• access an optional offline-safe Hiking map (OpenBareMap), with regional downloads available in Settings.",
        "• cache the visible map area (OpenTopoMap or Satellite) for offline use, with saved cache sizes, statuses, retry/resume support, and reusable named cached areas.",
        "• switch between north-up and heads-up map orientation, with a live position and heading indicator on the map.",
        "• customise waypoint marker colours and recorded and imported track colours.",
        "• use metric units throughout.",
        "• search the map for worldwide places such as towns, villages, and cities. Place search requires an internet connection.",
        "• use Go To for a selected waypoint to open a live compass with distance, direction and heading, while also showing a persistent guidance line on the map. Go To is also operable to a randomly chosen location by using a long press on the map.",
        "• a long press on the map also offers the option of creating a personal waypoint. These can be saved, and are displayed on map using a user defined colour. Tapping them offers the choice of Go To, rename, delete or cancel.",
        "• import named waypoint collections from GPX files, display all collections or one selected collection, and manage or export their waypoints.",
    ))

    val recording = AboutTextSection("GPS Recording", listOf(
        "Metrics Grid",
        "The map uses a compact live metrics grid while GPX recording is active.",
        "Recording controls",
        "Tap the play button in the right column to open GPS Handling. It contains the recording controls and the full live metrics grid. Use Files to import or manage GPX files.",
        "Using Recording Controls",
        "Tap Start to begin a recording and Stop to pause it. Tap Resume to continue the same recording, Save to keep it on your device, or Discard to delete it. Saved recordings are available under Files → Saved GPX Files.",
    ))

    val menuItems = listOf(
        AboutMenuItem(RailIcon.Search, "Search", "Search worldwide places using Geoapify. Suggestions appear after you type three characters and pause briefly, or immediately when you tap Search. A network connection is required. If Geoapify's daily allowance has been reached, the app automatically tries Android place search."),
        AboutMenuItem(RailIcon.Pin, "Go To Coordinates", "Use the destination-pin button directly below Search to open GoTo Grid Reference. Enter a reference, choose its grid format from the dropdown beneath the entry box, then tap Go To. The selected format is shown on the dropdown. Works without an internet connection."),
        AboutMenuItem(RailIcon.Question, "About", "Open app information, data credits, safety notes and this menu guide."),
        AboutMenuItem(RailIcon.Gear, "Settings", "App Customisation"),
        AboutMenuItem(RailIcon.Folder, "Files", "Import and manage GPX files, saved walks, personal waypoints and named waypoint collections."),
        AboutMenuItem(RailIcon.Drive, "Cache", "Save visible map areas for offline use and manage saved cached areas."),
        AboutMenuItem(RailIcon.Play, "GPS Handling", "Start, stop, resume, save or discard a recording and see live metrics."),
        AboutMenuItem(RailIcon.Layers, "Map Layer", "Switch between OpenTopoMap, OpenBareMap, OpenStreetMap and satellite map layers."),
        AboutMenuItem(RailIcon.North, "Orientation", "Reset the map to north-up; heads-up mode is changed in Settings."),
        AboutMenuItem(RailIcon.Scope, "Recenter", "Return the map to your current location."),
    )

    val postMenuSections = listOf(
        AboutTextSection("Files", listOf(
            "Tap the folder icon to open the Files dialog. GPX Files contains Import GPX Track and Saved GPX Files. Displayed GPX contains Save Imported GPX and Clear Imported GPX. Waypoints contains Import Waypoint Collections, Waypoint Collections and My Waypoints.",
        )),
        AboutTextSection("Coordinates", listOf(
            "In Settings, Grid Reference offers Automatic, Irish Grid, British National Grid, ITM, latitude/longitude, UTM and MGRS. Automatic uses the local grid in Ireland and Britain, and latitude/longitude elsewhere. Regional formats fall back to latitude/longitude outside their supported area. UTM and MGRS cover latitudes 80° south to 84° north. Tap the destination-pin button directly below Search for Go To Coordinates, which works without an internet connection.",
        )),
        AboutTextSection("Location Permissions and Data", listOf(
            "BareGPS requests location access so it can show your position on the map, calculate distance and bearing to selected points, provide live elevation and grid references, support Go To navigation, and record GPX tracks.",
            "During an active GPX recording session, the app can continue recording while minimised or when the screen is locked, so your walk can be recorded continuously.",
            "On Android, allow precise location. For reliable recording while the app is minimised or the screen is locked, allow notifications and background location when Android offers those choices, and exclude BareGPS Worldwide from sleeping or battery-restricted apps.",
            "All recorded tracks and waypoints are retained locally on the user's device unless the user chooses to share them, e.g. uploading a saved track to a track sharing site. Online map tiles, worldwide place searches and optional map downloads contact their respective providers. The app does not upload your saved track library.",
        )),
        AboutTextSection("Android Setup", listOf(
            "Before a walk, turn Location on, allow precise location, and check that BareGPS Worldwide is not in Sleeping apps or Deep sleeping apps. If your phone offers a battery setting for the app, choose Unrestricted or allow background activity.",
            "Download an OpenBareMap region or cache the required OpenTopoMap or Satellite area before leaving coverage. Confirm that the map and current position appear, then wait for GPS accuracy to settle before starting a recording.",
        ),
            warningText = "Android gps can be tricky to get working correctly.  Although they all use a version of the Android OS, there are an enormous number of manufacturers, many of whom have tailored their version of the OS, their menu systems and ways of doing things. GPS apps are battery heavy, so the phone manufacturers, really, really, want to prevent heavy use. As a result the relevant settings are often buried layers deep.  They can also revert to the default setting after each use, so it is good advice to identify and check your individual phone settings before each use.",
            bottomLink = AboutLink(
                label = "BareGPS Worldwide Android Setup Guide",
                url = "https://baregps.com/apps/worldwide/setup/#android",
                prefix = "Fuller instructions are at ",
            ),
        ),
        AboutTextSection("OpenBareMap", listOf(
            "OpenBareMap is a hiking-focused map available as optional regional downloads in Settings. Downloads use Wi-Fi by default. You can keep several maps on the device. Show on Map closes the downloads dialog and takes you to that region.",
            "Full map details on OpenBareMap.com",
            "With the OpenBareMap layer selected, BareGPS automatically switches between downloaded maps as you pan. It uses a downloaded map that covers the centre of the screen. Downloaded OpenBareMap maps are ready to use offline.",
            "Where no downloaded region covers the map centre, the app falls back to OpenTopoMap and makes this clear in Map Layer. OpenTopoMap is available only in areas and zoom levels for which its provider supplies tiles; coverage and detail vary. An internet connection or previously cached tiles are required. If no suitable OpenTopoMap tiles are available, choose OpenStreetMap or Satellite.",
            "Regional source notices and licences are stored with each downloaded OpenBareMap package.",
        ), imageResourceName = "openbaremap_legend"),
        AboutTextSection("Safety", listOf(
            "Note that, for your own safety, you should not rely solely on this app, or any app, for your navigation and safety in the hills.  Possession of a map and compass and/or a dedicated GPS unit, and the ability to use them correctly, is an essential precaution. While phones have improved immeasurably in recent years, shortcomings in battery life, waterproofing and signal mean they are not yet suitable as a sole navigation device in the hills.",
            "You should satisfy yourself as to the characteristics of any particular walk and your ability to undertake this walk by using a combination of information sources before selecting your destination.",
            "Your safety is your responsibility. Take that responsibility seriously.",
        )),
        AboutTextSection("Private Land", listOf(
            "Note that the existence of a path or track on the map does not imply entitlement to walk over any private land. Where a landowner objects to walkers crossing his land, you should not attempt to do so.",
        )),
        AboutTextSection("Credits", listOf(
            "AppsbyOnzy@gmail.com\n\nThe BareGPS family of apps is at appsbyonzy.dev\n\nMap Rendering: MapLibre\n\nWorldwide Place Search: Geoapify, © OpenStreetMap contributors. Android Geocoder is used as a fallback if Geoapify's daily allowance has been reached.\n\nOpenBareMap map data: © OpenStreetMap contributors. OSM-derived databases are distributed under ODbL 1.0. Regional source notices and licences are available through the link at the bottom of the OpenBareMap entry.\n\nOpenBareMap elevation: Terrain sources vary by map edition. Many newer maps use Copernicus DEM GLO-30, and some earlier maps use Mapzen Terrain Tiles. See OpenBareMap Credits and Licences in the OpenBareMap section for the downloaded map’s own source notices and licences.\n\nOpenBareMap fonts: Open Sans glyphs, licensed under the Apache License 2.0.\n\nOpenBareMap cartography: Map colours and custom pattern assets are OpenBareMap.\n\nBasemap data: © OpenStreetMap contributors\n\nTopographic map data: © OpenStreetMap contributors, SRTM\n\nTopographic map style: © OpenTopoMap (CC-BY-SA)\n\nStandard map tiles: © OpenStreetMap contributors\n\nSatellite imagery: Sources: Esri, Maxar, Earthstar Geographics, USDA, USGS",
        )),
    )
}
