# BareGPS Worldwide Android Standalone Project Review

Date: 2026-10-01

Scope: review of the Android project as its own app, intended for future free release on Google Play. This is not a comparison with any iOS origin or port.

## Executive Verdict

BareGPS Worldwide Android is no longer just a prototype. It has a clear product idea, substantial offline mapping capability, a distinctive Irish hillwalking focus, and a surprisingly broad feature set: offline vector/raster map assets, hill/start-place datasets, provider routes, waypoints, GPX import/export/recording, search, weather, logs, filters, sharing, and several test suites.

It is not ready for Play Store release today.

That is not because the app lacks value. It is because release-readiness is currently blocked by concrete engineering and compliance items:

- The release APK is unsigned and release optimisation is disabled.
- Privacy, backup, foreground-service, location, and Play Console declarations are not yet productised.
- The app carries a very large embedded asset payload, currently around 643 MB in `app/src/main/assets` and a 634 MB unsigned release APK.
- `MainActivity.kt` is still doing too much orchestration at 1,872 lines.

My opinionated status: the app is credible for internal testing and field testing, close to a public beta once the release blockers are fixed, but not yet fit for a general Play Store launch.

## What Works Well

The app has a strong standalone identity. It is not a generic map demo: it knows about Irish hills, Irish Grid references, provider trail starts, GPX use cases, and field-navigation behaviours. That gives it a reason to exist.

Feature breadth is already good:

- Offline OpenBareMap bundle with MBTiles, fonts, sprites, attribution, map styling, and an optional Irish Grid overlay across map layers.
- Hill dataset, start-place datasets, provider trails, route matching, and callout cards.
- Search across places and app-specific outdoor data.
- Waypoints with save, rename, delete, and Go To behaviour.
- Saved GPX files with open/show, rename, share, and delete.
- Background GPX recording via an Android foreground service, with metrics, save/discard flow, and sharing.
- GPX import support for tracks and waypoints.
- Weather integration using Met Eireann data.
- Logs and exports, including CSV/PDF-style app utilities.
- Map controls, compass/Go To, scale bar, GPS accuracy, hill count, and lock-map-gesture control.

The test footprint is better than many early Android apps. There are unit tests for core math, Irish Grid, GPX, weather parsing, filters, formatting, cache math, and display helpers. There are also connected Android tests for startup, dialogs, manifest, MBTiles server, asset cache, and recording lifecycle. The latest connected test run passed:

```text
./gradlew connectedDebugAndroidTest
BUILD SUCCESSFUL in 2m 6s
```

There has also been useful extraction into focused classes and boundaries: `GpxFileStore`, `GpxHandlingDialogBuilder`, `GpxHandlingDialogController`, `CalloutCardBuilder`, `CalloutWorkflowController`, `CachingDialogController`, `CurrentLocationRecenterController`, `LocationTrailWorkflowController`, `MarkerBitmapFactory`, `MarkerColorState`, `AppSelectionState`, `MapSettingsState`, `MapOrientationController`, `MapOrientationDisplay`, `MapOverlayRefreshController`, `MapPointActionsController`, `MapStatusOverlayController`, `MapWorkflowController`, `SearchSelectionController`, `SettingsDialogController`, `SettingsWorkflowController`, `HillExportWorkflowController`, `HillFilterEvaluator`, `HillFilterState`, `HillFilterWorkflowController`, `NearestHundredState`, `NearestHundredWorkflowController`, `LoggedPeakState`, `LogRegisterDialogController`, `StartPlaceFilterState`, `StartPlaceRouteQueryController`, `GoToSessionState`, `GoToWorkflowController`, `GoToDialogController`, `GoToLineDialogController`, `GoToDialogSession`, `DisplayRotationProvider`, `DialogTextBuilder`, `ExportDisplay`, `LocationUpdateController`, `LocationAccuracySupport`, `LogSummaryBuilder`, `MapInteractionPolicy`, `BreadcrumbTrailState`, `ImportedGpxMapController`, `ImportedGpxWorkflowController`, `CacheProgressOverlayController`, `CachedOfflineAreaDeleteController`, `CachedOfflineAreaRenameController`, `CachedOfflineAreaState`, `OfflineCacheWorkflowController`, `OfflineRegionDownloadObserver`, `OfflineRegionInventoryController`, `OfflineRegionInventoryLoader`, `RasterTileCacheDownloadController`, `PermissionPromptCoordinator`, `RecordingActionFactory`, `RecordingLifecycleController`, `RecordingLocationPolicy`, `RecordingMetricRowFactory`, `RecordingPersistenceController`, `RecordingSession`, `RecordingServiceController`, `RecordingState`, `RecordingUiTicker`, `RecordingForegroundService`, `SavedGpxFileActionCoordinator`, `SavedGpxFileWorkflowController`, `SavedGpxFilesDialogController`, `SavedWaypointActionCoordinator`, `SavedWaypointRepository`, `SavedWaypointWorkflowController`, `WaypointsDialogController`, `WeatherDialogController`, `LocalMbtilesServer`, `BareGpsRepository`, `WeatherCore`, `GpxCore`, and display/formatter helpers. This is a good direction.

