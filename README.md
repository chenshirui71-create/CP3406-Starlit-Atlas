# Starlit Atlas

A night-sky learning app for secondary school students, built with Kotlin and Jetpack Compose.
Students learn constellations and planets, request current International Space Station (ISS) snapshots, and
practise reading the sky, all while the app demonstrates privacy-respecting design.

**Author:** Shirui Chen (15030262)  
**Course:** CP3406 Assessment 3, Education App  
**Status:** Phase 8 (v0.8.0): Scheme B “Orbital Atlas” across every destination, with an engraved observatory dock/rail, true-data progress widgets and grouped settings. Verified on 27 November 2026: app/device-test builds, 78 JVM tests and 29 Android 35 device tests passed.

## Why this app

My Assessment 2 ethics presentation argued that apps should collect the minimum data, ask for
permission in context, and keep unrelated features working when a user says no. Sky observation is a
good test of that argument: this learning app can use a broad area for regional forecasts. Local weather can vary substantially, so forecasts will not be presented as a guarantee of viewing conditions. Starlit Atlas turns those principles into
checkable behaviour.

## Planned features

| Area | What it does | Technology |
| --- | --- | --- |
| Home | Tonight's sky summary, live ISS card, daily astronomy picture | Retrofit, Room cache |
| Learn | Constellation and planet quizzes, ISS prediction challenge, trajectory and inference activity (to be designed with scientific limitations) | Compose, Room |
| Progress | Accuracy, streaks, mastery and badges | Room aggregate queries, Flow |
| Settings | Calm mode, sound, volume, difficulty, privacy control centre | DataStore |
| Tonight's sky | Sky forecast from approximate location or a typed city | Open-Meteo, runtime permission |

## Architecture

Single-activity app using MVVM with a repository layer and Hilt dependency injection.

```
data/      local storage (DataStore, Room) and remote APIs (Retrofit), behind repositories
domain/    plain Kotlin models and rules (quiz scoring, coordinates, distance, Moon-phase estimate)
ui/        theme, shared components, navigation and one package per screen
di/        Hilt modules
```

- **State:** each screen has a ViewModel exposing a `StateFlow`; UI collects it with lifecycle awareness.
- **Navigation:** Navigation Compose with type-safe routes and a custom labelled observatory dock/rail. The dock becomes a rail at 600dp; pages use a centred width limit and large-font widget stacking.
- **Storage:** Room for learning data and statistics, DataStore for preferences.

## Privacy and ethics design

Currently implemented: offline learning requires no account or location. The ISS feed connects only
after a button press; it sends no learner coordinates or quiz records. The provider sees the network
IP address and standard request metadata. Settings → Privacy & data explains network fields, shows stored-row counts, and provides confirmed learning-history deletion and separate weather-cache clearing. This is a feature disclosure, not a request-history log.

These decisions come from my Assessment 2 research and the ACS codes it applied.

- **Planned location minimisation:** use only approximate location and round it before forecast requests.
- **Planned in-context permission:** request location from the sky feature, with a manual-city alternative.
- **Implemented:** offline learning and the ISS activity need no user-location permission.
- **No ads or analytics SDKs.** `allowBackup=false` disables standard Android cloud backup. Device-transfer behaviour can vary by manufacturer; this is not an absolute data-exfiltration guarantee.
- **Fonts are bundled:** displaying text makes no online font requests. This does not conceal ISS API traffic.
- **Restrained persuasion:** no streak anxiety; ambient music is off by default; calm mode stops motion.

## Getting started

1. Open the project in Android Studio (a recent stable release) and let Gradle sync.
2. No API key is needed for the current ISS and weather features. APOD is not implemented;
   the NASA BuildConfig placeholder is reserved for later work and is not currently used.
3. Run on a device or emulator with Android 8.0 (API 26) or newer.

Run the tests:

```
./gradlew testDebugUnitTest            # JVM unit tests
./gradlew connectedDebugAndroidTest    # Use a dedicated test emulator; full journey saves a practice round
```

## Roadmap

