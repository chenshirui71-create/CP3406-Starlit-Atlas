# Starlit Atlas

An English-language astronomy learning app for secondary school students, built with Kotlin and Jetpack Compose.

**Author:** Shirui Chen (15030262)  
**Course:** CP3406 Assessment 3 — Education App  
**Version:** 0.9.0 / Phase 9. The original functional backlog is implemented with the scientifically qualified scope below. Verified on 28 November 2026: app/device-test builds, 95 JVM tests and 34 Android 35 device tests passed; the separate real-reset journey also passed.

## What students can do

| Module | Implemented behaviour |
| --- | --- |
| Home | Bundled cosmic hero, four-question mission, learning/ISS entries, latest loaded tonight forecast and planning score, explicit Singapore/ISS summary update, loaded NASA story/image preview and APOD entry. Nothing connects automatically when Home opens. |
| Field guide | Eight offline illustrated concept entries for constellations and planets, expandable explanations and source links. |
| Concept quizzes | 24 questions: two topics × three difficulty pools × four questions. Immediate feedback, locked first answers, completed-round review and Room results. |
| Visual recognition | Four simplified patterns: Orion, Cassiopeia, Crux and Scorpius. Guided, independent and rotated practice modes; one four-pattern round, feedback, explanations and idempotently saved results. |
| ISS Lab | Optional current-position snapshots and a hemisphere exercise. |
| ISS orbit window | Local coarse world map, ten provider-computed ground samples from now through +90 minutes, date-line breaks, time slider and coordinate table. User-enabled updates run every 60 seconds only while the screen is visible and resumed. |
| ISS prediction | Guess a ground position ten minutes ahead by touch or coordinates; compare with the provider's forecast, calculate great-circle error and save practice points. |
| Trajectory/privacy experiment | Ten fictional trajectories; reveal one to four time/region observations, see matching candidates narrow, and compare coarser regions. It collects no personal trajectory data. |
| Tonight's sky | Singapore/Brisbane presets, cloud/rain summaries, sunset/next sunrise, approximate local Moon phase, hourly details and explicit loading. |
| Area explorer | Search cities using Open-Meteo Geocoding or optionally request one coarse foreground location fix. Round to 0.1° before storage/transmission, review the area and explicitly load its forecast. Declining permission preserves city search and learning. |
| Planning score | App-defined rule `100 − 0.8 × mean cloud% − 0.2 × maximum hourly rain%`, rounded to 0–100. Unknown inputs give no score. Formula/limits are disclosed; this is not a validated visibility or safety rating. |
| NASA APOD | Explicitly load latest published metadata, optionally fetch the image from its host, open videos externally without autoplay, and save/remove local favourite metadata. Title/date/credit are retained. |
| Progress | Actual concept accuracy, rounds, session time, topic summaries, recent quiz/ISS records, ISS error/points, visual recognition accuracy by pattern, five badges, daily activity and a current learning streak. |
| Foreground study time | Learn-graph time while the Activity is resumed, saved in short intervals. Stops in the background. Separate from attempt-session time, which includes pauses. Neither metric proves attention. |
| Settings | Local effects, opt-in ambient music, volume, calm mode, difficulty and privacy controls. |
| Privacy & reset | Disclosure of network fields, permission status/settings link, stored-data counts, confirmed learning-history deletion, separate weather-cache clearing and confirmed Android app-data reset. Full reset closes the app and removes local records/settings/favourites/caches/state. |

## Getting started

1. Clone this repository, then open its root folder in Android Studio (the folder containing `settings.gradle.kts`).

   ```sh
   git clone https://github.com/chenshirui71-create/CP3406-Starlit-Atlas.git
   ```

   Sign in with an authorised GitHub account if this repository is private. Let Gradle sync, install any requested Android SDK components, select the `app` run configuration and a device, then click Run.
2. Android API 26 or newer. Compile/target API 35, Java 17.
3. NASA APOD uses the current official WordPress JSON feed and defaults to its public `DEMO_KEY`. A personal key is optional: add `nasa.api.key=YOUR_KEY` to git-ignored `local.properties`. Never commit it. Like any client-side API key, a key embedded in an APK can be extracted; this configuration prevents Git publication, not extraction from installed code.
4. ISS, weather and city search need no API key. Service availability and rate limits can prevent an online load; offline learning remains available.
5. Approximate location is optional and requested only after Use approximate location. A network-location provider may be unavailable on an emulator; city search is the alternative.