## Product Quality

The app's strongest product quality is that it is practical. It focuses on field use rather than decorative UI. Recent card and dialog changes make the app feel more direct: icon-based waypoint actions, tighter recording controls, clearer saved GPX rows, and a less jumpy recording dialog are all the right kind of polish.

The main product risk is cognitive density. The app does a lot, and most of it sits close to the map. For power users this is good. For first-time users, the app may still feel like a control panel unless the default map screen stays quiet and the deeper tools reveal themselves only when needed.

For a free Play Store app, the best positioning is:

> A privacy-friendly, offline-first Irish hillwalking map and GPX companion.

That is a strong niche. Do not dilute it with general hiking-app bloat.

## Feature Breadth

Current breadth is high for a first Android release.

Core map:

- Offline map bundle.
- Local MBTiles server.
- Map style resolver.
- Scale bar and map chrome.
- Hill and start markers.
- Provider trail overlays.
- Gesture lock.

Navigation:

- Current position and centred map position.
- GPS accuracy display.
- Go To compass.
- Waypoint Go To.
- GPX route/track display.

Outdoor data:

- Hill datasets.
- MountainViews start places.
- Coillte trails.
- Sport Ireland trails.
- Outscape trails.
- Irish place search assets for towns, villages, cities, and related populated places.

GPX:

- Record.
- Background GPX recording service using Android foreground-service mechanics.
- Save, discard, rename, share.
- Import.
- Display saved GPX as polyline.

Utilities:

- Weather.
- Logs.
- Exports.
- Offline cache/support metadata.
- Attribution/about content.

Missing or incomplete from a Play Store perspective:

- User-facing privacy policy.
- Contextual permission education for location and recording notifications.
- Robust release signing and versioning.
- Formal Play Data Safety answers.
- Foreground service declaration text and video/evidence if Play requests it.
- Accessibility pass.
- Field-test pass for battery, GPS loss, background recording, and poor signal.
- Crash reporting or at least a structured no-analytics crash feedback route.
- Clear backup/restore policy for saved user data.

## Structure And Code Quality

The codebase is workable, but it is carrying a centralisation problem.

`MainActivity.kt` is 1,872 lines. It owns too much app state and too many workflows. That makes changes fast in the short term, but it raises the chance of regressions when map state, recording state, dialogs, and permissions interact.

The best thing about the current structure is that extraction has already started. The app has many focused files under `app/src/main/java/ie/baregps/ireland`, plus `core` and `data` packages. The core package is especially valuable because it can be tested without Android.

The weakest structural areas are:

- Activity-level state orchestration.
- Dialog/state coupling.
- Permission and lifecycle logic spread across UI flows.
- Programmatic views with many hardcoded strings and dimensions.
- MapLibre marker/polyline APIs that produce deprecation warnings.
- Compose dependencies enabled while the app is mostly classic programmatic Views.

This does not require a rewrite. It does need continued extraction. The next useful boundary is not "convert everything to Compose"; it is "make recording, waypoints, GPX files, and map overlays explicit state controllers with small APIs."

