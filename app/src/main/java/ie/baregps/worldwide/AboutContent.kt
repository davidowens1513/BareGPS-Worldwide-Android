package ie.baregps.worldwide

data class AboutTextSection(
    val title: String,
    val paragraphs: List<String>,
    val imageResourceName: String? = null,
)

data class AboutMenuItem(
    val icon: RailIcon,
    val title: String,
    val detail: String,
)

object AboutContent {
    val overview = AboutTextSection(
        title = "Overview",
        paragraphs = listOf(
            "BareGPS Worldwide helps you explore and log hills across Ireland. The app uses hill data and hill lists provided by MountainViews.ie, with start-place and trail information from MountainViews.ie, Coillte, Sport Ireland and Outdoor Recreation NI / Outscape.",
            "The app provides full GPX recording, importing, Go-To and saving and exporting/sharing facilities. It provides a bespoke bundled hiking-focused layer (OpenBareMap) to ensure coverage in areas of reduced cellular signal, as well as providing caching to allow offline access to OpenTopo Map or Satellite layers.",
            "This is free software. Comments and requests are welcome.",
        ),
    )

    val features = AboutTextSection(
        title = "Features",
        paragraphs = listOf(
            """
            The app allows you to:
            - import, record, save, reopen, and share GPX tracks, with selectable recording detail levels.
            
            - Access a bundled offline-safe Hiking map (OpenBareMap).
            
            - cache the visible map area (OpenTopoMap or Satellite) for offline use, with saved cache sizes, statuses, retry/resume support, and reusable named cached areas.
            
            - switch between north-up and heads-up map orientation, with a live position and heading indicator on the map.
            
            - customise hill marker colours and recorded and imported track colours.
            
            - show hills on a live map using simple filters, based on hill categories or height.
            
            - search the map for hills, known starting/parking points, and Irish places such as towns, villages, and cities. Search only applies to currently filtered and displayed hills and starting points. You can also search the full hill database from the Log Register.
            
            - show known starting/parking points for walks within a defined distance from the hills.
            
            - tap a hill (triangle within a circle - customisable colour) on the map to view its name, height, range, prominence, grid reference, and distance from your location. You can also tap the MountainViews.ie (MV) logo to visit the corresponding hill page. Where there are starting places nearby, they will also be indicated on the card. These are tappable to display the starting point details.
            
            - tap a starting point (walking man icon - customisable colour) to view its name, grid reference and height, as well as parking details where available. Where there are close hills, you can also view a list of the nearest, together with their distance and height differential. These are tappable to open the relevant hill card. A link for directions via Android and Google Maps is also provided, as is a link to the appropriate page on MountainViews.ie.
            
            - use Go To for a selected hill or map point to show a persistent guidance line on the map with distance and bearing information.
            
            - a long press on the map also offers the option of creating a personal waypoint. These can be saved, and are displayed on map using a user defined colour. Tapping them offers the choice of Go To, rename, delete or cancel.
            
            - mark hills as logged, review your logged total in the Log Register and export your logs.
            
            - search the Log Register and quickly log or unlog hills.
            
            - tap the weather icon to launch a 24 hour weather forecast for the selected hill, or, if no hill is currently selected, for the visible hill closest to the centre of the screen. If no hills qualify, the app will use the centre of the screen and return a Grid Reference.
            
            - in settings, turn on additional start-point datasets from Coillte, Sport Ireland and Outscape and display these on the map. Tapping these points gives details of any routes to or from the point, which can then be displayed on the map. These routes include all the major National Trails and Looped walks throughout the country, together with Northern Ireland off-road trails from Outscape. Given the primary purpose of this app is to facilitate climbing hills, these datasets are toggled off by default. However they do provide additional starting points to access the hills, and they are also of interest to the general walker.
            """.trimIndent(),
        ),
    )

    val recording = AboutTextSection(
        title = "Recording a GPX",
        paragraphs = listOf(
            "Tap Start to begin recording, Stop to end the current track, Discard to throw away a recording you do not want to keep, and Save to keep it on the device.",
            "The on-map recording display is a compact metrics strip showing time, distance, ascent and elevation. It is display-only, so recording is controlled from GPS Handling.",
        ),
    )