- [x] Project skeleton, theme, starfield background, adaptive navigation
- [x] Settings screen backed by DataStore, with unit tests
- [x] Room database and prefilled constellation/planet foundations
- [x] Four-question text-based practice, answer review and persistent statistics
- [x] Optional ISS position feed, coordinate grid and hemisphere learning activity
- [x] ISS three-snapshot prediction challenge, touch/coordinate input and saved results
- [ ] Full-orbit exploration and richer visual learning content
- [x] Tonight's sky for Singapore/Brisbane city presets, with Room weather cache
- [ ] City search or optional approximate device-location input (not implemented)
- [x] Bundled original sound effects and opt-in ambient audio, lifecycle and audio-focus handling
- [x] Privacy & data: location-not-used disclosure, network-field explanations, stored counts, confirmed learning-history deletion and separate weather-cache clearing
- [ ] Optional future input methods and broader preference-reset controls (not part of the current deletion scope)

## Phase 6: privacy and data controls

- Settings → Privacy & data shows quiz-round, saved-answer, ISS-result and weather-cache counts from Room flows.
- Delete learning history requires confirmation. One transaction deletes quiz attempts, cascaded answers and ISS results, then advances a history revision. Bundled learning content and DataStore preferences remain.
- Old quiz/prediction drafts cannot save against the new revision. Successful deletion returns Home and clears saved tab stacks; a newly started round works normally.
- Weather-cache clearing is separate and uses the forecast repository mutex to coordinate with an already-running fetch. It does not reset learning records.
- AtlasDatabase upgrades from v1/v2 to v3 through additive migrations, preserving previous results. SkyCacheDatabase stays v1.
- No GPS/background-location permission is declared. The Android-settings button opens the app's operating-system settings; it does not pretend to revoke a permission the app never requested.
- Online disclosures list chosen public-city coordinates/forecast fields or satellite sample times/units. Providers see IP metadata. Local deletion does not erase provider logs and is not a secure-erasure guarantee.
- New checks cover cancellation/confirmation, count failures, duplicate confirmation, rollback on failed deletion, preserved migrations and rejected stale drafts. Verified on 27 November 2026: 70 JVM tests and 23 Android 35 device tests passed, with zero failures, errors or skipped tests. The app and device-test APKs built successfully.

See [Phase 6 checking steps](docs/PHASE6_START_HERE.md). Those visual/audio changes are implemented in Phase 7 below. Physical-device/emulator listening and performance checks are still required.

## Credits and licences

- Cormorant Garamond and Space Mono fonts, SIL Open Font License 1.1 (see `docs/licenses`).
- ISS source: https://wheretheiss.at/w/developer
- Weather: Open-Meteo, CC BY 4.0. https://open-meteo.com/
- Planned additional data source: NASA APOD.

## AI assistance

Generative AI (Claude and ChatGPT) assisted with planning, code and test drafts for this project. Its use is recorded in the
separately submitted Declaration of AI-Generated Material. Phase 7 also uses an AI-generated decorative hero illustration and AI-assisted procedural illustration/audio code; see `docs/ASSET_CREDITS.md`.

## Phase 2: what is implemented

- Eight offline guide entries and 24 questions: two topics, three difficulty levels, four questions per pool.
- First use validates and seeds the bundled JSON inside one Room transaction.
- Four Room entities: celestial objects, questions, completed attempts and answer records.
- Foreign keys, an attempt-to-answers relation, JSON option conversion, aggregate statistics and Flow queries.
- A nested learning navigation graph with typed quiz arguments and a result ID.
- SavedStateHandle preserves question order, choices and session identity across normal state restoration.
- Each answer locks on its first selection and reveals an explanation. Partial rounds are not recorded.
- A completed round and its answer snapshots commit together. A unique session ID prevents duplicate results.
- Statistics report weighted accuracy, recent attempts, topic performance and session duration.
  Session duration includes pauses/background time. It is not active learning time or proof of mastery.
- The offline learning feature needs no network, account or location. Phase 3 adds a separate optional ISS connection.

