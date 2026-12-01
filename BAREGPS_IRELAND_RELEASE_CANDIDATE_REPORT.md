# BareGPS Worldwide Android Release Candidate Readiness Report

Date: 2026-10-03

Scope: as-is review of the Android project in this repository as a candidate for field validation, closed testing, and eventual free publication on Google Play. This report covers product readiness, engineering readiness, test posture, privacy and policy readiness, release packaging, Play Store publication preparation, and a concrete plan to reach public release.

## Executive Verdict

BareGPS Worldwide Android is a credible release-candidate-level app for field testing and closed testing. It has a clear product identity, a useful offline-first hillwalking feature set, a substantial embedded Irish mapping and outdoor-data package, working GPX workflows, saved waypoints, route overlays, search, weather, logging, export features, and an unusually broad local test footprint for an app of this size.

It is not yet ready for a public Google Play production launch.

That conclusion is not based on missing core value. The app has real value now. The remaining blockers are release, policy, packaging, accessibility, backup/privacy, and operational hardening:

- The current release artifact is an unsigned APK, not a signed Play-ready Android App Bundle.
- Release optimisation is disabled in `app/build.gradle.kts`.
- The embedded asset payload is very large: `app/src/main/assets` is currently about `652M`, the debug APK is about `642M`, and the unsigned release APK is about `632M`.
- Google Play app delivery size limits make the current single large base package a major publication issue.
- Backup and data extraction rules are still template files.
- Privacy policy, Data Safety, foreground service declaration, location declaration, store listing, and publication evidence are not yet productized.
- Accessibility and large-text testing are not complete enough for broad public release.
- `MainActivity.kt` is still large at `1,899` lines, which is manageable for a near-term release but remains the main structural risk.

My assessment:

- **Internal field testing:** ready, with active tracking of results.
- **Closed Google Play testing:** close, once signing, bundle generation, privacy policy, and Play Console declarations are prepared.
- **Open testing:** possible after packaging and field-test confidence improve.
- **Production public release:** not yet. The asset delivery, signing, privacy, foreground-service declaration, backup, accessibility, and store-readiness work must be completed first.

## Current Evidence Snapshot

Repository state observed on 2026-10-03:

- Application ID: `ie.baregps.worldwide`.
- Namespace: `ie.baregps.worldwide`.
- `minSdk`: 24.
- `targetSdk`: 37.
- `compileSdk`: 37.
- Main launcher label: `BareGPS Worldwide`.
- Foreground service declared with `android:foregroundServiceType="location"`.
- Location permissions declared: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`.
- Foreground service permissions declared: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`.
- Notification permission declared: `POST_NOTIFICATIONS`.
- Network permissions declared: `INTERNET`, `ACCESS_NETWORK_STATE`.
- File sharing uses `androidx.core.content.FileProvider`.
- Backup is enabled: `android:allowBackup="true"`.
- Backup rules and data extraction rules are still placeholders.
- `android:usesCleartextTraffic="true"` is set at application level.
- `network_security_config.xml` allows cleartext for `127.0.0.1`, `localhost`, and `openaccess.pf.api.met.ie`.
- Source footprint under `app/src/main/java/ie/baregps/ireland`: 187 Kotlin files.
- Test footprint: 89 Kotlin test files across unit and instrumented test source sets.
- `MainActivity.kt`: 1,899 lines.
- `RecordingForegroundService.kt`: 300 lines.
- `MeanSeaLevelAltitude.kt`: 71 lines.
- `app/src/main/assets`: about `652M`.
- `app/build/outputs/apk/debug/app-debug.apk`: about `642M`.
- `app/build/outputs/apk/release/app-release-unsigned.apk`: about `632M`.
- No `.aab` output was present under `app/build/outputs/bundle` at review time.

Recent verification commands that have passed in this workspace:

```text
./gradlew testDebugUnitTest lintDebug
./gradlew compileDebugAndroidTestKotlin
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=ie.baregps.worldwide.MeanSeaLevelAltitudeInstrumentedTest,ie.baregps.worldwide.RecordingForegroundServiceInstrumentedTest
./gradlew installDebug
```

The targeted connected tests ran successfully on two attached devices:

- `BND-L21 - Android 9`
- `SM-A075F - Android 16`

Important release-process note: the working tree currently contains uncommitted source changes and an untracked `.idea/` directory. A release candidate should be built from a clean, committed, tagged state.

## Product Identity

BareGPS Worldwide is best understood as:

> A privacy-conscious, offline-first Irish hillwalking map and GPX companion.

That is a strong niche. The app should not try to become a generic outdoor social platform, fitness tracker, or general navigation product. Its strongest proposition is practical field utility:

- Irish hills and hill classifications.
- Irish Grid awareness.
- Offline map data.
- Provider route and start-place data.
- GPX recording and GPX file workflows.
- Waypoints.
- Lightweight weather and logging support.
- No account requirement.
- No obvious analytics or advertising model.

The release strategy should lean into that. Store copy, screenshots, permissions explanations, and privacy policy should all make the same promise: the app is for people walking in Ireland who want a focused, local-first map and GPX tool.

## Feature Readiness

### Core Map

The core map experience is substantial.

Implemented:

- Offline OpenBareMap bundle.
- MBTiles-backed local map serving.
- MapLibre-based map display.
- Map style resolution.
- Hill markers.
- Start-place markers.
- Provider trail overlays.
- Imported GPX overlays.
- Saved waypoint overlays.
- Selected trail and selected marker highlighting.
- Scale bar and map chrome.
- Current location marker.
- GPS accuracy display.
- Gesture lock behavior.
- Orientation controls.
- Layer settings.

Readiness assessment:

- The map is feature-complete enough for closed and field testing.
- It is too important to the app to release without real-world testing across older and newer devices.
- The local MBTiles server and large offline assets are central dependencies, so startup, tile serving, low-storage conditions, and cold-launch behavior must remain release gates.

Risks:

- Large map assets dominate the package size.
- MapLibre marker/polyline APIs produce deprecation warnings.
- Portrait-only orientation may be acceptable for a field tool, but Play and large-screen quality guidance should still be considered.

### Outdoor Data

Implemented:

- Hill dataset.
- Hill classification and filtering.
- Highest/nearest hill workflows.
- Logged peak state.
- MountainViews-related data.
- Coillte start and trail data.
- Sport Ireland start and trail data.
- Outscape start and trail data.
- Irish place search assets for populated places.
- Provider route matching.

Readiness assessment:

- The data focus is excellent and gives the app a defensible identity.
- The app should ship with an attribution and data-source audit before public release.
- Data freshness policy should be documented: users should know whether embedded data is static and when updates are expected.

Risks:

- Source attribution must be complete and visible.
- Dataset licenses and redistribution rights must be verified before public launch.
- Any stale route or start-place data could create user trust issues.

### GPX Import, Display, Saving, Sharing, and Recording

Implemented:

- GPX import for waypoints, tracks, and routes.
- Imported GPX display.
- Save imported GPX.
- Saved GPX list.
- Open/show saved GPX.
- Rename saved GPX.
- Share saved GPX.
- Delete saved GPX.
- GPX recording through a foreground service.
- Recording metrics: distance, time, ascent, descent, elevation, accuracy.
- Recording save/discard/resume-style workflow.
- Track cleaning and recording quality policy.
- Mean sea level elevation correction for displayed elevation and exported GPX `<ele>` values.

Readiness assessment:

- The GPX surface is one of the app's strongest features.
- Recording is now close to release-candidate quality, but still needs harsh field testing.
- GPX recording is a trust feature. Data loss during a walk would be a high-severity failure.

Key correctness point:

- Android `Location.altitude` is WGS84 ellipsoid altitude. The app now normalizes usable recorded altitude to mean sea level before it is used for display, ascent/descent metrics, active recording persistence, and GPX `<ele>` export. On newer Android stacks it prefers platform/AndroidX MSL altitude when present. On older Android versions it applies an EGM96 Ireland geoid correction. If no MSL value or supported geoid correction is available, raw WGS84 altitude is not exposed as field elevation.

Risks:

- GPX parsing currently reads text and uses DOM-style parsing. That is acceptable for ordinary walking GPX files but should be bounded before broad public release.
- Very large, malformed, or hostile GPX files need better handling.
- Imported GPX elevation semantics vary. Imported `<ele>` values should be treated as GPX elevation values, not blindly recorrected.
- Long recording sessions need more field evidence under screen-off, low battery, poor GPS, and process-restart conditions.

### Waypoints

Implemented:

- Save waypoint.
- Saved waypoint list.
- Rename waypoint.
- Delete waypoint.
- Go To waypoint.
- Waypoint map overlay.

Readiness assessment:

- The waypoint feature is release-useful.
- It should receive backup/export attention before public launch.

Risks:

- Users may reasonably expect all saved waypoints to survive device migration or app reinstall. Backup policy must be deliberate and documented.
- If waypoints are precise personal locations, the privacy policy and sharing behavior must be clear.

### Search

Implemented:

- Search over app data and Irish place assets.
- Search selection handling.
- Map animation to selected items.
- Suggestion display and typed result categories.