## Build And Test Findings

Commands run:

```text
./gradlew testDebugUnitTest lintDebug assembleRelease
./gradlew connectedDebugAndroidTest
```

Results:

- Unit tests passed.
- Connected debug Android tests passed.
- Release APK assembled.
- Initial lint run found 9 errors and 117 warnings.
- The 9 lint errors were fixed after this review by adding the missing location-permission contract and guarding Android 8+ vertical-accuracy APIs.
- Follow-up `lintDebug` passed.

Fixed lint errors:

- `LocationProviderSupport.kt`: missing permission annotation/check around `getLastKnownLocation`.
- `MainActivity.kt`, `RecordingForegroundService.kt`, and `RecordingSummaryMapper.kt`: `hasVerticalAccuracy()` / `verticalAccuracyMeters` require API 26, but `minSdk` is 24.

Important warnings and release concerns:

- The custom splash activity has been replaced with the official Android splash screen API.
- Redundant labels in manifest.
- Fixed portrait orientation warnings, including modern Android large-screen behaviour.
- Dependency update warnings.
- Many hardcoded UI strings.
- Unused resources and launcher leftovers.
- Deprecated MapLibre marker/polyline API usage.

The current release artifact is:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

It is unsigned and about 634 MB. That size is a major release-strategy issue.

## Play Store Readiness

Not ready.

Google Play target API requirements are currently satisfied in spirit because the project targets SDK 37. However, Play policy is not only target SDK. As of the current Google documentation, from 2026-08-31 new apps and updates must target Android 16 / API 36 or higher. This app targets 37, which is fine on that axis.

References:

- Google Play target API requirements: https://developer.android.com/google/play/requirements/target-sdk
- Play Console target API help: https://support.google.com/googleplay/android-developer/answer/11926878

Background GPX recording, foreground service, and location are the bigger Play policy areas. The app declares:

- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`
- `POST_NOTIFICATIONS`
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_LOCATION`
- `RecordingForegroundService` with `foregroundServiceType="location"`

For Android 14+ target apps, Play requires foreground service type declarations in Play Console. This is normal for a GPX recorder: Android uses a foreground service with a persistent notification so recording can continue while the app is in the background. The app must be able to explain exactly why recording needs continuous location.

References:

- Foreground service declarations in Play Console: https://support.google.com/googleplay/android-developer/answer/13392821
- Android foreground service type documentation: https://developer.android.com/develop/background-work/services/fgs/service-types
- Google Play location permissions policy: https://support.google.com/googleplay/android-developer/answer/9799150

The app should avoid broad background-location permission unless absolutely necessary. If GPX recording runs only after the user explicitly starts recording and while a persistent foreground-service notification is visible, that is a stronger and more defensible privacy position.

Operational rule for the app: GPX recording should be stopped only by explicit user actions: Stop, Save, or Discard. Activity lifecycle events such as screen rotation, pressing Home, opening another app, or activity teardown should not stop the recording service.

## Immediate Must-Dos Before Any Play Release

1. Keep lint green.

   The original API 26 vertical accuracy errors and the missing location-permission contract have been fixed. Treat `lintDebug`/`lintRelease` as release gates from here.

2. Keep the package identity stable.

   The app has been moved away from the placeholder `com.example...` identity and now uses `applicationId = "ie.baregps.worldwide"`. Treat this as permanent before any Play Store upload; changing it after release would create a separate app.

3. Set up release signing and AAB output.

   Build a signed Android App Bundle for Play, not only an unsigned APK. Decide who owns the Play App Signing key and document the process.

4. Re-enable release optimisation.

   `release { optimization { enable = false } }` is useful during development, but not for a production release. Turn on shrinking/optimisation once keep rules are correct.

5. Decide the asset delivery strategy.

   A 634 MB release APK is a serious barrier. Investigate Android App Bundle size limits, install-time asset delivery, Play Asset Delivery, regional map packs, or optional downloadable map data. The app's offline-first value is real, but the distribution model needs deliberate design.