    val menuItems = listOf(
        AboutMenuItem(RailIcon.Search, "Search", "Search currently filtered hills, visible starting points, and Irish towns, villages and cities. Use Log Register search to search the full hill database, or remove filters."),
        AboutMenuItem(RailIcon.Question, "About", "Open app information, data credits, safety notes and this menu guide."),
        AboutMenuItem(RailIcon.Gear, "Settings", "Map orientation and interaction, colours, map detail, start-point datasets, provider routes, snail trail, recording quality and cache detail."),
        AboutMenuItem(RailIcon.Filter, "Filter", "Filter hills by height or classification, manage filters, and review filtered hill lists."),
        AboutMenuItem(RailIcon.Records, "Log Register", "Review, search, log, unlog and export your hill records."),
        AboutMenuItem(RailIcon.Drive, "Cache", "Save visible map areas for offline use and manage saved cached areas."),
        AboutMenuItem(RailIcon.Play, "GPX Recording", "Record, import, reopen, save, export and manage GPX tracks and waypoints."),
        AboutMenuItem(RailIcon.Weather, "Weather", "Open a 24 hour forecast for the vicinity of the selected hill or the closest visible hill."),
        AboutMenuItem(RailIcon.Layers, "Map Layer", "Switch between OpenTopo, OpenBareMap, OpenStreetMap and satellite map layers."),
        AboutMenuItem(RailIcon.North, "North Up", "Reorient the map to north-up."),
        AboutMenuItem(RailIcon.Scope, "Recenter", "Return the map to your current location."),
    )