Readiness assessment:

- Search appears appropriately scoped for the app.
- For release, test search performance on low-end devices and after cold launch.

Risks:

- Large local datasets could produce latency on older devices.
- Search should degrade gracefully if optional data fails to load.

### Weather

Implemented:

- Weather service integration.
- Weather display and dialog/controller classes.
- Weather parser tests.

Readiness assessment:

- Weather is useful but should not become a release blocker if network access fails.
- Offline-first positioning means weather should be presented as an optional online add-on.

Risks:

- `openaccess.pf.api.met.ie` is permitted for cleartext in network security config. If HTTPS is available and stable, prefer HTTPS before publication.
- Weather service failures should be quiet and understandable.

### Logs and Exports

Implemented:

- Logged peaks.
- Log register dialog.
- Log summary formatting.
- Hill export workflow.
- CSV export tests.
- Export sharing utilities.

Readiness assessment:

- These are valuable power-user features.
- They should not obscure the core map and recording workflows.

Risks:

- Exported files may reveal personal activity or location history.
- FileProvider exposure should stay narrowly scoped.

## User Experience Readiness

The app is practical, dense, and clearly field-tool oriented. That is good. The danger is that first-time users may feel they are looking at a control surface rather than a map companion.

Strengths:

- Immediate map-centered experience.
- Strong domain focus.
- Useful icon-based controls.
- Many workflows appear reachable without account setup.
- Offline-first value is visible.

Risks:

- The app has many controls and dialogs near the map.
- Icon-only actions must have accessible labels and predictable semantics.
- First-run permission prompts must be contextual.
- Empty states need to be clear for "no GPX", "no saved waypoints", "no GPS fix", "no weather", "no provider route", and "no offline cache".
- Outdoor use demands high contrast and good readability in sunlight.

Release UX requirements:

- Test with system font size at large and maximum.
- Test with display size increased.
- Test TalkBack navigation through main map controls and dialogs.
- Verify all icon-only controls have content descriptions.
- Verify touch targets are large enough.
- Verify dialogs do not trap focus or hide actions below the fold.
- Verify permission-denied states explain what still works.
- Verify recording notification text is clear and user-perceptible.

## Accessibility Readiness

Accessibility is not yet proven enough for production.

The app has many programmatic views, custom controls, icons, and map-adjacent workflows. That makes accessibility work more important, not less.

Required accessibility pass:

- TalkBack labels for every icon button.
- Meaningful state announcements for recording start, stop, save, discard, error.
- Content descriptions for map controls where possible.
- Dialog focus order.
- Minimum touch target size.
- Color contrast audit.
- Large text audit.
- Avoid relying on color alone for selected/logged/filter state.
- Ensure GPX recording controls remain reachable with screen readers.
- Ensure destructive actions have clear confirmation.

Release recommendation:

- Do not publish production until a manual accessibility pass has been completed on at least one older and one newer Android device.

## Engineering Structure

The project has moved beyond a prototype structure. It has a good number of focused classes and testable core modules.

Strengths:

- Many controllers, builders, state objects, and formatters have been extracted.
- Pure logic exists under `core`.
- Data models exist under `data`.
- GPX, weather, search, Irish Grid, cache tiling, filter logic, display logic, and recording metrics are unit tested.
- Foreground-service recording is separated from UI-level recording session state.

Main structural risk:

- `MainActivity.kt` is still `1,899` lines and remains the center of many workflows.

This is not an automatic release blocker. It is a maintenance and regression risk. If field testing is stable, the app can enter closed testing with a large activity. But the public-release plan should include continued extraction from `MainActivity`, especially around:

- Map setup and layer refresh.
- Permission prompts.
- GPX import/open/save flows.
- Recording lifecycle and UI synchronization.
- Search selection.
- Dialog orchestration.
- Offline cache actions.

Architecture direction:

- Do not rewrite.
- Do not migrate wholesale to Compose just because Compose dependencies are present.
- Keep extracting narrow controllers and pure helpers.
- Keep business rules in testable Kotlin objects.
- Make `MainActivity` gradually boring rather than attempting a risky redesign.

## Build Configuration

Current Gradle facts:

- Android application plugin via version catalog.
- Kotlin Compose plugin enabled.
- Compose dependencies present.
- MapLibre Android dependency present.
- `compileSdk` 37.
- `targetSdk` 37.
- `minSdk` 24.
- Java 11 source/target compatibility.
- MBTiles and PBF resources configured as `noCompress`.
- Release optimisation disabled:

```kotlin
release {
    optimization {
        enable = false
    }
}
```

Release implications:

- Target SDK is ahead of the Google Play 2026 target API requirement.
- Minimum SDK 24 is reasonable for older field devices.
- Release optimisation must be deliberately enabled and tested before public release.
- A signed AAB must be produced for Play.
- Keep rules need validation with MapLibre, AndroidX, and app reflection/resource usage.
- Compose dependencies should be kept only if intentionally used.

## Test Readiness

The test footprint is a major strength.

Observed:

- 89 Kotlin test files.
- Unit tests cover many core/display/helper classes.
- Instrumented tests cover Android-specific behavior including app startup, dialogs, manifest, MBTiles server, asset cache, recording service/session, and recent MSL altitude behavior.
- Recent targeted connected tests passed on Android 9 and Android 16 devices.
- `testDebugUnitTest` and `lintDebug` pass in the current workspace when run separately.

Release gate recommendation:

Before any Play track upload, run:

```text
./gradlew clean testDebugUnitTest lintDebug lintRelease assembleDebug bundleRelease
./gradlew connectedDebugAndroidTest
```

If `bundleRelease` is not configured or fails due to signing, fix signing and bundle generation before Play work proceeds.

Additional tests recommended:

- GPX parse failure tests: malformed XML, giant files, missing tags, empty files, huge tracks.
- GPX waypoint-only import tests.
- Recording restore after process death.
- Recording under notification permission denied.
- Recording with location permission revoked mid-session.
- Recording with GPS provider disabled.
- Field elevation tests with known reference points.
- Low-storage behavior for map/cache workflows.
- FileProvider share path tests.
- Backup/restore tests after policy is chosen.

## Runtime Robustness

The app is close enough for serious field testing. Production robustness is not yet proven.

High-priority field-test scenarios:

- Fresh install, no network.
- Fresh install, no location permission.
- Fresh install, notification permission denied.
- GPS cold start.
- Screen off for extended recording.
- App backgrounded during recording.
- App killed during recording.
- Device reboot during active recording.
- Battery saver enabled.
- Low battery.
- Poor GPS/forest/valley conditions.
- Airplane mode.
- Weather unavailable.
- Storage nearly full.
- Huge GPX import.
- Corrupt GPX import.
- Rename/share/delete saved GPX files.
- Save/import/share with non-ASCII names.
- Waypoint save/rename/delete with unusual names.

Field-test exit criteria:

- No data-loss bug in recording.
- No unrecoverable crash during ordinary map use.
- Recording notification is visible and understandable.
- Saved GPX files are valid and importable elsewhere.
- Displayed elevation and GPX `<ele>` are mean sea level values, not raw WGS84 altitude.
- Permission-denied flows remain usable and understandable.
- Battery drain is acceptable for the target walk duration.

## Privacy and Security

The app can have an excellent privacy story if it remains local-first.

Current positive indicators:

- No account requirement observed.
- No advertising SDK observed in Gradle dependencies.
- No analytics SDK observed in Gradle dependencies.
- User data appears primarily local: recordings, waypoints, saved files, preferences.
- GPX sharing appears user-initiated.

Current concerns:

- Privacy policy is not present in the repository.
- Data Safety answers are not drafted.
- `android:allowBackup="true"` is enabled while backup rules are placeholders.
- `data_extraction_rules.xml` is a placeholder.
- `android:usesCleartextTraffic="true"` is broad at the application level.
- Network security config permits cleartext to a weather host as well as localhost.
- FileProvider exposes the app external files path.

Recommendations:

- Write a privacy policy before any external Play testing beyond internal testing.
- Decide precisely which user data is backed up, transferred, excluded, or user-export-only.
- Prefer HTTPS for remote weather if supported.
- Keep cleartext scoped to local tile serving wherever possible.
- Recheck FileProvider paths and ensure only intended export/share files are exposed.
- Do not add analytics before first release unless there is a compelling reason.
- If crash reporting is added, update privacy policy and Data Safety accordingly.

## Backup and Data Retention

This is currently a release blocker.

The app stores user-significant data:

- Saved GPX recordings.
- Imported GPX saved into app storage.
- Saved waypoints.
- Logged peaks.
- Preferences.
- Possibly offline cache metadata.
- Possibly cached/downloaded map data.

Backup decision needed:

1. Back up user-created data, exclude bulky map/cache data.
2. Exclude all precise-location data from cloud backup and provide explicit manual export.
3. Support device-to-device transfer but not cloud backup.
4. Disable backup entirely.

Recommended policy:

- Back up small non-sensitive preferences only if useful.
- Treat GPX recordings and waypoints as precise location data.
- Prefer explicit user export for GPX and waypoint data unless there is a clear, documented reason to cloud-back them.
- Exclude large map/cache files.
- Exclude transient active recording files unless restore behavior is explicitly designed for backup.