See [Phase 9 walkthrough](docs/history/PHASE9_START_HERE.md) for entrances and checks.

## Architecture and persistence

- Single Activity; Compose, Navigation Compose typed routes, MVVM/Repository, Hilt and lifecycle-aware StateFlow collection.
- `data/` holds existing learning/settings/weather/ISS layers; `expedition/` groups the additional astronomy activities, repository contract and implementation, rules, Room entities and screens; `di/` supplies dependencies.
- Learning Room database v4 preserves v1→v2→v3 history and adds recognition, badge, daily-stat, favourite, observation-cache and study-time tables through explicit migrations. No destructive fallback is used.
- Existing quiz attempts/answers and ISS results still save atomically; a history revision prevents old drafts recreating cleared history. Visual recognition uses the same revision and a stable round ID.
- Daily summaries are derived from completed records; badges retain their first unlock. Confirmed learning-history deletion also removes recognition, badges, daily summaries and study-time records, while keeping bundled content, preferences, favourites and weather data.
- Preset weather remains in the independent SkyCacheDatabase v1. Searched/coarse areas use `observation_cache`; both are reused for 15 minutes, with same-night stale fallback and 24-hour pruning on subsequent load. Clear their respective caches in Privacy or use the full reset.
- Fonts, decorative hero, schematics and original audio are bundled. The B / Orbital Atlas design uses dark indigo, gold engraved frames, ivory body text and custom instrument glyphs. At 600dp the dock becomes a rail; compact landscape and large-font layouts are supported.
- Calm mode stops the starfield/navigation/press motion. The starfield retains 64 particles at 10Hz only while resumed. Ambient audio is off by default, obeys audio focus, pauses outside the app and is released by its root owner.

## Honest scientific and functional limits

- The four visual star drawings are original simplified teaching schematics, not IAU boundaries, accurate astrometry or a map for tonight. Familiarity means at least three recognition attempts and 80% historical accuracy in these drawings; it is not validated real-sky mastery.
- The orbit map is a coarse equirectangular geographic overview. Segments approximate a ground track; a position above an area does not mean the ISS is visible there. The 90-minute window is not an exact orbital-period claim.
- Prediction targets are forecasts computed in advance, not observations collected ten minutes later. A few ground points do not uniquely determine a physical orbit.
- The privacy experiment is a finite synthetic candidate set, not a reproduction of de Montjoye et al. The 2013 finding applies to their particular mobile dataset, not every app, person or orbital trajectory.
- Weather windows are 18:00–06:00 in the selected zone, not astronomical darkness. Searched areas account for local daylight-saving transitions. The simple score excludes Moon brightness, haze, light pollution and horizon obstructions. Regional weather cannot guarantee local conditions.
- Moon phase uses a mean 29.530588-day cycle. It does not calculate altitude, moonrise, illumination at the observer or visibility.
- APOD favourites store metadata/URLs, not offline image files. Image loads are capped and downsampled; large or unsupported media may fail gracefully. Copyright may belong to individual creators.
- Streaks count completed activities by the device's local date (today or a continuing streak ending yesterday). Breaks do not remove already earned badges. Foreground time is approximate and a sudden process exit may lose its final short interval.

## Privacy and network behaviour

No accounts, advertising SDKs, analytics or background-location permission. Only `ACCESS_COARSE_LOCATION` is declared alongside Internet access.

| User action | Data leaving the device |
| --- | --- |
| City search | Typed name, language and result count → Open-Meteo Geocoding / GeoNames |
| Forecast load | Preset or rounded area coordinates, zone and forecast fields → Open-Meteo |
| ISS snapshot/track/challenge | Satellite ID, sample timestamps and units → wheretheiss.at |
| APOD load | NASA API key and request parameters → NASA |
| Load APOD image / open video | Request to the displayed media host, with normal browser/client metadata |

All contacted providers can see IP/request metadata. Guesses, quiz answers, badges, study records and favourites are not uploaded. Location access is one-shot and cancellable; no route history is retained. Revocation affects future access, not already saved coarse areas. Android settings manages permission; clearing caches/reset manages saved local data. Local deletion does not erase provider logs or promise forensic erasure. Standard Android cloud backup is disabled; manufacturer transfer behaviour can vary.

## Validation