6. Write privacy policy and Play Data Safety answers.

   The privacy story can be a strength if the app stores most things locally and does not use analytics. Say that clearly and accurately. Do not improvise this at submission time.

7. Complete foreground service and location declarations.

   Prepare exact Play Console wording for:

   - Location permission usage.
   - Background GPX recording implemented through a foreground location service.
   - Why recording needs ongoing location after the user starts recording.
   - What happens when the user stops recording.

8. Replace placeholder backup rules.

   `backup_rules.xml` and `data_extraction_rules.xml` are still template files. Decide whether waypoints, GPX recordings, logs, preferences, and cached map data are backed up, transferred, excluded, or user-export-only.

9. Accessibility pass.

   Check content descriptions for icon buttons, TalkBack labels, touch target size, text scaling, contrast, and dialog focus order. The app has many icon-only controls now; they need accessible names.

10. Field-test recording.

   Test real walks with screen on/off, app backgrounded, GPS weak, battery saver enabled, notification permission denied, and recording interrupted by process death. The app now gives contextual explanations before location and recording-notification permission prompts, but these flows still need real-device usability checks.

## Barriers To Play Store Release

The largest barrier is not one bug. It is the combination of large offline assets, location/foreground-service compliance, and release hardening.

The asset size may force a product decision:

- Bundle all Ireland offline data and accept a very large install.
- Ship a smaller base app and download map packs.
- Split data into optional packages or Play Asset Delivery.
- Offer a minimal online/preview mode and explicit offline download.

For this app, I would protect offline-first as the product promise, but I would not assume a 600+ MB base install is acceptable without testing.

The second barrier is lifecycle correctness. GPX background recording is a trust feature. If it loses data, users will not forgive it. The current code has tests and a foreground service, and activity teardown no longer intentionally stops recording, which is good, but it still needs harsh real-world testing.

The third barrier is store presentation and policy. Play will ask for precise explanations around location, foreground service, and data handling. The app needs those answers prepared before submission.

## Robustness Notes

GPX import is useful but not fully hardened.

The current flow reads GPX input using `readText()` and parses XML via DOM-style parsing in `GpxCore`. That is fine for normal walking GPX files. It is not ideal for huge files, malformed files, or hostile input. Before Play release I would add:

- File size limit or soft warning.
- Better parse error messages.
- Streaming parser or bounded parser for very large GPX files.
- Tests for malformed XML, empty files, giant tracks, multi-segment files, missing names, missing elevations, and unusual timestamp formats.

Weather XML parsing does make an effort to set XML parser safety features. GPX parsing should be checked with the same level of paranoia.

Local MBTiles serving is an interesting solution and appears tested, but it is also a specialised subsystem. Keep its tests, and add stress tests for missing tiles, corrupt MBTiles, repeated startup/shutdown, and low-storage conditions.

## UI And UX

The app is moving in the right direction: tighter map chrome, clearer saved waypoint and GPX rows, less explanatory text, and icon actions where users expect them.

The next UI priorities should be:

- Consistent icon semantics across waypoints, saved GPX, logs, and route cards.
- Accessible labels for every icon action.
- Stable dialog heights; no controls jumping when recording state changes.
- Better empty states for "no waypoints", "no saved GPX", "no GPS fix", and "no provider routes".
- Clear permission-denied states that tell the user what still works offline.
- Large-font testing.
- Sunlight/high-contrast testing outdoors.

Avoid adding a tutorial-heavy first launch. A hiking map app should feel immediate. Use small, contextual affordances instead.

## Security And Privacy

The app's privacy posture can be excellent if kept local-first.

Things to tighten:

- `android:usesCleartextTraffic="true"` is too broad. The network security config only permits cleartext for localhost/127.0.0.1 and `openaccess.pf.api.met.ie`, but the manifest-level flag is still broad. Prefer HTTPS for remote services where possible and keep cleartext scoped only to local tile serving if needed.
- Decide whether exported/shared GPX files may contain precise location history, and make sharing explicit.
- Confirm `FileProvider` paths expose only intended files.
- Avoid adding analytics unless there is a strong reason. If analytics are added, the privacy policy and Data Safety answers become more complex.

