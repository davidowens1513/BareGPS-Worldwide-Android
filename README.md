# BareGPS Ireland Android

BareGPS Ireland Android is an offline-first hillwalking map and GPX companion for Ireland. It combines a bundled MapLibre/OpenBareMap map, Irish hill data, Irish Grid support, start-place datasets, GPX recording/import, waypoints, route overlays, weather, logs, and local export tools in a single native Android app.

The app is designed for practical field use: most core map, search, waypoint, GPX, and hill-list features continue to work without a data connection once the app is installed.

## Features

- Offline vector and raster map assets for Ireland using a bundled OpenBareMap data package.
- Hill, start-place, route, placename, townland, and Irish Grid support.
- Current-location display, recentering, north-up and heads-up orientation modes.
- GPX recording through an Android foreground location service.
- GPX 1.1 export with `creator="BareGPS Ireland Android"` and per-trackpoint timestamps for recorded tracks.
- GPX import for tracks, routes, and waypoints.
- Saved GPX file list with open, rename, share, and delete actions.
- Saved personal waypoints with colour selection, rename, delete, and Go To actions.
- Go To guidance for selected hills, waypoints, and map points.
- Nearest 100 hill list from current position, map centre, or grid reference.
- Hill logging and export.
- Weather lookup for selected locations.
- Offline cache management and bundled map attribution.

## Recording Notes

GPX recording is implemented with `RecordingForegroundService`, so active recordings can continue while the app is in the background with a persistent Android notification. Accepted points are written to an active JSON-lines recording file, then saved as GPX when the user chooses to save.

Recorded GPX files are written as GPX 1.1 and include:

- A GPX root `creator` stamp: `BareGPS Ireland Android`.
- Track and segment structure.
- Latitude and longitude for each track point.
- Mean sea level elevation where available.
- Per-point UTC timestamps.

Imported GPX files can be saved back into the app, but imported output is currently simplified compared with the original source file.

## Requirements

- Android Studio
- Android SDK with compile SDK 37 support; Android 7.0 / API 24 or later on the device
- Git LFS for the bundled map databases
- The JDK supplied with Android Studio; Java/Kotlin compilation targets Java 11
- A physical Android device or emulator for instrumentation tests

The project uses Gradle wrapper scripts, so a local Gradle installation is not required.

## Build

Clone the repository, restore its map resources and build the debug APK:

```bash
git lfs install --local
git lfs pull
./gradlew assembleDebug
```

Run JVM unit tests:

```bash
./gradlew testDebugUnitTest
```

Run connected instrumentation tests with a device attached and trusted:

```bash
./gradlew connectedDebugAndroidTest
```

Connected test orchestration can uninstall its app installation during cleanup. Use a dedicated test device or back up personal data first. See [test instructions](TEST_SUITE.md) for the manual install-and-instrument sequence.

## Project Structure

- `app/src/main/java/ie/baregps/ireland/` - Android app source.
- `app/src/main/java/ie/baregps/ireland/core/` - Pure Kotlin core logic for GPX, grid references, geo math, search, weather, recording metrics, and cache tiling.
- `app/src/main/assets/` - Bundled app data, provider route/start datasets, placenames, and OpenBareMap assets.
- `app/src/test/` - JVM unit tests.
- `app/src/androidTest/` - Android instrumentation tests.
- `TEST_SUITE.md` - Test coverage notes and device-test instructions.

## Privacy

BareGPS Ireland is built around local-first use. Location data, saved waypoints, logs, and GPX recordings are stored on the device unless the user explicitly chooses to export or share them.

The app asks for location permission to show current position, calculate bearings/distances, support Go To, and record GPX tracks. It uses a foreground service notification while GPX recording is active.

## OpenBareMap

The app bundles **OpenBareMap 2.0.0** for the whole island of Ireland, including Northern Ireland and offshore islands. It includes smoothed **20 m contours**, 100 m index lines, smoothed land cover, hillshade, townlands, national/county borders, fonts and cliff/bog textures. Local boundary lines are omitted. Paths and footways are saturated green; tracks are orange-brown, with distinct dash patterns and prominent strokes over higher-ground fills.

No separate map import is required. The bundle is in `app/src/main/assets/OpenBareMap.bundle/`; its manifest and checksum list identify the copied resources. Allow storage for both the installed APK and the extracted offline map. [OpenBareMap](https://github.com/davidowens1513/OpenBareMap) supplies the shared map resources; Garmin uses a separate device profile.

The app resolves resources through a local tile server. Cache directories are keyed by package checksums. Dense SQLite tile payloads are read in chunks, and sprites with pixel ratios above the renderer's limit are adapted in the app cache while preserving their logical size. Bundled source resources remain checksum-identical.

### Legend and markers

The legend under **About → OpenBareMap** uses bold dark text, prominent symbols and enhanced colour swatches. Tap it for a full-screen view, pinch to zoom and drag to move; **Close legend** returns to About.

Hill and start markers use these zoom bands:

| Zoom | Appearance |
| --- | --- |
| 11 and above | Full marker with internal symbol |
| 9 to below 11 | 12 dp coloured dot |
| 7 to below 9 | 9 dp coloured dot |
| Below 7 | 6 dp coloured dot |

Dots retain provider/status colours; selected dots have a yellow outline. Icons update in place after camera movement when the zoom band changes.

### Validation and attribution

The current code has **284 passing JVM tests**. Three marker-image checks pass on the Samsung SM-A075F, including dot sizes, selection outlines and full-size artwork. The current map-resource checksums and displayed legend are verified, and the debug build is installed on the Samsung. Field and performance acceptance are separate. [Map validation records](OPENBAREMAP_VALIDATION.json) distinguish the current resource checks from earlier integration checks; [test instructions](TEST_SUITE.md) describe the test suite.

OpenStreetMap-derived data is subject to the Open Database Licence. Terrain Tiles / Mapzen composite elevation includes Copernicus EU-DEM, USGS and NOAA. Full source and font notices are bundled in:

- `app/src/main/assets/OpenBareMap.bundle/ATTRIBUTION.txt`
- `app/src/main/assets/OpenBareMap.bundle/terrain-attribution.html`
- `app/src/main/assets/OpenBareMap.bundle/provenance/`

## Status

This repository is an active Android implementation of BareGPS Ireland. It has meaningful unit and instrumentation coverage, but field-navigation software should still be tested carefully on real devices, outdoors, with battery optimization and background-recording behaviour checked before relying on it for long walks.

## Current Limitations

- Background GPX recording should be field-tested on target devices, especially with lock screen, app switching, and battery optimization enabled.
- The bundled offline map assets make the app substantially larger than a network-only map app.
- A top-level project license has not yet been added.

Do not rely on this app as your only navigation aid in the hills. Carry appropriate maps, compass/GPS equipment, and the skills to use them.

## License

No top-level project license file is currently included in this repository. Check the bundled asset attribution and license files before redistributing map data or derived builds.
