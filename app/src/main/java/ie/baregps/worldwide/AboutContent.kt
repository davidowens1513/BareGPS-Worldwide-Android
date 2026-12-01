package ie.baregps.worldwide

data class AboutTextSection(val title: String, val paragraphs: List<String>, val imageResourceName: String? = null)
data class AboutMenuItem(val icon: RailIcon, val title: String, val detail: String)

object AboutContent {
    val overview = AboutTextSection("Overview", listOf(
        "BareGPS Worldwide helps you record and navigate walks anywhere in the world.",
        "The app provides GPX recording, importing, Go To, saving, exporting and sharing. Optional OpenBareMap regional downloads provide hiking-focused maps for offline use, while visible OpenTopoMap or Satellite areas can also be cached.",
        "This is free software. Comments and requests are welcome.",
    ))

    val features = AboutTextSection("Features", listOf(
        "Import, record, save, reopen and share GPX tracks; download OpenBareMap regions for offline use; cache visible online map areas; switch between north-up and heads-up orientation; customise waypoint and track colours; create and manage personal waypoints; and use Go To guidance for a waypoint or a long-pressed map location.",
        "Worldwide place search and optional online map layers require an internet connection. Downloaded OpenBareMap regions and saved GPX files remain available offline.",
        "Grid Reference offers Automatic, Irish Grid, British National Grid, ITM, Lat/Long, UTM and MGRS. Go To Coordinates works without an internet connection.",
    ))

    val recording = AboutTextSection("GPS Recording", listOf(
        "Tap the play button to open GPS Handling. Tap Start to begin, Stop to pause, Resume to continue, Save to keep the recording, or Discard to delete it.",
        "The map shows a compact live metrics strip while recording. Use Files to import or manage GPX files and waypoints.",
    ))

    val menuItems = listOf(
        AboutMenuItem(RailIcon.Search, "Search", "Search worldwide places such as towns, villages and cities. Place search requires an internet connection."),
        AboutMenuItem(RailIcon.Pin, "Go To Coordinates", "Enter a coordinate or grid reference, choose its format, and start Go To navigation without an internet connection."),
        AboutMenuItem(RailIcon.Question, "About", "Open app information, credits, safety notes and this menu guide."),
        AboutMenuItem(RailIcon.Gear, "Settings", "Manage map orientation and interaction, OpenBareMap downloads, recording quality, snail trail and colours."),
        AboutMenuItem(RailIcon.Folder, "Files", "Import GPX tracks, reopen saved files, manage the displayed GPX and open My Waypoints."),
        AboutMenuItem(RailIcon.Drive, "Cache", "Save visible OpenTopoMap or Satellite areas for offline use and manage cached areas."),
        AboutMenuItem(RailIcon.Play, "GPX Recording", "Open recording controls and the full live metrics grid."),
        AboutMenuItem(RailIcon.Layers, "Map Layer", "Switch between OpenTopoMap, OpenBareMap, OpenStreetMap and Satellite."),
        AboutMenuItem(RailIcon.North, "North Up", "Reorient the map to north-up."),
        AboutMenuItem(RailIcon.Scope, "Recenter", "Return the map to your current location."),
    )

    val postMenuSections = listOf(
        AboutTextSection("Android Setup", listOf(
            "Allow precise location for map position and navigation. For reliable recording with the screen locked, allow notifications and background location when Android offers those choices, and exclude BareGPS Worldwide from sleeping or battery-restricted apps.",
            "Before a walk, download an OpenBareMap region or cache the required online map area, confirm the map and current position display, and wait for GPS accuracy to settle before starting a recording.",
        )),
        AboutTextSection("Location Permissions and Data", listOf(
            "BareGPS Worldwide uses location to show your position, calculate distance and bearing, provide Go To navigation and record GPX tracks. An active recording can continue while the app is minimised or the screen is locked.",
            "Tracks and waypoints stay on your device unless you choose to share them. Online maps, place searches and map downloads contact their respective providers.",
        )),
        AboutTextSection("OpenBareMap", listOf(
            "OpenBareMap is a hiking-focused map available as optional regional downloads in Settings. Downloads use Wi-Fi by default and continue after the downloads dialog is closed. You can keep several regions on the device.",
            "With OpenBareMap selected, BareGPS automatically uses a downloaded map covering the centre of the screen. If no downloaded region covers it, the app falls back to OpenTopoMap. Downloaded regions are ready to use offline.",
        ), imageResourceName = "openbaremap_legend"),
        AboutTextSection("Safety", listOf(
            "Do not rely solely on this app, or any app, for navigation and safety in the hills. Carry an appropriate map and compass and/or dedicated GPS unit and know how to use them. Battery life, waterproofing and signal can fail.",
            "Your safety is your responsibility. Take that responsibility seriously.",
        )),
        AboutTextSection("Private Land", listOf(
            "The existence of a path or track on the map does not imply entitlement to cross private land. Where a landowner objects to walkers crossing land, do not attempt to do so.",
        )),
        AboutTextSection("Credits", listOf(
            "AppsbyOnzy@gmail.com\n\nThe BareGPS family of apps is at appsbyonzy.dev\n\nMap rendering: MapLibre\n\nOpenBareMap and basemap data: © OpenStreetMap contributors\n\nTopographic map data: © OpenStreetMap contributors, SRTM\n\nTopographic map style: © OpenTopoMap (CC-BY-SA)\n\nSatellite imagery: Esri, Maxar, Earthstar Geographics, USDA and USGS.",
        )),
    )
}