## Architecture Direction

Do not rewrite the app.

The codebase is already doing useful work. A rewrite would burn time and probably lose field-tested behaviours. Instead:

- Extract recording state into a controller/repository with explicit states: idle, preparing, recording, paused if supported, stopped-unsaved, saving, saved, error.
- Extract waypoint store and saved GPX store behind interfaces.
- Move map overlay updates into a dedicated map-layer coordinator.
- Move permission flows into a small permission coordinator.
- Keep pure logic in `core` and grow tests there.
- Use ViewModels only where they reduce lifecycle risk; do not add architecture ceremony for its own sake.

The goal is to make `MainActivity` boring.

## Dependencies And Technical Debt

MapLibre is central and appropriate for the app. The deprecation warnings around markers/polylines should be treated as a migration warning, not an emergency. Plan the migration before the current APIs become a blocker.

Compose dependencies are present, but the app is mostly classic Views. Either trim Compose if it is not used, or choose a deliberate migration path for selected screens. A half-Compose, half-programmatic app is fine only if intentional.

Hardcoded strings are currently acceptable for fast iteration, but Play-ready polish needs resources. Even if the app launches English-only, resource strings help consistency and future localisation.

## Suggested Feature Improvements

High-value additions:

- "Resume unsaved recording" flow after app/process restart.
- Export all waypoints as GPX.
- Import GPX waypoint-only files cleanly.
- Track simplification option before sharing.
- Distance/bearing to selected waypoint or GPX start/end.
- Optional route direction arrows on displayed GPX.
- Better saved GPX summary: distance, ascent, duration, date.
- Backup/export bundle for all user data.
- In-app attribution/licenses screen that is complete and easy to audit.
- Low-storage warning before offline map/cache operations.
- GPS quality indicator before and during recording.

Be careful with:

- Social features.
- Accounts.
- Cloud sync.
- Ads.
- Heavy analytics.

Those would weaken the app's simple, trusted field-tool character.

## Recommended Way Forward

### Phase 1: Release Blockers

- Keep lint passing.
- Keep the final package ID stable.
- Configure signed release AAB.
- Turn on release optimisation and verify keep rules.
- Decide asset delivery strategy.
- Replace backup/data extraction templates.
- Draft privacy policy and Play Data Safety responses.
- Prepare foreground service declaration.

Exit criteria: `testDebugUnitTest`, `connectedDebugAndroidTest`, `lintRelease`, and signed release bundle all pass.

### Phase 2: Field Beta

- Use internal testing or closed testing with real hillwalking use.
- Test long recordings, weak GPS, airplane mode, low battery, app backgrounding, phone locked, notification denied, and no network.
- Add lightweight in-app feedback route or email link.
- Track issues manually if avoiding analytics.

Exit criteria: no known data-loss bug in recording, no repeat crash in normal map use, no serious permission-flow confusion.

### Phase 3: Store Polish

- Final launcher assets.
- Store screenshots from real app screens.
- Concise free-app description.
- Full attribution and privacy pages.
- Accessibility pass.
- Versioning policy.

Exit criteria: release candidate can be installed fresh, upgraded, used offline, record/share/import GPX, and survive common lifecycle interruptions.

### Phase 4: Public Free Release

Launch modestly. The first public version should be reliable, not feature-maximal.

Suggested launch promise:

> Offline-first map companion for Irish hills, waypoints, GPX recording, saved tracks, and route starts.

That is enough. The app's niche is clear.

## Overall Assessment

BareGPS Worldwide Android is promising and already useful. The best parts are the domain focus, offline capability, GPX workflows, Irish Grid/location handling, and real test coverage. The weakest parts are release hardening, app-size strategy, lifecycle complexity, accessibility, and the too-large activity at the centre of the app.

My critical take: this is a strong free-app candidate, but only if it is treated now as a product rather than a fast-moving personal build. The engineering work ahead is not glamorous. It is packaging, policy, lifecycle, accessibility, and reliability. Do that work, keep the app privacy-friendly and offline-first, and this could be a genuinely worthwhile Play Store release.
