# iOS to Android Port Review

Date: 2026-09-29  
Android project reviewed: `/Users/davidowens/AndroidStudioProjects/BareGPSWorldwideAndroid`  
iOS source of truth reviewed: `/Users/davidowens/Desktop/BareGPSIreland2.0`

## Scope

This is a source-level port audit comparing the supplied iOS BareGPS Worldwide app with the current Android app in this repository. I reviewed the iOS feature source, region text, map controllers, overlays, domain models, GPX/recording, caching, weather, waypoint, search, settings and data-loading code, then compared those to the Android implementation.

This is not a full manual QA run of every device state. It identifies what the Android source appears to implement, where it deliberately differs from the iOS app, and where features or behavior are missing, weaker, or likely to behave differently.

## Executive Summary

The Android app is no longer a throwaway sketch. It contains most of the major product pillars from the iOS app: Irish hill data, start places, map layers, OpenBareMap, search, callouts, logging, GPX recording/import/saved files, waypoints, weather, caching, orientation modes, settings, MountainViews links, provider routes, attribution and launch branding.

However, it is not yet a complete port in the strict sense. The largest gaps are not simple visual tweaks; they are behavioral parity, resilience, platform integration, test coverage and architecture.

The Android app currently differs most materially from iOS in these areas:

- The iOS app has a broader and more mature GPX/file-management/export model.
- The iOS app has a more complete Go To / compass implementation and a dedicated polished compass overlay.
- The iOS app has a richer caching model using MapLibre offline packs; Android uses a mixed manual raster-tile cache plus some MapLibre offline-region inventory code.
- The iOS app has stronger state and lifecycle policy stores; Android behavior is more directly embedded in `MainActivity`.
- The iOS app has UI and unit tests for major flows; Android has only template tests at present.
- Some iOS settings were deliberately removed on Android, especially imperial units and the full recording grid.
- Android has many implemented features, but most are concentrated in one very large file, making regressions likely as the app grows.

My verdict: Android is a substantial functional port, but not yet a complete behavioral port. It needs a parity hardening pass, targeted missing features, and real tests before I would describe it as finished.

## Deliberate Differences Already Agreed

These are differences from iOS that appear intentional and should not be counted as failures unless the product decision changes.

- Android is portrait-only. iOS supports normal iPhone orientation behavior.
- Android removed the full on-map recording metrics grid and defaults to the compact grid only.
- Android removed the compact/full recording display setting.
- Android removed the metric/imperial unit choice and is metric-only.
- Android changed directions to `Directions (Google Maps)` rather than Apple Maps plus Google Maps.
- Android replaced long on-screen map attribution text with a tappable info button.
- Android caches only OpenTopo and Satellite. OpenBareMap is bundled and OpenStreetMap is not cacheable.
- Android uses Android permission and foreground-service behavior rather than iOS background-location policy.

## Overall Parity Matrix