The constellation practice currently teaches concepts and reasoning in text. Visual constellation
recognition, badges and streaks remain planned. The ISS prediction activity is added in Phase 5 below.
The durable learning schema was version 1 through Phase 4. Phase 5 introduces version 2 with
an additive migration that creates the ISS prediction table and preserves existing quiz records.

## Validation status (26 November 2026)

The initial editing environment had no Android SDK and could not download Gradle. Build and test
validation therefore runs in GitHub Actions. Earlier phases were also checked locally by the student.
Verified CI checkpoints and their exact scope are recorded below.

Test suites include:
- JVM: scoring/ID matching, rejected incomplete/duplicate/invalid answers, empty accuracy,
  seed integrity and option punctuation conversion.
- Instrumented: Room seeding, atomic rollback, cascading deletion and repeated-save idempotence.
- Compose: choosing an answer reveals the explanation and unlocks submission.

The accompanying development checks validate the actual JSON and SQL queries with host Python/SQLite.
The host checks passed for the 24-question content, DAO SELECT syntax, aggregate totals, duplicate insertion, transaction rollback and cascading deletion.
Those checks do not compile Kotlin or replace Room/Compose tests. Record the Android build and test
results only after running them in Android Studio.

After a successful build, Room exports a schema into `app/schemas`. Commit the real generated schema.
See `docs/PHASE2_START_HERE.md` for local checks and a truthful commit suggestion.

## Learning content sources

The question wording, distractors and explanations are original teaching drafts based on facts from:
- IAU, The Constellations: https://www.iau.org/IAU/Astronomy-FAQs/Constellations.aspx
- NASA Space Place, What Are Constellations?: https://spaceplace.nasa.gov/constellations/en/
- NASA Mercury facts: https://science.nasa.gov/mercury/facts/
- NASA Venus facts: https://science.nasa.gov/venus/venus-facts/
- NASA Jupiter facts: https://science.nasa.gov/jupiter/jupiter-facts/
- NASA Saturn facts: https://science.nasa.gov/saturn/facts/

Sources are displayed with the guide entries and question explanations. No external images were copied.

## Phase 3: optional ISS Lab

- Home and Learn link to a new ISS Lab screen. Opening the screen does not make a network request.
- The user chooses to fetch an ISS position from `GET https://api.wheretheiss.at/v1/satellites/25544?units=kilometers`.
- Retrofit and kotlinx.serialization decode required fields; unknown fields are tolerated. Invalid values,
  missing fields, unexpected satellite IDs and units produce an error rather than invented coordinates.
- A singleton repository serialises requests, reuses successful samples for 30 seconds and applies
  a five-second retry cooldown after an attempted request. It never polls in the background.
- Timeouts, HTTP failures and malformed responses are recoverable. Refresh failure retains the last
  valid snapshot and labels it as the previous sample, with its provider timestamp in UTC.
- The static coordinate grid is a learning aid, not a map, ground track, prediction or visibility forecast.
- A hemisphere question gives immediate feedback, locks the first choice and resets for a new snapshot.
  Choices restore for the same in-memory snapshot. ISS exploration does not change Room quiz statistics.
- ISS samples are in memory only. No new tables or schema changes; existing learning records remain intact.
- The provider receives the requester's IP and normal metadata. No learner location or learning history
  is sent. Online access is optional; the existing offline features remain available.

### Phase 3 verification

The student confirmed Phase 2 runs locally. The Phase 3 Python/SQLite content checks passed.
New JVM tests cover coordinate boundaries, JSON mapping, network requests using MockWebServer,
30-second cache expiry, retry cooldown, refresh failures, ViewModel state and request concurrency.
Compose device tests cover answer feedback/locking and retry availability.

GitHub Actions now runs the host checks, JVM tests, app build and compilation of device tests.
Compiling device tests does **not** run them on a device. See the latest Actions run for its actual
result; do not treat the presence of a workflow as a pass. Local manual checks are in
`docs/PHASE3_START_HERE.md`.

Verified CI checkpoint: commit `ec3d82003265573f1b5ad54545567e42607e264d` passed
`testDebugUnitTest`, `assembleDebug` and `assembleDebugAndroidTest` on 26 November 2026:
https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45779027911
This verifies compilation and JVM tests, not device interaction or the live provider's availability.

