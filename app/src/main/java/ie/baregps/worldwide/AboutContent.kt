package ie.baregps.worldwide

data class AboutTextSection(val title: String, val paragraphs: List<String>, val imageResourceName: String? = null)
data class AboutMenuItem(val icon: RailIcon, val title: String, val detail: String)

object AboutContent {
    val overview = AboutTextSection("Overview", listOf(
        "BareGPS Worldwide helps you record and navigate walks anywhere in the world.",
        "The app provides full GPX recording, importing, Go To, saving, exporting and sharing facilities.",
        "It provides an optional bespoke hiking-focused layer (OpenBareMap — certain regions only) to ensure coverage in areas of reduced cellular signal, as well as caching to allow offline access to OpenTopoMap or Satellite layers.",
        "This is free software. Comments and requests are welcome.",
    ))

    val features = AboutTextSection("Features", listOf(
        "The app allows you to:",
        "• Import, record, save, reopen and share GPX tracks, with selectable recording detail levels.",
        "• Access an optional offline-safe hiking map (OpenBareMap), with regional downloads available in Settings.",
        "• Cache the visible OpenTopoMap or Satellite area for offline use, with saved cache sizes, statuses, retry/resume support and reusable named cached areas.",
        "• Switch between north-up and heads-up map orientation, with a live position and heading indicator on the map.",
        "• Customise waypoint marker colours and recorded and imported track colours.",
        "• Search for worldwide places such as towns, villages and cities. Place search requires an internet connection.",
        "• Use Go To for a selected waypoint or a long-pressed map location, with live compass guidance, distance, direction, heading and a persistent line on the map.",
        "• Create personal waypoints with a long press, then use Go To, rename or delete them.",
        "• Import named waypoint collections from GPX files, display all collections or one selected collection, and manage or export their waypoints.",
    ))

    val recording = AboutTextSection("GPS Recording", listOf(
        "The map uses a compact live metrics grid while GPX recording is active.",
        "Tap the play button in the right column to open GPS Handling. It contains the recording controls and the full live metrics grid. Use Files to import or manage GPX files.",
        "Tap Start to begin a recording and Stop to pause it. Tap Resume to continue the same recording, Save to keep it on your device, or Discard to delete it. Saved recordings are available under Files → Saved GPX Files.",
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
            "BareGPS Worldwide requests location access so it can show your position, calculate distance and bearing, provide live elevation and grid references, support Go To navigation and record GPX tracks.",
            "During an active GPX recording session, the app can continue recording while minimised or when the screen is locked, so your walk can be recorded continuously.",
            "All recorded tracks and waypoints are retained locally on your device unless you choose to share them. Online map tiles, worldwide place searches and optional map downloads contact their respective providers. The app does not upload your saved track library.",
        )),
        AboutTextSection("OpenBareMap", listOf(
            "OpenBareMap is a hiking-focused map available as optional regional downloads in Settings. Downloads use Wi-Fi by default. You can keep several maps on the device. Show on Map closes the downloads dialog and takes you to that region.",
            "With the OpenBareMap layer selected, BareGPS automatically switches between downloaded maps as you pan. It uses a downloaded map that covers the centre of the screen. Downloaded OpenBareMap maps are ready to use offline.",
            "Where no downloaded region covers the map centre, the app falls back to OpenTopoMap and makes this clear in Map Layer. OpenTopoMap coverage and detail vary; an internet connection or previously cached tiles are required.",
            "Regional source notices and licences are stored with each downloaded OpenBareMap package.",
        ), imageResourceName = "openbaremap_legend"),
        AboutTextSection("Safety", listOf(
            "For your own safety, do not rely solely on this app, or any app, for navigation and safety in the hills. Possession of a map and compass and/or dedicated GPS unit, and the ability to use them correctly, is an essential precaution. Battery life, waterproofing and signal can fail.",
            "Satisfy yourself as to the characteristics of any walk and your ability to undertake it by using a combination of information sources before selecting your destination.",
            "Your safety is your responsibility. Take that responsibility seriously.",
        )),
        AboutTextSection("Private Land", listOf(
            "The existence of a path or track on the map does not imply entitlement to cross private land. Where a landowner objects to walkers crossing land, do not attempt to do so.",
        )),
        AboutTextSection("Credits", listOf(
            "AppsbyOnzy@gmail.com\n\nThe BareGPS family of apps is at appsbyonzy.dev\n\nMap rendering: MapLibre\n\nWorldwide place search: Android Geocoder\n\nOpenBareMap map data: © OpenStreetMap contributors. OSM-derived databases are distributed under ODbL 1.0.\n\nOpenBareMap fonts: Open Sans glyphs, licensed under the Apache License 2.0.\n\nOpenBareMap cartography: map colours and custom pattern assets are OpenBareMap.\n\nBasemap data: © OpenStreetMap contributors\n\nTopographic map data: © OpenStreetMap contributors, SRTM\n\nTopographic map style: © OpenTopoMap (CC-BY-SA)\n\nStandard map tiles: © OpenStreetMap contributors\n\nSatellite imagery: Esri, Maxar, Earthstar Geographics, USDA and USGS.",
        )),
    )
}