| Area | Android status | Notes |
|---|---:|---|
| Branding, icon, launch screen | Mostly implemented | iOS icon and launch artwork have been imported. Android launch text differs by design. |
| Main map | Mostly implemented | MapLibre map, Irish extent, zoom guard, orientation, rail controls, scale and attribution exist. |
| OpenBareMap bundled offline map | Implemented with Android-specific mechanism | Uses local copied assets and local HTTP MBTiles server instead of iOS file/MBTiles style path. Needs continued offline regression testing. |
| Other map layers | Implemented | OpenTopo, OpenStreetMap and Satellite exist. |
| Hill markers | Mostly implemented | Data and selected halo exist. Exact iOS annotation rendering is close but not identical. |
| Start-place markers | Mostly implemented | MV, Coillte, Sport Ireland, Outscape provider data are present. |
| Hill/start callouts | Mostly implemented | Important layout/details differ; Android is custom-built and still more fragile on small screens. |
| Search | Mostly implemented | Hills, visible start places and Irish place names are included with suggestions. |
| Hill filters | Mostly implemented | Classification and height filtering exist. Advanced iOS filter model is not fully ported. |
| Log register | Mostly implemented | Logging and exports exist. Needs behavior comparison against iOS records flows. |
| Go To line | Implemented | Tappable/cancellable line exists. |
| Compass | Partly implemented | Android has a compass dialog but iOS compass is richer and more mature. This remains a parity risk. |
| Waypoints | Mostly implemented | Save, list, rename, delete and Go To exist. UX differs from iOS. |
| GPX recording | Mostly implemented | Foreground service, quality modes, smoothing and save flow exist. Needs field testing. |
| GPX import/saved files | Partly to mostly implemented | Import, display, save imported and reopen saved files exist; sharing/export lifecycle is weaker than iOS. |
| Snail trail | Implemented | Android has breadcrumb trail and color setting. |
| Weather | Mostly implemented | Met Eireann fetch, current panel and scrollable 24-hour table exist. Need visual parity testing. |
| Offline caching | Partly implemented | Basic cache save/progress/delete/list/borders exist; less mature than iOS MapLibre offline-pack workflow. |
| Settings | Mostly implemented but changed | Several iOS settings are removed by design; remaining settings exist. |
| About text | Mostly implemented | Android text has been adapted, but because user has been editing wording directly, it should be reviewed manually. |
| Tests | Missing | Android still lacks meaningful unit/UI tests matching iOS coverage. |

## Main Map and Chrome

### iOS behavior

The iOS app uses `MapViewController` plus extensions for annotations, actions, state/navigation, cached areas, provider trails, GPX files and overlay routing. It has structured setup for logo, title, search, zoom slider, scale bar, attribution, records, menu, layer, weather, caching, settings, orientation and current grid-reference overlays.

The iOS app also contains policy objects for viewport state, selection state, authorization behavior and Go To refresh thresholds.

### Android behavior

Android implements the equivalent map chrome directly in `MainActivity.kt`:

- logo and `BareGPS Worldwide` title
- expanding search control
- right rail controls
- zoom slider
- focus crosshair
- compact recording strip
- hill count
- cache progress overlay
- selected route pill
- scale bar
- custom attribution info button
- current position / indicated position overlay

### Differences and risks

- Android chrome is mostly hand-positioned with `FrameLayout` margins and a compact UI scale. iOS uses safe-area constraints. This means Android is more likely to have edge collisions on unusual phones.
- Android uses a global `dp()` compact scale that affects many UI dimensions. This helped the Huawei small-phone problem, but it can also make unrelated controls smaller than intended.
- iOS has more formal state-management helpers. Android state is spread across many mutable fields in `MainActivity`.
- Android's zoom slider now syncs to map zoom, but it should be regression-tested after pinch zoom, programmatic callout zoom, Go To, layer changes and device relaunch.

## Map Layers and OpenBareMap

### iOS behavior

iOS supports:

- OpenTopo
- OpenBareMap
- OpenStreetMap
- Satellite

`MapBaseLayer` defines display names, attribution and whether caching is supported. `MapStyleURLProvider` resolves OpenBareMap bundle paths directly to local MBTiles, local fonts and local sprites.

### Android behavior

Android supports the same visible layer set:

- `OpenTopo`
- `OpenBareMap`
- `OpenStreetMap`
- `Satellite`

OpenBareMap is implemented using copied bundled assets plus `LocalMbtilesServer`, which serves MBTiles, glyphs and sprites over `127.0.0.1`.

### Differences and risks

- Android's OpenBareMap depends on the embedded local HTTP server and cleartext localhost behavior. That is a valid Android workaround, but it is not identical to iOS direct file URL / MBTiles resolution.
- The Samsung offline issue has been worked on, but OpenBareMap still deserves repeated clean-install testing with Wi-Fi off, cellular off and airplane mode on.
- Android uses a custom attribution button and dialog; iOS has normal attribution text/button layout. This is intentional, but attribution text must still be complete.
- Android includes MapLibre logo/attribution controls disabled and custom attribution substituted. That is acceptable only if the custom attribution remains accessible and complete.

## Hill Data, Markers and Filters

