# BareGPS Worldwide Android Test Suite

This project now has a real starter test suite covering the highest-risk logic identified in `IOS_ANDROID_PORT_REVIEW.md`.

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
- Weather XML parsing and forecast construction.
- Offline cache tile enumeration and zoom-range limiting.
- Search result mixing for hills, start places and Irish places.
- Hill classification derivation and height-band filtering.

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
- Core Ireland data loading from packaged assets.
- Plausibility check for the Carrauntoohil hill record.
- Provider start-place datasets for MountainViews, Coillte, Sport Ireland and Outscape.
- Provider trail-detail loading for Coillte, Sport Ireland and Outscape.
- OpenBareMap bundle source/font/sprite/style asset presence.
- Placename asset presence for search expansion.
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
- Hill/start callout layout and action behavior.
- Weather dialog UI layout.
- Cache download retry/resume behavior against real network failures.
- Saved GPX rename/delete/share behavior once implemented.
- Background recording under lock screen / app switch / battery optimization conditions.
- Screenshot tests for small phones.

## Recommended Next Step

Move more pure logic out of `MainActivity.kt` and into tested helpers. The current suite tests the new helper layer and packaged Android assets; broader UI behavior will become easier to protect once the main activity has stable view IDs/content descriptions and smaller controllers.