## Phase 4: Tonight's sky and data structure

- Home now has its own nested navigation graph containing the landing page and Tonight's sky.
  The Home tab remains selected in its sky screen, and the learning graph stays separate.
- Two public city-area presets: Singapore (1.3, 103.8) and Brisbane (-27.5, 153.0).
  Choosing a city sends nothing; pressing Load connects. No GPS or location permission.
- Open-Meteo provides hourly cloud cover, rain probability, sunset and next sunrise.
  Requests use two days, UTC epoch timestamps and the chosen city's named time zone.
- The planning window is 18:00–06:00 local time (12 hourly samples), **not** astronomical darkness.
  Missing samples/values produce an unavailable summary rather than being treated as clear or dry.
- Cloud summaries use this app's educational rules: average 0–25% mostly clear, 26–60% mixed,
  above 60% cloudy (average is displayed as an integer). These are not validated observing scores.
  Rain is the maximum hourly probability in the window, not the probability of any rain all night.
- A separate disposable `SkyCacheDatabase` stores at most one snapshot per city. It reuses fresh
  data for 15 minutes, labels same-night stale fallback on connection failure, and prunes records
  older than 24 hours on the next load. A previous local date is never called tonight.
- Through Phase 4, the durable learning database stayed at version 1; Phase 5 adds a preserving migration. Cache clearing
  touches only weather data. This separation lets weather retention differ from learning history.
- A lifecycle-aware local clock updates date/age labels. It never polls the network.
- Approximate Moon phase is computed locally for 21:00 in the chosen city using a mean cycle
  of 29.530588 days and a reference new Moon of 24 January 2001, 13:07 UT. This simplified
  educational model is not an ephemeris and does not calculate moonrise, moon altitude or visibility.
- Visual restyling, button polish and audio are deferred until the functional structure is complete.

### Sources and limits

- Open-Meteo forecast API: https://open-meteo.com/en/docs
- Open-Meteo data licence/terms: https://open-meteo.com/en/terms
- CC BY 4.0: https://creativecommons.org/licenses/by/4.0/
- NASA/GSFC phase table (reference and varying synodic cycles):
  https://eclipse.gsfc.nasa.gov/phase/phases2001.html
- NASA phase concepts: https://science.nasa.gov/moon/moon-phases/

Weather is attributed in the screen. Planning-window summaries and teaching notes are app-derived.
Regional forecasts cannot guarantee local visibility; cloud cover alone excludes haze, light pollution,
twilight and horizon obstructions. No composite safety or visibility score is claimed.

### Phase 4 verification

Added JVM tests cover city-local midnight, 12-hour windows, missing/invalid data, cloud thresholds,
mean lunar-cycle behaviour, request parameters, cache age boundaries, stale fallback, city isolation,
corrupt cache recovery, cancellation on city change and cache deletion. Added device tests cover
real Room cache operations and the explicit-load city-selection flow. GitHub Actions runs JVM tests
and compiles device tests; actual device interactions and live-provider access need local checks.
See `docs/PHASE4_START_HERE.md`. Record a pass only from an actual successful run.

Verified Phase 4 CI checkpoint: `deb95e27de79a0fb3b64f4fa8eb69bb404cebb88` passed
52 JVM tests (0 failures, 0 errors, 0 skipped), `assembleDebug` and `assembleDebugAndroidTest`
on 26 November 2026. This includes the 18 new Phase 4 JVM tests.
https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45788838414
Device tests were compiled, not executed; live weather access and device interaction remain local checks.

## Phase 5: interactive ISS prediction practice

- Learn → ISS Lab → prediction challenge. One request obtains provider-computed samples at
  t−10 minutes, t and t+10 minutes. Response order is checked by timestamp, not array position.
- Students use the earlier/current samples to place a guess on a coordinate grid or enter coordinates.
  Submission reveals the provider's forecast and saves a unique round exactly once in Room.
- The target is an orbital forecast computed in advance, not a later observation. No ten-minute wait
  or background tracking occurs. Two samples do not uniquely determine an orbit.