### iOS behavior

iOS loads region peak data, classification schemes, height bands, local/nearest hundred logic and logged state. It supports hill filters, advanced filter structures and classification grouping.

### Android behavior

Android loads `RegionPeakDataset.json`, supports classification filters, height bands, hill marker show/hide, logged hill color, selected halo and nearest 100 setup.

### Differences and risks

- Android implements classification and height filters, but the iOS `AdvancedHillFilter`, `AdvancedHillFilterPreset` and combination modes are not fully represented as a user feature.
- If advanced filters were still active/visible in the iOS app, Android is missing that feature.
- Android filter ordering and headings were adjusted to match iOS, but this should be visually checked against the actual iOS filter dialog.
- Android hill counts update on filter changes, but this is direct UI refresh logic rather than a separately tested filter engine.
- Android has no unit tests proving classification membership, height bands, local hundred membership or counts match iOS.

## Start Places and Provider Routes

### iOS behavior

iOS supports MountainViews, Coillte, Sport Ireland and Outscape start places. It can show optional provider datasets, filter route length, display route details, draw selected provider trails, and show provider route pills/cards.

### Android behavior

Android loads:

- `MountainViewsStartPoints.json`
- `SportIrelandStartPoints.json`
- `CoillteStartPoints.json`
- `OutscapeTrailStartPoints.json`
- `TrailSummariesLite.json`
- detailed trail summary files on demand

Android can toggle visible providers, filter provider route length, show routes associated with start cards, and draw selected provider trails.

### Differences and risks

- Android uses a lightweight trail summary file first and loads detail later. This is sensible, but route ID matching must be tested thoroughly for Coillte, Sport Ireland and Outscape.
- Android start cards and route boxes have been patched repeatedly; they remain a high-risk visual area on smaller phones.
- iOS has dedicated model/builders for selected provider trails. Android implementation is embedded in `MainActivity`.
- Coillte visibility was reported fixed, but no automated test protects it.

## Search

### iOS behavior

iOS search covers currently filtered/displayed hills, displayed start places and Irish places. It has anticipatory suggestions and places results in context.

### Android behavior

Android search:

- folds out from the search icon
- searches filtered hills
- searches visible start places
- searches `CentresOfPopulationPlacenames.csv`
- labels results as Hill, Start or Place
- uses different badges/icons by result type
- selects and focuses hills/start places or recentres for general places

### Differences and risks

- Android place search uses centres of population only. The iOS source also includes townlands placenames in resources; Android has `TownlandsPlacenames.csv` in assets but current search source appears to use centres of population only. If iOS uses both, Android is incomplete.
- Android search limits suggestions to 8. Check whether iOS behaves similarly.
- Android search only includes start places from visible providers and route filter state, matching iOS wording, but this needs test coverage.
- Search UI is Android-specific and has known title/width constraints. It should be tested on small screens.

## Hill and Start Callouts

### iOS behavior

iOS has dedicated callout construction for hill and start cards, including:

- selected halo
- callout positioning around one-third from the top
- MV links
- hill metrics
- nearest start places
- nearest hills
- provider route cards
- directions
- Go To / compass / log actions
- safe clamping away from screen edges and controls

### Android behavior

Android implements custom cards for hills and start places, plus links/actions for:

- MountainViews summit/start page
- nearest start places
- nearest hills
- provider route display
- Google Maps directions
- logging
- Go To

### Differences and risks

- Android callout placement has needed repeated adjustment. It is still more fragile than iOS because it is manually clamped around the zoom control and right rail.
- Android card typography and spacing may still differ from iOS on small phones.
- Android start-place route cards are implemented, but need complete visual and behavior checking for all three route providers.
- Android uses `Directions (Google Maps)` only by design.
- iOS callouts are supported by more dedicated files/builders. Android callout code is embedded and harder to reason about.

## Go To and Compass

### iOS behavior

iOS has a dedicated `GoToHillOverlayViewController` with:

- a polished overlay
- target title/subtitle
- distance, bearing, direction and heading
- a compass rose
- a short north arrow
- a Go To arrow using the Go To line color
- another direction/heading arrow
- live heading updates from device heading
- persistent Go To line on the map
- action menu to cancel Go To
- map long-press Go To for selected map point
- Go To from hills and waypoints

### Android behavior

Android supports:

- Go To from hill
- Go To from waypoint
- Go To from long-pressed map point
- persistent line on map
- tapping the line for `Keep Go To`, `Compass`, `Cancel Go To`
- compass dialog using accelerometer/magnetometer
- cancel from compass

### Differences and risks

- This is one of the biggest remaining parity risks. The user has already observed that the Android compass was not rotating correctly. The current source contains sensor math, but source presence is not enough to prove behavior.
- iOS uses `CLLocationManager` heading support; Android uses manual accelerometer/magnetometer handling. That is platform-correct but needs careful filtering, lifecycle registration/unregistration and testing on real devices.
- Android compass UI is not as mature as the iOS dedicated compass overlay.
- Android Go To line tap dialog is implemented, but its polish should be checked against iOS overlay/menu standards.
- Android should be tested for no-compass sensor devices, denied location, stale location, no heading, indoors, map not following, app background/foreground, and cancellation from both line and compass.

## Current Position, Crosshair and Grid References

### iOS behavior

iOS shows location/grid information, supports Irish grid formatting and parsing, and uses grid references across search, waypoints, callouts, nearest hundred and weather fallback.

### Android behavior

Android implements:

- Irish grid conversion and formatting
- current position overlay
- indicated position from map centre/crosshair
- map focus crosshair
- current location marker with blue dot and direction arrow
- grid reference parsing for nearest 100 setup

### Differences and risks

- Android current position appears only after a known location, which matches the recent product decision.
- Android uses its own projection code; it needs unit tests against known iOS grid reference cases.
- iOS has existing unit/UI tests around Irish grid reference behavior. Android does not.

## GPX Recording

### iOS behavior

iOS supports:

- track recording quality levels
- background recording
- recording controls
- compact and full grid modes
- gesture locking while recording
- smoothing/elevation policy
- saving, reopening, sharing/exporting
- imported/recorded track colors
- app lifecycle policies for recording

### Android behavior

Android supports:

- foreground service recording
- notification permission handling
- Android foreground location service declaration
- track quality levels: Saver, Standard, Detail
- Start/Stop/Save/Discard/Resume controls
- compact on-map metrics strip
- recording dialog metrics grid: distance, time, ascent, descent, elevation, accuracy
- gesture lock
- saved GPX files
- GPX import
- GPX track drawing
- ascent/descent smoothing using median window and minimum ascent threshold
- implausible-jump rejection in the foreground service

### Differences and risks

- Android removed the iOS full recording grid by design.
- Android recording state restoration is simpler and potentially less robust than iOS. It reads the active service file and restarts the service if needed, but it does not have an equivalent to the iOS state/lifecycle policy layer.
- Android saves GPX to app external files. iOS file-sharing/export workflows are broader.
- Android foreground-service behavior depends on Android OS battery/background restrictions. The user setup guide should be part of release materials.
- Android service rejects implausible jumps by speed and drops poor vertical accuracy altitude, which is good, but this needs walking tests across lock screen, app switch, GPS cold start and poor signal.
- Android currently calls `stopTrailRecording()` from `onDestroy()`. That may be dangerous if the activity is destroyed while the user expects background recording to continue. The service may remain or restart depending on timing, but this deserves review because iOS explicitly supports background recording continuity.
- Android has no automated tests for recording policy, smoothing, GPX serialization, service restore or jump filtering.

## GPX Import, Saved Files and Sharing

### iOS behavior

iOS has mature GPX import and file management, with saving, reopening, renaming, deleting, exporting/sharing and launch-time import test coverage.

### Android behavior

Android supports:

- import via Android document picker
- parse waypoints and tracks
- draw imported waypoints/tracks
- save imported GPX into app GPX Recordings
- list saved GPX files
- reopen saved GPX files
- clear imported GPX