Files to update:

- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- Possibly app privacy policy and in-app About/Privacy text.

## Play Store Publication Readiness

### Current Play Readiness Summary

The app is not ready to upload to production.

It may be ready soon for Play internal testing or closed testing if the following are completed:

- Clean, committed release candidate.
- Signed Android App Bundle.
- Versioning policy.
- Privacy policy URL.
- Data Safety draft.
- Foreground service declaration draft.
- Location permission declaration draft, if required by Play Console prompts.
- Store listing draft.
- Screenshots.
- App icon and feature graphic checked.
- Release notes.
- Asset size strategy decision.

### Target API Requirement

Current project target:

- `targetSdk = 37`.

Google Play's current published requirement says that starting 2026-08-31, new apps and app updates must target Android 16 / API 36 or higher, with specific exceptions for other form factors. This project targets 37, so it satisfies that axis as of this report.

Source:

- [Meet Google Play's target API level requirement](https://developer.android.com/google/play/requirements/target-sdk)

### Android App Bundle Requirement and Size

New apps on Google Play must use Android App Bundles. The project currently has APK outputs, including an unsigned release APK, but no observed `.aab` output at review time.

Google Play size rules are a major issue. Official Play Console help states that Google Play has a maximum compressed download size of `200MB` for APKs generated for one device from app bundles, and `100MB` for APKs for apps published with APKs where applicable to older apps. The current APK is far larger than that.

Current observed size:

- Debug APK: about `642M`.
- Unsigned release APK: about `632M`.
- Main assets: about `652M`.

Source:

- [Create and set up your app, maximum size limit](https://support.google.com/googleplay/android-developer/answer/9859152)

Publication implication:

- The current all-assets-in-base-package strategy is the biggest Play publication blocker.

Likely solutions:

- Move the offline map bundle to Play Asset Delivery.
- Split map data into install-time, fast-follow, or on-demand asset packs.
- Reduce/compress embedded assets aggressively.
- Ship a smaller base app and require an explicit offline map download.
- Publish regional/map packs separately only if policy and UX support that.

Recommended direction:

- Keep the base app small enough for Play.
- Use Play Asset Delivery or an explicit first-run offline map download.
- Preserve the offline-first value, but do not force the entire offline payload into the base module if it blocks distribution.

### Foreground Service Declaration

The app uses a foreground service for GPX recording:

- Manifest service: `.RecordingForegroundService`.
- `foregroundServiceType="location"`.
- Permission: `FOREGROUND_SERVICE_LOCATION`.
- Runtime dependency: `ACCESS_FINE_LOCATION` or `ACCESS_COARSE_LOCATION`.

For apps targeting Android 14 and above, Play requires foreground service types to be declared in Play Console. For each foreground service type, Play Console requires:

- Description of app functionality using that foreground service type.
- Description of user impact if the task is deferred or interrupted.
- A video demonstrating the feature and how the user triggers it.

Source:

- [Understanding foreground service and full-screen intent requirements](https://support.google.com/googleplay/android-developer/answer/13392821)

Recommended declaration wording draft:

> BareGPS Worldwide uses a location foreground service only when the user explicitly starts GPX recording. The service records the user's walking track so the app can save a GPX file, calculate distance/ascent/descent/elevation, and continue recording while the screen is off or the app is not in the foreground. The service shows an ongoing notification while recording is active. The user can stop, save, or discard the recording from the app.

User impact if deferred/interrupted:

> If GPX recording is delayed, paused, or stopped by the system, the user's walking track may have missing points, inaccurate distance/ascent statistics, or may fail to save a complete GPX record of the walk. This feature is time-sensitive because the app must record the route as the user is physically moving.

Video evidence required:

- Open app.
- Grant location permission.
- Start GPX recording.
- Show foreground notification.
- Move/background app or turn screen off if practical.
- Return to app.
- Stop recording.
- Save GPX.
- Show saved GPX file.

### Location Permissions

The app declares foreground location permissions. It does not declare `ACCESS_BACKGROUND_LOCATION`, which is good for the current product shape.

Google Play treats device location as personal and sensitive data. Policy guidance emphasizes minimizing scope, requesting in context, using the data only for consented purposes, and ensuring foreground-service location use is user-initiated and temporary.

Sources:

- [Permissions and APIs that Access Sensitive Information](https://support.google.com/googleplay/android-developer/answer/16558241)
- [Understanding location in the background permissions](https://support.google.com/googleplay/android-developer/answer/9799150)

Recommended position:

- Do not add `ACCESS_BACKGROUND_LOCATION` unless absolutely required.
- Explain that location is used for map centering, GPS accuracy, waypoint/Go To context, and user-started GPX recording.
- Make clear that recording runs only after explicit user action and with a visible notification.
- Ensure the app remains useful without location permission where possible: offline map browsing, search, imported/saved GPX viewing, route starts, weather by selected point if supported.

### Data Safety

Every app published on Google Play must complete the Data Safety form, including closed/open/production testing tracks except apps exclusively active on internal testing.

Source:

- [Provide information for Google Play's Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469)

Likely Data Safety analysis for this app, subject to final audit:

- Location data is accessed on device.
- Precise location may be stored locally in GPX files when the user records or saves tracks.
- Location may be shared only when the user explicitly shares/export GPX.
- App activity may be stored locally as logs/recordings.
- No advertising data collection observed.
- No analytics SDK observed.
- No account or personal identity collection observed.
- Weather requests may transmit a queried location/coordinate to the weather service if implemented that way. This must be checked and disclosed accurately.
- Third-party SDK behavior must be reviewed: AndroidX, MapLibre, and any map/weather/network libraries.

Data Safety work required:

- Audit every network request.
- Audit every stored data type.
- Audit every sharing/export path.
- Audit third-party SDK data behavior.
- Decide whether local-only data counts as "collected" under Play definitions for the specific form answers.
- Draft answers, then verify against Play's definitions.

### Privacy Policy

A privacy policy is required for Data Safety and strongly required by the nature of this app.

Privacy policy should cover:

- No account required.
- Location permission usage.
- GPX recording and local storage.
- Waypoints and local storage.
- Saved files and user exports.
- Weather network requests.
- Offline map data.
- Backups and device transfer.
- No sale of personal data.
- No advertising.
- Analytics/crash reporting status.
- Data deletion: uninstall, manual delete, saved file deletion.
- Contact email for privacy questions.

Do not overpromise. If the app contacts a weather service with coordinates, say so.

### Store Listing

Recommended short description:

> Offline-first Irish hillwalking map with GPX recording, waypoints, routes, and Irish Grid tools.

Recommended long description themes:

- Built for Irish hills and walks.
- Offline map bundle.
- GPX record, import, save, and share.
- Waypoints and Go To.
- Irish Grid and GPS accuracy.
- Provider start places and routes.
- Weather where available.
- Local-first and privacy-conscious.

Avoid:

- Safety guarantees.
- Claims that imply official emergency/navigation certification.
- Claims that the map is always complete or current.
- Overstating weather reliability.

Required screenshots:

- Main offline map with hill/start markers.
- GPX recording controls and metrics.
- Saved GPX list.
- Waypoint list or waypoint callout.
- Search result / route start.
- Settings/layers or map style.
- Weather if it looks polished.

Required graphics:

- Launcher icon final audit.
- Feature graphic.
- Phone screenshots.
- Consider tablet screenshots only if layout is acceptable on large screens.

### Release Signing

Current state:

- Unsigned release APK exists.
- No observed signed AAB.

Required:

- Enroll or confirm Play App Signing.
- Create upload key.
- Store upload key securely.
- Add signing config without committing secrets.
- Produce `bundleRelease`.
- Verify the bundle in Play Console internal testing.
- Document who owns the key and recovery path.

### Versioning

Current:

- `versionCode = 1`
- `versionName = "1.0"`

Recommendation:

- Keep `1.0` only if this is genuinely the first public production release.
- Use internal/closed testing version names like `1.0-rc1` only if the build system/store process supports it cleanly. Play requires monotonically increasing integer `versionCode`.
- Define release channels:
  - Internal testing: rapid builds.
  - Closed testing: release candidates.
  - Production: slower, tagged, signed, documented builds.

### Play Console Track Plan

Recommended track sequence:

1. Internal testing.
2. Closed testing with trusted field testers.
3. Open testing only if needed.
4. Production.

Do not go directly from local debug install to production.

Internal testing checklist:

- Upload signed AAB.
- Add privacy policy URL if required by forms.
- Complete required app content declarations enough to upload.
- Test install from Play, not only `adb install`.
- Verify first launch, permissions, recording, saving, sharing, import, and uninstall/reinstall behavior.

Closed testing checklist:

- Recruit real hillwalking testers with varied devices.
- Provide clear test script.
- Collect device model, Android version, route duration, battery behavior, GPS behavior, issues.
- Ask testers to export/share GPX back for validation if comfortable.
- Keep a known-issues log.

Production checklist:

- No unresolved high-severity recording/data-loss bugs.
- No unresolved policy blockers.
- Store listing complete.
- Data Safety complete.
- Foreground service declaration accepted.
- Asset delivery strategy accepted by Play upload validation.
- Accessibility pass complete.
- Signed release bundle generated from a clean tag.

## Publication Preparation Plan

### Phase 0: Freeze the Candidate

Goal: establish a clean baseline.

Tasks:

- Commit or intentionally discard current source changes.
- Exclude `.idea/` from release commits unless project policy says otherwise.
- Run `git status --short` and require a clean tree.
- Tag the candidate, for example `rc-1.0.0-field1`.
- Record exact commit SHA.
- Record device test matrix.
- Save Gradle command outputs for release evidence.

Exit criteria:

- Clean working tree.
- Tagged candidate commit.
- Reproducible debug and release builds.

### Phase 1: Final Field Test

Goal: prove the app behaves as a walking tool, not just as a build.

Test script:

- Fresh install.
- Launch offline.
- Grant location.
- Confirm current location and accuracy.
- Search for a known hill/place.
- Add a waypoint.
- Start GPX recording.
- Walk with screen on.
- Lock phone for part of the walk.
- Background app for part of the walk.
- Reopen app.
- Check recording metrics.
- Stop recording.
- Save GPX.
- Reopen saved GPX.
- Share GPX.
- Import the shared GPX if practical.
- Check displayed elevation reasonableness against expected MSL values.
- Try weather if network is available.
- Delete or rename test artifacts.

Record:

- Device model.
- Android version.
- Build commit.
- Walk duration.
- Battery start/end.
- GPS accuracy behavior.
- Any crashes.
- Any UI confusion.
- GPX validity.
- Whether the recording notification remained visible.

Exit criteria:

- No data loss.
- No crash in core workflows.
- GPX file valid.
- Recording notification visible.
- Elevation plausible.

### Phase 2: Packaging and Size Strategy

Goal: make the app uploadable and installable through Play.

Tasks:

- Generate AAB locally with `./gradlew bundleRelease`.
- Measure generated bundle and estimated per-device download in Play Console.
- If upload fails or generated download exceeds limits, move assets out of the base module.
- Evaluate Play Asset Delivery:
  - Install-time asset pack for required offline base map if under limits.
  - Fast-follow pack for offline map data after install.
  - On-demand packs if multiple regional datasets are created later.
- Consider app-managed download only if Play Asset Delivery is not suitable.
- Keep local MBTiles server compatible with the selected delivery method.
- Add tests for missing/not-yet-installed asset packs.

Exit criteria:

- Play accepts the AAB.
- Per-device download size is within Play limits.
- First-run/offline map UX is clear.
- Map works after Play-delivered asset installation.

### Phase 3: Signing and Release Build Hardening

Goal: produce a real release artifact.

Tasks:

- Configure release signing without committing keystore secrets.
- Enable Play App Signing.
- Create and back up upload key.
- Enable release optimisation.
- Validate keep rules.
- Run release build after optimisation.
- Install release build locally if possible.
- Test map startup, GPX import/export, recording, sharing, weather, and saved files on release build.
- Run `lintRelease`.

Exit criteria:

- Signed release AAB produced.
- Release build behaves like debug build.
- No shrinker/resource issue.
- `lintRelease` passes or has consciously accepted non-fatal warnings.

### Phase 4: Privacy, Backup, and Data Safety

Goal: make the app's data behavior clear, accurate, and policy-ready.

Tasks:

- Inventory all stored files and preferences.
- Inventory all network calls.
- Inventory all user export/share paths.
- Decide backup policy.
- Update `backup_rules.xml`.
- Update `data_extraction_rules.xml`.
- Draft privacy policy.
- Draft Data Safety answers.
- Review third-party SDK data behavior.
- Add in-app privacy/about link or text if appropriate.

Exit criteria:

- Privacy policy URL ready.
- Data Safety answers internally reviewed.
- Backup behavior tested.
- App content declarations consistent with actual app behavior.

### Phase 5: Foreground Service and Location Declarations

Goal: avoid Play policy rejection.

Tasks:

- Draft foreground service declaration.
- Draft location permission explanation.
- Create demonstration video:
  - User starts recording.
  - Ongoing notification appears.
  - Recording continues while app is backgrounded or screen is off.
  - User returns and saves GPX.
- Confirm no `ACCESS_BACKGROUND_LOCATION` is declared.
- Confirm user can stop recording.
- Confirm notification copy is accurate.
- Confirm app does not start recording without explicit user action.

Exit criteria:

- Foreground service declaration ready.
- Location declaration ready if requested.
- Demo video ready.
- App behavior matches declarations.

### Phase 6: Accessibility and UX Polish

Goal: reduce avoidable rejection, bad reviews, and user confusion.

Tasks:

- TalkBack pass.
- Large text pass.
- Touch target pass.
- Contrast pass.
- Empty state pass.
- Permission-denied pass.
- Outdoor sunlight pass.
- Destructive action confirmation pass.
- Store screenshot polish.

Exit criteria:

- No inaccessible critical action.
- Main workflows usable with large text.
- Recording can be started/stopped/saved without visual-only cues.

### Phase 7: Closed Testing

Goal: validate with real users before production.

Tasks:

- Upload signed AAB to internal testing.
- Install via Play.
- Promote to closed testing when internal install works.
- Provide testers with focused scripts.
- Track issues by severity:
  - Critical: crash, recording loss, invalid GPX, cannot launch.
  - High: broken map, broken location, broken saving/sharing.
  - Medium: confusing UI, missing labels, weather failure.
  - Low: copy, polish, minor layout.
- Require at least several real walks, not only desk tests.

Exit criteria:

- No open critical issues.
- No open high issues in core workflows.
- Known medium/low issues documented.

### Phase 8: Production Release

Goal: publish cautiously.

Tasks:

- Build from clean tagged commit.
- Upload production candidate.
- Use staged rollout.
- Monitor vitals.
- Collect tester feedback.
- Prepare hotfix path.
- Keep release notes simple and accurate.

Recommended first production positioning:

> BareGPS Worldwide is an offline-first Irish hillwalking map companion with GPX recording, waypoints, Irish Grid support, provider route starts, and local-first saved files.

Do not overclaim safety. Include a disclaimer that users should carry appropriate navigation backup and should not rely solely on any single app in the hills.

## Barriers and Severity

### Critical Before Production

- Asset/package size strategy.
- Signed AAB and Play App Signing.
- Privacy policy.
- Data Safety.
- Foreground service declaration.
- Backup/data extraction rules.
- Release optimisation and release-build validation.
- Field-test confidence in GPX recording.

### High Before Production

- Accessibility pass.
- FileProvider/share audit.
- Cleartext traffic tightening.
- GPX import bounds and failure handling.
- Complete attribution/license audit.
- Store listing and screenshots.

### Medium Before Production

- MainActivity extraction plan.
- MapLibre deprecation migration plan.
- Compose dependency decision.
- Hardcoded string cleanup.
- Better empty states.
- Low-storage warnings.

### Acceptable for Post-1.0 If Documented

- Full architecture cleanup.
- Full localisation.
- Advanced route direction arrows.
- Cloud sync.
- Account-based features.
- Analytics, preferably omitted unless needed.

## Recommended Go or No-Go Decision

For today's final field test:

- **Go.** The app is suitable for field testing as a release candidate, provided the test is treated as evidence gathering and not as production approval.

For Play internal testing:

- **Conditional go.** Proceed after signed AAB, privacy policy, initial app content declarations, and package-size upload validation are ready.

For Play closed testing:

- **Conditional go.** Proceed after internal testing proves Play install works and the main recording/map workflows survive real use.

For public production:

- **No-go today.** The app needs publication preparation, policy completion, package-size resolution, backup/privacy decisions, accessibility checks, and release artifact hardening.

## Final Assessment

BareGPS Worldwide Android has crossed the line from prototype into serious product candidate. Its value is clear: it is local, practical, offline-oriented, and built around real Irish hillwalking workflows. The GPX, waypoint, map, search, route, and weather features now form a coherent app rather than a collection of experiments.

The work left is not mainly feature work. It is release work:

- Package it correctly.
- Sign it correctly.
- Explain permissions correctly.
- Protect user data correctly.
- Test recording brutally.
- Make the Play listing accurate.
- Keep the app local-first and trustworthy.

If the final field test is clean, this can reasonably move toward Play internal testing. It should not jump straight to public production. A careful internal and closed testing path will protect the app's reputation and, more importantly, protect user trust in the one feature that matters most in the field: recording and preserving where they walked.

## Official References Used

- Google Play target API level requirement: https://developer.android.com/google/play/requirements/target-sdk
- Google Play app setup and maximum size limits: https://support.google.com/googleplay/android-developer/answer/9859152
- Foreground service declaration requirements: https://support.google.com/googleplay/android-developer/answer/13392821
- Permissions and sensitive APIs policy overview: https://support.google.com/googleplay/android-developer/answer/16558241
- Background location permissions guidance: https://support.google.com/googleplay/android-developer/answer/9799150
- Data Safety form requirements: https://support.google.com/googleplay/android-developer/answer/10787469