- Error is a spherical-Earth great-circle distance between ground subpoints (radius 6371 km).
  Practice points = max(0, 100 − round(errorKm/100)); this rule is app-designed, not mastery.
- Feed and challenge share a serial request gate with at least 1.25 seconds between requests.
- SavedStateHandle retains a fixed round, guess and identity across state restoration. A restored
  round checks Room for a committed result before accepting changes. Failed saves can be retried.
- Learning Room database v1→v2 adds only `iss_prediction`, without clearing or replacing quiz tables.
  The weather cache remains separate. Progress has Quizzes and ISS challenges sections.
- Added JVM tests cover distance/date-line/pole cases, score boundaries, API parameters, shared
  throttling, state restoration, save errors and duplicate taps. Device tests create a genuine v1
  database with Room, migrate to v2 and check retained answers, new records and duplicate saving.
- CI now includes an Android 35 emulator job. A configured job is not a pass: consult its actual run
  result. Live-service availability and human interaction remain separate manual checks.

### Confirmed final-design backlog

The current implementation is a functional prototype. The student's requested final direction remains:
retro star atlas × dreamlike stardust × future technology, with deep-space backgrounds, orbital line art,
restrained luminous accents, parchment knowledge panels and bundled fonts.

Still to implement: age-appropriate astronomy illustrations/diagrams, more visual question content,
button feedback, original ambient audio and interface sounds. Audio controls currently store preferences
but do not play audio yet; nothing should be described as completed sound design. Final layout should
use activities, diagrams and expandable explanations rather than long blocks of text. Calm mode,
text scaling, readable contrast and accessible input alternatives remain requirements.

Source: https://wheretheiss.at/w/developer
Local steps and a verification record: `docs/PHASE5_START_HERE.md`.

### Verified Phase 5 checkpoint

Commit `8cc32d580e647843f986f1123a519c3e83477dc2`, 26 November 2026:
- JVM: **64 tests, 0 failures, 0 errors, 0 skipped**.
- App and instrumented test APKs compiled successfully.
- Android 35 emulator: **15 device tests, 0 failures, 0 errors, 0 skipped**.
  This includes real Room v1→v2 migration with retained quiz answers, duplicate-save checks,
  cache operations and Compose interaction tests including manual coordinate submission.
- These automated tests use controlled/fake network responses. They do not verify live-service
  availability or all device sizes, touch interactions and visual quality.

Run: https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45793666830
Final visual/audio acceptance brief: `docs/FINAL_VISUAL_AUDIO_BRIEF.md`.

### Verified Phase 6 checkpoint

[GitHub Actions run 45949928085](https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45949928085) passed both jobs on 27 November 2026. The two quiz route/deletion checks run on real Android rather than JVM framework stubs. Automated tests use isolated databases; visual, audio and full navigation checks on the student device remain separate.

## Phase 7: illustrated discovery and real audio

- Image-led Home with compact destination tiles, a bundled decorative hero and an adaptive centred page. No new image/font server request is made.
- Learn shows one selected practice topic at a time. Illustrated field-guide entries expand on request. All 24 questions, answer explanations and source links remain available.
- Original Compose teaching schematics cover the eight guide entries, planet comparisons and the ISS. They are labelled schematic/not to scale; star-pattern drawings are illustrative and not official sky maps. Decorative Moon art is not a tonight-phase prediction.
- Primary actions use a restrained gradient outline and a pressed state. ISS prediction markers differ by shape as well as colour. Progress visualises actual practice accuracy, not mastery or invented achievements.
- The static sky layer caches its gradients. Only 64 dust points update at 10 Hz while the Activity is resumed; Calm mode stops this and navigation/press scaling. Native system control feedback remains available.
- Four locally synthesised effects play for primary actions, correct answers, reflective feedback and returning from the result page. Sound effects and opt-in ambient music use the saved volume. Settings includes Test sound and playback status.
- Music uses asynchronous MediaPlayer preparation and Android audio focus. It pauses on transient loss, stops playing outside the resumed Activity, and requires a music-toggle action after permanent focus loss/denial. SoundPool effects are short and foreground-only. One root owner releases both on disposal/rotation; navigation does not create extra players.
- Audio preparation/lifecycle and real-Activity navigation have device checks. CI captures isolated test-screen previews for review; those previews contain only test-installation data.
- AtlasDatabase remains v3 and cache schema v1. No records, preferences, API contracts or permissions are reset by this update.