    val postMenuSections = listOf(
        AboutTextSection(
            title = "Android Setup",
            paragraphs = listOf(
                """
                BareGPS Worldwide Android Setup Guide
                
                BareGPS Worldwide works best when Android is set up to allow accurate location, GPX recording, and offline map use.
                
                Location Permission
                When first asked, allow BareGPS Worldwide to use location.
                Recommended setting:
                Allow all the time if you want GPX recording to continue reliably while the screen is off or while another app is open. If you choose Allow only while using the app, recording may stop or become less reliable when the phone sleeps.
                To check later: Android Settings > Apps > BareGPS Worldwide > Permissions > Location
                Turn on: Use precise location
                
                Notifications
                Android requires a visible notification for reliable GPX recording in the background.
                When asked, allow notifications for BareGPS Worldwide.
                To check later: Android Settings > Apps > BareGPS Worldwide > Notifications
                Turn notifications on.
                Without this, Android may prevent recording from continuing properly.
                
                Battery Saving
                Many Android phones restrict GPS apps to save battery. This can interrupt GPX recording, cause missing points, or stop the app while walking.
                Recommended: Android Settings > Apps > BareGPS Worldwide > Battery
                Choose one of: Unrestricted or Allow background activity
                The exact wording depends on the phone.
                On Samsung phones, also check: Settings > Battery > Background usage limits
                Make sure BareGPS Worldwide is not in Sleeping apps or Deep sleeping apps.
                
                Location Accuracy
                For best GPS accuracy:
                Turn on phone location services.
                On most Android phones: Settings > Location
                Turn Location on.
                If available, enable: Google Location Accuracy
                This can improve the first location fix, especially near roads or buildings.
                For hillwalking, wait for the location accuracy to settle before starting GPX recording.
                
                Offline Maps
                BareGPS Worldwide includes OpenBareMap inside the app. This map is designed to work without cellular signal.
                OpenBareMap should work offline once the app is installed.
                Other map layers are different:
                OpenBareMap works offline because it is bundled.
                OpenTopo needs internet unless cached.
                Satellite needs internet unless cached.
                OpenStreetMap needs internet.
                If you are going into poor signal areas, select OpenBareMap, or cache the OpenTopo/Satellite area before leaving coverage.
                
                Caching Maps
                Caching is only for OpenTopo and Satellite layers.
                To cache an area:
                Open the map layer you want.
                Move the map to the area you need.
                Use the caching tool.
                Wait for the cache to complete.
                Do not assume a partially downloaded cache is usable everywhere inside the outline.
                OpenBareMap does not need caching because it is already bundled in the app.
                
                Starting GPX Recording
                Before pressing record:
                Wait until the app shows your current position.
                Check that accuracy is reasonable.
                Avoid starting immediately after opening the app if the first fix jumps in from a stale or distant location.
                During recording:
                Keep location on.
                Keep notifications allowed.
                Avoid battery saver modes.
                If recording matters, use OpenBareMap or cached maps before leaving signal.
                
                Phone Power Settings
                For long walks:
                Start with a charged phone.
                Avoid Android Battery Saver if recording a GPX.
                Avoid closing BareGPS Worldwide from the recent apps screen while recording.
                Locking the screen is fine if location, notifications, and battery settings are correct.
                
                Quick Pre-Walk Checklist
                Before leaving signal:
                Open BareGPS Worldwide.
                Select OpenBareMap, or cache OpenTopo/Satellite.
                Confirm the map displays.
                Confirm current position appears.
                Allow location and notifications.
                Set battery use to unrestricted.
                Start recording only once GPS accuracy has settled.
                """.trimIndent(),
            ),
        ),
        AboutTextSection(
            title = "Location Permissions and Data",
            paragraphs = listOf(
                "BareGPS Worldwide asks for location permission so it can show your current position, recenter the map, calculate distance and bearing to hills, display live elevation and grid references, support Go To navigation, and record GPX tracks.",
                "You can change these choices later in Android Settings > Apps > BareGPS Worldwide > Permissions > Location.",
                "BareGPS Worldwide does not share your location or recorded tracks with third parties. Location data and GPX files stay on your device unless you choose to export or share them.",
            ),
        ),
        AboutTextSection(
            title = "MountainViews.ie",
            paragraphs = listOf(
                "MountainViews.ie (MV) is the primary source for walker-provided hill information in Ireland.",
                "This app uses MV solely as its provider of hill data. The app provides, on each hill card, a method of opening the corresponding MV page for the relevant hill. As well as much of the data in the app, there are more details of the characteristics of the hill itself and possible approaches, dangers etc., as well as suggested walks and downloadable GPS tracks. MV also provide many of the starting/parking places shown on the map and on the Hill and Starting Points cards. Further information on these starting points can be accessed by clicking on the MV logo.",
            ),
        ),
        AboutTextSection(
            title = "Additional Providers",
            paragraphs = listOf(
                "The app can also display optional starting points and provider routes from Coillte, Sport Ireland and Outdoor Recreation NI / Outscape. These are turned off by default, which can be changed in Settings. They can add useful context for walkers looking for recognised trails, forest routes, nearby access points or alternative walking options.",
                "Coillte provides 755 start points and 436 route records in the current app data. These are mainly forest and recreational walking routes, and are useful where a hill or approach lies close to a Coillte recreational site.",
                "Sport Ireland provides 1,466 start points and 1,013 route records in the current app data. These include national trails, looped walks and Get Ireland Active route information, and are useful for identifying established walking routes and trailheads across the country.",
                "Outdoor Recreation NI / Outscape provides 129 start points and 129 route records in the current app data. This is a curated subset of Northern Ireland off-road trail data, reduced from a larger source inventory to avoid showing large numbers of short fragments, rights of way and utility paths that are less useful as walking-route markers.",
            ),
        ),
        AboutTextSection(
            title = "OpenBareMap",
            paragraphs = listOf(
                "OpenBareMap 2.0 is bundled for offline use across the whole island of Ireland. It includes 20 m contours with 100 m index lines, hillshade, textured land cover, cliff teeth, national and county borders, townland labels and local Open Sans glyphs. Local border lines are omitted. The legend below matches the bundled map.",
                "OpenBareMap data sources: © OpenStreetMap contributors, with the Ireland and Northern Ireland extract dated 2026-10-24; Terrain Tiles / Mapzen composite elevation, including Copernicus EU-DEM, USGS and NOAA; and preserved OpenBareMap townland and Irish Grid assets. Full source and font notices are included with the map resources.",
            ),
            imageResourceName = "openbaremap_legend",
        ),
        AboutTextSection(
            title = "Safety",
            paragraphs = listOf(
                "Note that, for your own safety, you should not rely solely on this app, or any app, for your navigation and safety in the hills. Possession of a map and compass and/or a dedicated GPS unit, and the ability to use them correctly, is an essential precaution. While phones have improved immeasurably in recent years, shortcomings in battery life, waterproofing and signal mean they are not yet suitable as a sole navigation device in the hills.",
                "Where starting places are shown, note that these are known walk starting places within a defined distance from the relevant hill. They are displayed in order of their closeness to the relevant hill, in a straight line. They may not necessarily be the best or most straightforward starting places for a particular hill. Nor may the distance given be the actual distance walked; it is unusual to be able to walk directly towards a summit, so these figures should be treated as a minimum. In addition, where an ascent is provided, this is a net ascent; there may be both ascent and descent in walking between any 2 points. You should satisfy yourself as to the characteristics of any particular walk and your ability to undertake this walk by using a combination of information sources before selecting your target hill and starting place.",
                "Weather forecasts, supplied by Met Éireann, are given as a service. Note however, that these forecasts are not specific mountain forecasts, but relate to the low-lying area surrounding a hill rather than the hill itself. Conditions on a significant hill are likely to be both windier and colder than the forecast indicates.",
                "Your safety is your responsibility. Take that responsibility seriously.",
            ),
        ),
        AboutTextSection(
            title = "Private Land",
            paragraphs = listOf(
                "Note that the existence of a starting/parking place does not imply entitlement to walk over any private land towards a particular hill. Where a landowner objects to walkers crossing his land, you should not attempt to do so. If this situation occurs you should advise MV and/or this app, through the support email. MV and/or BareGPS Worldwide may respond by flagging any restrictions on the starting place or should the situation warrant it, by removing it from the database entirely.",
            ),
        ),
        AboutTextSection(
            title = "Credits",
            paragraphs = listOf(
                """
                AppsbyOnzy@gmail.com
                
                Hill Data & Lists, MountainViews Starting Points: MountainViews.ie
                
                Coillte Start Points & Trail Data: Coillte Recreation Information, published by Coillte via data.gov.ie, licensed under Creative Commons Attribution 4.0 International (CC BY 4.0).
                
                Sport Ireland Start Points & Trail Data: Get Ireland Active - Sport Ireland 2023, published by Sport Ireland via data.gov.ie, licensed under Creative Commons Attribution 4.0 International (CC BY 4.0).
                
                Outdoor Recreation NI / Outscape Trail Data: NI Off Road Trails Layer from the GreenspaceNI Map, created by Outscape for DAERA and DFI on behalf of the Strategic Outdoor Recreation Group (SORG), using data harmonised, combined and enhanced from Ordnance Survey of Northern Ireland, Northern Ireland Environment Agency, Outdoor Recreation Northern Ireland, DAERA, councils and other providers. Product currency stated by source: June 2024, annual update cycle. Attribution: © Crown copyright and database right Land & Property Services (2024) NIMA MOU577.2.
               
                Weather Data: Met Éireann
                
                Map Rendering: MapLibre
                
                OpenBareMap data sources: © OpenStreetMap contributors, with the Ireland and Northern Ireland extract dated 2026-10-24; Terrain Tiles / Mapzen composite elevation, including Copernicus EU-DEM, USGS and NOAA; and preserved OpenBareMap townland and Irish Grid assets. Full source and font notices are included with the map resources.
               
                Basemap data: © OpenStreetMap contributors
              
                Topographic map data: © OpenStreetMap contributors, SRTM
             
                Topographic map style: © OpenTopoMap (CC-BY-SA)
              
                Standard map tiles: © OpenStreetMap contributors
              
                Satellite imagery: Sources: Esri, Maxar, Earthstar Geographics, USDA, USGS
                """.trimIndent(),
            ),
        ),
    )
}