Android also has CSV/PDF sharing for hill/log exports.

### Differences and missing pieces

- I did not find equivalent Android UI for renaming or deleting saved GPX files.
- I did not find equivalent Android UI for sharing/exporting saved GPX recordings from the saved GPX list.
- Android imported GPX save output may not preserve all source GPX metadata/extensions/routes; it writes a simplified GPX.
- Android GPX parser is likely sufficient for common files, but not as tested as iOS.
- Android has no launch-intent GPX import handling equivalent visible in the manifest. The app only launches normally through `SplashActivity`; it does not advertise file-open intent filters for GPX.

## Waypoints

### iOS behavior

iOS supports long-press map point actions, saved waypoints, list view, Go To, rename, delete and UI tests around creating/deleting a waypoint.

### Android behavior

Android supports:

- long-press map point dialog
- save waypoint
- save map centre as waypoint
- saved waypoint markers
- waypoint list
- Go To
- rename
- delete

### Differences and risks

- Android waypoint action dialogs are simpler and less consistently styled than main panel dialogs.
- Android does not have UI tests for waypoint creation, Go To and delete.
- Android waypoint persistence is in activity preferences. iOS has a more explicit store model.

## Weather

### iOS behavior

iOS weather uses Met Eireann data for the selected hill, nearest visible hill or map centre/grid reference fallback. It presents current conditions and a horizontally scrollable 24-hour table with headings and license text.

### Android behavior

Android fetches Met Eireann XML and presents:

- current temperature/condition
- wind speed/direction
- pressure
- next-hour rain
- horizontally scrollable 24-hour table
- date markers when the day changes
- data/license line

### Differences and risks

- Android weather currently targets nearest peak within 15 km of map centre or grid reference fallback. Confirm this matches iOS exactly; iOS wording says selected hill first, otherwise visible hill closest to centre, otherwise centre. Android code should be checked for selected hill priority.
- Android uses `http://openaccess.pf.api.met.ie/...` and allows cleartext. iOS has an ATS exception. This is equivalent in spirit but a release/privacy note.
- Android weather table is custom and has had alignment issues. Needs manual comparison on Samsung and Huawei.
- Android uses symbol emoji rather than any iOS icon assets/system symbols. This may be visually different.

## Offline Caching

### iOS behavior

iOS uses MapLibre offline packs for cacheable layers, with:

- named areas
- detail levels
- progress
- statuses
- retry/resume support
- rename/delete/delete-all
- saved outlines
- cache-coverage indication

### Android behavior

Android supports:

- cache availability only for OpenTopo and Satellite
- Light/Standard/Deep levels
- tile-count limiting
- raster tile download into app file cache
- progress text and percent
- saved cached area metadata
- hatched cached-area outlines
- rename/delete/delete-all
- retry for MapLibre offline regions where present
- custom cache progress overlay

### Differences and risks

- Android caching is not the same mechanism as iOS. For OpenTopo/Satellite it manually downloads raster tiles to disk and the local tile server serves cached tiles when available.
- This is acceptable but more bespoke than iOS and needs strong testing.
- Partial/incomplete downloads may be represented differently from iOS.
- Retry/resume semantics are weaker for manual raster caches than for MapLibre offline packs.
- Android has leftover MapLibre `OfflineRegion` inventory paths plus manual cache paths. This mixed model may be confusing and should be simplified or documented.
- The manual cache does not appear to persist a per-tile manifest; it relies on files plus area metadata. It can display an area as ready even if some tiles failed, because a cache is considered failed only when all tile downloads fail.
- Android does not yet have automated cache tests.

## Log Register and Hill Logging

### iOS behavior

iOS lets users mark hills as logged, review totals in the Log Register, search the Log Register, quickly log/unlog hills and export logs.

### Android behavior

Android supports:

- logged hill IDs in preferences
- logging/unlogging from hill callouts
- Log Register dialog
- Log Register search
- filtered-list sharing
- logged summary PDF export
- full database CSV/PDF export

