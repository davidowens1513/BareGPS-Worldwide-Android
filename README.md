# BareGPS Worldwide Android

BareGPS Worldwide Android is the native Android port of BareGPS Worldwide. The
behavioural specification is the released iOS app, version **2.0.1 (build 135)**.
The Android implementation reuses proven MapLibre rendering, offline-map, GPX,
waypoint, Go To and foreground-service recording foundations, while following
the Worldwide iOS product rather than the regional Android app.

The intended result is product parity: controls should be in the same places,
defaults and navigation results should agree, and a user moving between iOS and
Android should recognise the app immediately. Android continues to provide its
native permission screens, document picker, notifications, and system settings.

## Current status

- Independent Android application ID: `ie.baregps.worldwide`
- App version target: `2.0.1` (`versionCode` 135)
- Minimum Android version: Android 7.0 / API 24
- Baseline MapLibre, GPX, waypoint, Go To, and recording code imported
- Worldwide map catalogue includes all 136 current Android editions and can securely refresh package metadata from the production catalogues
- Verified downloads, Wi-Fi-only default, installation, selection, and removal are wired into Settings
- Installed OpenBareMap regions switch automatically as the map centre moves, with OpenTopoMap fallback outside downloaded coverage
- Navigation, Files, recording and Settings surfaces follow Worldwide build 135
- Map Layer reports the active downloaded region or OpenTopoMap fallback, and OpenBareMap exposes the build-135 detail controls
- Worldwide online place search is active through Android's geocoder
- Automatic, Irish Grid, British National Grid, ITM, Lat/Long, UTM and MGRS display and entry are implemented
- Go To Coordinates works offline from the destination-pin control
- Named GPX waypoint collections can be imported, persisted, filtered, managed and exported

Ireland-specific hill lists, logging, trail starts, weather and placename
datasets have been removed. Ireland remains available as a downloadable map
region, and Irish Grid and ITM remain valid Worldwide coordinate choices.

## Reference projects

- `../BareGPS-Worldwide` — iOS behaviour, wording, layout, and defaults
- `/Users/davidowens/AndroidStudioProjects/BareGPSIrelandAndroid` — Android base
- `../OpenBareMap` — Android map packages, catalogue data, and package installer

## Build

The project requires Android Studio, Android SDK 37, and the bundled Gradle
wrapper. Large `.mbtiles` assets are stored with Git LFS.

```bash
git lfs install --local
git lfs pull
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Porting order

1. Establish and test the independent Worldwide application identity.
2. Implement the OpenBareMap region catalogue, downloads, updates, validation,
   background continuation, and offline restart behaviour.
3. Remove Ireland-only product features while retaining Ireland as a map region.
4. Port Worldwide search and all coordinate/grid display modes.
5. Match recording, GPX, waypoints, Go To, settings, and About flows.
6. Complete side-by-side parity and device tests against iOS build 135.

Field-navigation software must be tested on target devices and should never be
the user's only navigation aid.
