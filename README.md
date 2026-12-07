# BareGPS Worldwide Android

BareGPS Worldwide Android is the native Android port of BareGPS Worldwide. The
behavioural specification is the iOS app, version **2.0.2 (build 136)**.
The Android implementation reuses proven MapLibre rendering, offline-map, GPX,
waypoint, Go To and foreground-service recording foundations, while following
the Worldwide iOS product rather than the regional Android app.

The intended result is product parity: controls should be in the same places,
defaults and navigation results should agree, and a user moving between iOS and
Android should recognise the app immediately. Android continues to provide its
native permission screens, document picker, notifications, and system settings.

## Current status

- Independent Android application ID: `ie.baregps.worldwide`
- App version target: `2.0.2` (`versionCode` 136)
- Minimum Android version: Android 7.0 / API 24
- Baseline MapLibre, GPX, waypoint, Go To, and recording code imported
- Worldwide map catalogue includes all 256 current Android editions, presents structured country and classification metadata, and can securely refresh package metadata from the production catalogues
- Catalogue validation accepts up to 1,024 regions and 20 MB while preserving the legacy two-line title fallback
- Verified downloads, Wi-Fi-only default, installation, selection, and removal are wired into Settings
- Installed OpenBareMap regions switch automatically as the map centre moves, with OpenTopoMap fallback outside downloaded coverage
- Navigation, Files, recording and Settings surfaces follow Worldwide build 136
- Map Layer reports the active downloaded region or OpenTopoMap fallback, and OpenBareMap exposes the build-136 detail controls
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

## Release build and publication

Release signing is deliberately external to the tracked Gradle configuration.
Keep the BareGPS Worldwide keystore, alias and passwords outside Git.

1. Pull the required Git LFS files, run the unit tests and build the unsigned
   release APK:

   ```bash
   git lfs pull
   ./gradlew testDebugUnitTest assembleRelease
   ```

   When a test phone is connected, also run the instrumented device tests:

   ```bash
   ./gradlew connectedDebugAndroidTest
   ```

2. Sign `app/build/outputs/apk/release/app-release-unsigned.apk` with the
   existing BareGPS Worldwide release certificate. Use Android Studio's
   **Generate Signed App Bundle or APK** workflow or the Android SDK
   `apksigner` tool. Do not add signing credentials to `build.gradle.kts`,
   `gradle.properties`, the README or any tracked file.

3. Name the signed release using the version and build number, for example:

   ```text
   BareGPS-Worldwide-2.0.2-136-release.apk
   ```

4. Verify the signed APK before distribution:

   ```bash
   apksigner verify --verbose --print-certs BareGPS-Worldwide-2.0.2-136-release.apk
   aapt dump badging BareGPS-Worldwide-2.0.2-136-release.apk
   unzip -t BareGPS-Worldwide-2.0.2-136-release.apk
   shasum -a 256 BareGPS-Worldwide-2.0.2-136-release.apk
   ```

   Confirm that:

   - APK Signature Scheme v2 and v3 verification both pass.
   - There is one signer.
   - The signing-certificate SHA-256 digest is
     `93664ae621448ff1d638cdc78c3feca0ce5407ec13b7fa5b5fcba332f0ceebec`.
   - The package is `ie.baregps.worldwide`.
   - `versionName` is `2.0.2` and `versionCode` is `136`.
   - The minimum Android SDK is 24.

5. Record the final APK SHA-256 in the release notes or checksum file. If the
   APK changes, sign it again and repeat every verification step, even when the
   version and build number remain unchanged.

6. Generate the bundled Android catalogue from the structured Worldwide
   metadata and current app-bundle catalogue. The generator enforces the same
   1,024-region, 20 MB and classification contract as the app.

7. Upload the APK to the Apps by Onzy production asset bucket under its exact
   versioned filename. In the `AppsByOnzy-Website` repository, add the path to
   `site/assets/tracking-catalog.json`, regenerate the download catalogue and
   deploy the download worker. Verify an HTTP `HEAD` request and a one-byte
   range request against the public download URL.

8. Keep the BareGPS Worldwide Android download button disabled until the final
   device tests and remote checksum verification pass. Enable the button and
   publish BareGPS.com only after release approval.

## Porting order

1. Establish and test the independent Worldwide application identity.
2. Implement the OpenBareMap region catalogue, downloads, updates, validation,
   background continuation, and offline restart behaviour.
3. Remove Ireland-only product features while retaining Ireland as a map region.
4. Port Worldwide search and all coordinate/grid display modes.
5. Match recording, GPX, waypoints, Go To, settings, and About flows.
6. Complete side-by-side parity and device tests against iOS build 136.

Field-navigation software must be tested on target devices and should never be
the user's only navigation aid.