Verification on 27 November 2026: 78 JVM tests and 25 Android 35 device tests passed, with zero failures, errors or skipped tests. App and device-test APK builds succeeded. The device test prepared the actual bundled media, confirmed music playing, paused/resumed it, checked mute/off states and released the player. Home and expanded field-guide screenshots from the real test Activity were reviewed; the initial Learn capture caught its transient loading state, followed by successful field-guide/navigation assertions. These checks do not measure audible quality, long-session performance, large-font layouts or tablet behaviour on the student's hardware.

[Verified Actions run 45956869236](https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45956869236).

See [Phase 7 steps](docs/PHASE7_START_HERE.md) and [asset origins](docs/ASSET_CREDITS.md).

## Phase 8: Scheme B / Orbital Atlas

User-selected direction: retro observatory journal, antique gold line work, warm ivory text, indigo chart panels, engraved scales and custom instrument glyphs. The decorative Home hero remains bundled. The design is implemented with Compose drawing and components; the earlier A–D concept sheet is not an app screenshot or a source of statistical values.

- All ten destinations share the visual system: Home, Learn (including field guide), Progress, Settings, quiz, saved result, ISS Lab, prediction challenge, sky forecast and Privacy & data.
- `AtlasPanel`, `AtlasHeader`, `AtlasGlyph`, `AtlasGauge` and `AtlasPair` unify frames, section identity and responsive layout. The theme supplies an explicit warm-ivory default content colour above the starfield, including text outside cards. Primary actions use warm instrument labels; secondary actions remain outlined; destructive confirmation entry has a distinct warm-red edge.
- The four labelled navigation instruments are compass, sky chart, orbit and instrument dial. The 600dp layout keeps them in a rail, compact in short landscape windows, with a scroll fallback for unusually large text. Route restoration and saved drafts still use the existing Navigation Compose routes.
- Progress reads existing complete Room summaries. It presents actual practice accuracy, rounds, session duration (including pauses), ISS best score and forecast error. No-history values show a dash rather than invented zero-percent accuracy or a sample score. Topic bars use actual counts; recent records are explicitly recent, not a fabricated complete weekly trend or mastery score.
- Settings groups sound/volume, motion, difficulty and privacy. At large font sizes, widget pairs and difficulty choices stack for readability. Audio playback ownership/focus/lifecycle code is unchanged.
- The starfield retains the Phase 7 resumed-only 10Hz/64-point policy; ornamentation is static. No new image service, animation loop, permission, analytics or network request is introduced by the theme.
- Schema versions remain learning v3 and weather cache v1; all existing settings keys, learning rules and API contracts are preserved.

Verification on 27 November 2026: app and device-test APK builds succeeded; 78 JVM tests and 29 Android 35 device tests passed, with zero failures, errors or skipped tests. Run: https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45966460287 . The actual Activity completed a four-question quiz, saved and read its result in Progress, visited the guide and secondary destinations, and retained its prediction route after rotation. All four navigation instruments were asserted visible in landscape. Additional tests cover empty/actual-summary widgets, 1.6x font-size reachability and the theme's unframed default text colour. Twelve actual screen captures were produced; all destination styles were reviewed, and final captures confirmed the default-text and compact-rail fixes.

These checks ran on a fresh GitHub Actions emulator. Use a dedicated test emulator for a manual `connectedDebugAndroidTest` run: the complete journey writes one practice round to the target app installation. Screenshots contain test-installation records, not the student's saved data. The suite does not establish audible sound quality, long-session performance or every tablet/font-size combination on the student's hardware.

See [Phase 8 checking steps](docs/PHASE8_START_HERE.md). Planned APOD, full-orbit exploration, trajectory/privacy experiments, badges/streaks and city search remain unimplemented; this theme update does not mark them complete.