Verified on **28 November 2026**: **95 JVM tests and 34 Android 35 device tests, zero failures/errors/skipped**. App and test APK builds succeeded. All 15 destinations were exercised; 19 real test-screen captures were produced and reviewed, including visual recognition/review, the synthetic experiment, orbit/area/APOD entries, the compact journal and landscape navigation. The device journey denied coarse permission and confirmed that city search remained usable. Preserving migrations, idempotent recognition saves, stale-draft rejection, rounded forecast requests/cache reuse, favourites, data-driven widgets and audio lifecycle were tested.

The independent reset journey restored the APK after instrumentation cleanup, completed a genuine four-question quiz, confirmed its stored record, pressed the actual reset confirmation, relaunched the app and checked empty quiz/answer/ISS/recognition/journal/favourite/forecast counts and zero recorded foreground time. This ran only on a fresh CI emulator, not the student's installation.

Best-effort CI probes for the current NASA APOD feed, Open-Meteo city search and the ten-sample ISS track succeeded. The forecast probe encountered a connection error in that run; a separate workspace recheck on the same day returned HTTP 200 with 48 hourly samples. These observations describe endpoint availability at those moments, not a guarantee of future service uptime. Deterministic device navigation remains separate from these live-provider probes; it does not pretend that every remote-load button was exercised live on the student's hardware.

[Verified Actions run 46124664177](https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/46124664177). Tested source commit: `d8293aeebeef1a38e7f9ec3c6fef8837daf0f0d5`. Subsequent result-recording edits are documentation only. Six explorer ViewModel tests additionally check opt-in networking, coarse selection restoration, single-flight/cancellation, failure recovery, answer locking and stale completion after deletion.

```
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Use a **dedicated test emulator**. The connected tests write practice records and temporarily revoke the test app's coarse permission. `tools/run_device_checks.sh` additionally resets all data in the target app after successful instrumentation. Never run that script against an installation whose data you want to keep.

`tools/probe_public_apis.py` reports best-effort live API reachability separately from deterministic tests; an upstream outage is not a fake successful response. Tests do not establish long-session performance, audible quality or every device/font combination.

## Sources, assets and licences

- IAU constellation definitions: https://www.iau.org/IAU/Astronomy-FAQs/Constellations.aspx
- NASA Space Place: https://spaceplace.nasa.gov/constellations/en/
- NASA StarChild constellation names: https://starchild.gsfc.nasa.gov/docs/StarChild/questions/88constellations.html
- NASA planet facts: https://science.nasa.gov/solar-system/planets/
- NASA Moon phases: https://science.nasa.gov/moon/moon-phases/
- NASA/GSFC phase reference: https://eclipse.gsfc.nasa.gov/phase/phases2001.html
- ISS API and sampling limits: https://wheretheiss.at/w/developer
- Open-Meteo weather/geocoding and attribution: https://open-meteo.com/en/docs and https://open-meteo.com/en/docs/geocoding-api (weather CC BY 4.0; geocoding based on GeoNames).
- NASA APOD API: https://science.nasa.gov/wp-json/wp/v2/apod-basic/ and https://api.nasa.gov/assets/files/apod/APOD-APIs-and-RSS-info.pdf ; retain individual image credits.
- de Montjoye et al. (2013): https://doi.org/10.1038/srep01376
- Bundled Cormorant Garamond / Space Mono: SIL OFL 1.1; see `docs/licenses`.
- Original illustrations, generated decorative hero and local audio origins: [asset credits](docs/ASSET_CREDITS.md). No map-tile service is used.

## AI assistance

AI assisted planning, explanations, code/test drafts, refactoring, original procedural artwork/audio and the decorative hero. Record the actual assistance in the separately submitted course declaration; do not describe assisted implementation as independently authored work. The app's educational content and scientific claims still require the student's review and understanding.

## Repository guide

- `app/src/main`: production code, bundled content and resources.
- `app/src/test` / `app/src/androidTest`: JVM and device tests.
- `docs/ASSET_CREDITS.md` / `docs/licenses`: attribution and font licences.
- `docs/history`: historical phase walkthroughs; old pending-feature notes are not current limitations.
- `tools`: reproducible content validation, original audio generation and CI/device checks. See [tool guide](tools/README.md).

Explorer ViewModels depend on an `ExpeditionRepository` interface, expose read-only state flows and do not access Room or HTTP clients. The default repository still coordinates several related explorer features; a future expansion could split weather, media and journal implementations further.