### Differences and risks

- Android exports should be compared against iOS columns, ordering and wording.
- Android PDF generation is hand-coded; visual parity with iOS export is unknown.
- Android has no tests proving logged totals match classification/height/local hundred filter sets.

## Settings

### iOS behavior

iOS settings include unit system, track recording quality, recording display, map orientation, marker colors, track colors, snail trail, hill/start provider settings, nearest hundred and related controls.

### Android behavior

Android settings include:

- map orientation
- map interaction lock
- show hill markers
- nearest 100 setup
- marker colors
- start point colors
- snail trail
- track colors
- visible start places
- provider route length
- track recording quality

### Deliberate removals

- Unit system setting removed.
- Full/compact recording grid setting removed.

### Differences and risks

- Android settings are rebuilt by dismissing/reopening panels in several places. This can cause focus jumps and a less native feel.
- Android color choices are fixed swatches, while iOS uses `UIColorWell` for free color picking.
- Android does not have a separate advanced hill filter preset/settings concept.

## About, Credits and Help Text

### iOS behavior

iOS has region-specific about text in `IrelandAboutText.swift`, including overview, features, recording help, menus, permissions, providers, OpenBareMap, safety, private land and credits.

### Android behavior

Android has an About panel and wording adapted from iOS.

### Differences and risks

- The Android wording has been manually changed several times. It should be proofread directly against the current product decisions.
- Any reference to iOS-only features must be removed or changed.
- Because Android removed imperial units and the full recording grid, About text must not promise those.
- Android location permission wording must mention Android approximate/precise location, notification permission on newer Android versions, foreground service notification and battery/background restrictions.
- Credits should be checked against the custom attribution info dialog and Android package contents.

## Permissions, Lifecycle and Platform Integration

### iOS behavior

iOS has permission strings, background location mode and app lifecycle handling for recording/navigation.

### Android behavior

Android manifest includes:

- internet
- network state
- fine/coarse location
- notifications
- foreground service
- foreground service location
- portrait activity lock
- foreground recording service
- file provider

### Differences and risks

- Android 10+ background location is not requested. The foreground service can record while active with a notification, but behavior may vary under battery optimizations.
- Android 13+ requires notification permission for the foreground-service notification; this is handled before recording.
- Android does not currently include GPX file-open intent filters.
- Android backup is enabled. Confirm whether saved waypoints/logs/cache metadata/GPX files should be included in Android backup behavior.
- Android uses app-specific external files for GPX. Users may not find files as easily as iOS Files app sharing unless explicit share/export is added.

## UI Quality and Layout

### What is close

- Right rail icon stack exists and has been tuned.
- Compact recording strip exists.
- Hill/start callout cards exist.
- Weather table exists.
- Map layer/settings/about/filter panels exist.
- Launch screen and app icon exist.

### What still differs

- iOS uses a consistent overlay chrome system. Android uses repeated programmatic layouts in one file.
- Some Android dialogs still use standard `AlertDialog` rather than the custom panel style.
- Compass remains visibly and behaviorally weaker than iOS.
- Small-phone layout is still fragile.
- Android icons are custom drawn and approximate; several have already needed replacement.
- The Android app has no screenshot/regression tests to stop layout regressions.

## Architecture and Maintainability

### iOS architecture

iOS is complex, but split into many files:

- domain models/support
- region definition
- map controller extensions
- overlay controllers
- stores/policies/builders
- weather service
- GPX parsers/import service
- tests

### Android architecture

Android currently has:

- `MainActivity.kt` at about 7,900 lines
- `RecordingForegroundService.kt`
- `LocalMbtilesServer.kt`
- `BareGpsRepository.kt`
- `BareGpsModels.kt`
- splash/theme/resource files

### Risk

The Android app works by having an enormous `MainActivity`. That made rapid porting possible, but it is now the main engineering risk. It does not match the iOS project's current modularity.

Recommended future splits:

- `MapChromeController`
- `CalloutController`
- `GpxController`
- `RecordingState/RecordingMetrics`
- `WeatherController/WeatherService`
- `CachingController`
- `SearchController`
- `SettingsPanel`
- `AboutPanel`
- `WaypointStore`
- `LogRegisterStore`
- `IrishGridFormatter`
- unit-tested `HillFilterEngine`

## Testing Gap

This is the clearest objective difference.

iOS has meaningful unit and UI tests covering grid references, GPX, waypoint flows, settings persistence, overlays and launch-time import.

Android currently appears to contain only template test files. There is no equivalent safety net for:

- Irish grid formatting/parsing
- hill filters/classification counts
- nearest 100 behavior
- search
- GPX parsing/serialization
- recording smoothing
- implausible jump rejection
- weather parsing
- cache tile calculations
- waypoint persistence
- log register exports
- OpenBareMap style rewriting
- small-screen layout

Before calling the Android port complete, add tests for the pure logic first, then smoke UI tests for the highest-risk flows.

## Missing or Incomplete Features

These are the main items I would not call complete.

### High priority

1. Compass parity with iOS is not proven and likely still incomplete.
2. GPX saved-file management is missing iOS-level rename/delete/share/export behavior.
3. Android has no GPX file-open intent integration.
4. Caching implementation is functionally different and less mature than iOS; partial/retry/resume behavior needs hardening.
5. Android lacks meaningful automated tests.
6. `MainActivity.kt` is too large for safe continued development.
7. Android background recording behavior needs a specific real-device QA pass, especially activity destruction, lock screen, app switch and battery optimization.

### Medium priority

1. Search may not include townlands if iOS uses `TownlandsPlacenames.csv`.
2. Advanced hill filters/presets from iOS are not fully ported if still part of the iOS UI.
3. Weather selected-hill priority may differ from iOS.
4. Android About text needs one final product/legal wording pass.
5. Log Register exports need column/order parity check against iOS.
6. Android color picking is less flexible than iOS color wells.
7. Several dialogs still use native AlertDialog style rather than the custom panel style.
8. Android provider-route behavior needs verification across Coillte, Sport Ireland and Outscape.
9. Android cache readiness can tolerate individual tile failures; iOS status semantics may be stricter.

### Low priority or acceptable platform differences

1. Android-only local tile server for OpenBareMap.
2. Google Maps directions only.
3. Metric-only display.
4. Portrait-only display.
5. Custom attribution info button.
6. Android foreground-service notification during recording.

## Recommended Completion Plan

### Phase 1: Parity hardening

- Manually test every iOS feature against Android on Samsung and Huawei.
- Build a checklist from this report and mark each item as matched, intentionally different or missing.
- Fix Compass/Go To first.
- Fix GPX saved file management second.
- Fix caching edge cases third.

### Phase 2: Logic tests

Add Android unit tests for:

- Irish grid conversion
- classification filters and counts
- nearest 100 setup
- GPX parser/writer
- recording smoothing/ascent/descent
- weather XML parser
- cache tile enumeration and limits
- search matching

### Phase 3: UI smoke tests

Add instrumentation tests for:

- launch
- layer dialog
- settings persistence
- about panel
- filter dialog
- search hill/start/place
- long-press waypoint
- waypoint Go To/delete
- GPX dialog
- weather dialog
- cache dialog

### Phase 4: Modularise after behavior stabilises

Do not do a big rewrite before the behavior is locked. Once parity is confirmed, split `MainActivity.kt` into focused controllers/services so future fixes do not keep disturbing unrelated features.

## Final Verdict

The Android app is a substantial and credible port. It contains most of the core BareGPS Worldwide product and many details from the iOS source of truth.

It is not yet a complete port in the strict sense. The remaining work is mostly behavioral maturity: compass accuracy, GPX file lifecycle, caching reliability, Android lifecycle edge cases, exact search/data parity, small-screen resilience and test coverage.

The right next move is not more cosmetic patching. The right next move is a structured parity pass using this report as the checklist, followed by tests for the logic that makes BareGPS trustworthy: grid references, recording, GPX, filters, search, weather and caching.
