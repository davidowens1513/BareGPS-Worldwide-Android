# BareGPS Worldwide Android Test Suite

This project has JVM and Android instrumentation coverage for the main Worldwide navigation workflows.

## Current Coverage

### JVM Unit Tests

Run:

```bash
./gradlew testDebugUnitTest
```

Covered areas:

- Irish grid reference formatting, parsing, round-tripping and invalid input rejection.
- Distance and bearing calculations.
- GPX parsing for waypoints, tracks and routes.
- GPX track writing and XML escaping.
- Recording distance, ascent/descent, elevation smoothing and noise handling.
- Offline cache tile enumeration and zoom-range limiting.
- Worldwide coordinate-system selection, formatting and parsing.
- GPX import, saved files, waypoint collections and Go To display logic.
- Recording state, resume policy, location filtering and broadcast-map behaviour.
- OpenBareMap catalogue and download presentation logic.

### Instrumentation Tests

Run after a device is connected and trusted:

```bash
./gradlew assembleDebugAndroidTest
adb -s <device-id> install -r app/build/outputs/apk/debug/app-debug.apk
adb -s <device-id> install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s <device-id> shell am instrument -w ie.baregps.worldwide.test/androidx.test.runner.AndroidJUnitRunner
```

Covered areas:

- Splash and main activity launch smoke tests.
- OpenBareMap bundle source/font/sprite/style asset presence.
- Verification that the retired regional hill, trail and placename assets are not packaged.
- Manifest permissions and portrait-lock declarations.
- Local MBTiles HTTP server routes for fonts, sprites and cached raster tiles.
- Recording foreground-service active flag and active recording JSONL restore.

## Current Device Notes

- Huawei `3RP4C18306001449` has run the instrumentation suite successfully.
- Samsung `R8YY91EXWST` was visible but unauthorized during this test build; accept the USB debugging prompt on the phone before running the instrumentation suite there.

## Important Gaps Still To Add

These need stable test hooks or further refactoring:

- Compass/Go To UI and sensor behavior.
- Full map chrome visual assertions after MapLibre style load.
- Cache download retry/resume behavior against real network failures.
- Saved GPX rename/delete/share behavior once implemented.
- Background recording under lock screen / app switch / battery optimization conditions.
- Screenshot tests for small phones.

## Recommended Next Step

Move more pure logic out of `MainActivity.kt` and into tested helpers. The current suite tests the new helper layer and packaged Android assets; broader UI behavior will become easier to protect once the main activity has stable view IDs/content descriptions and smaller controllers.
