# Starlit Atlas

A night-sky learning app for secondary school students, built with Kotlin and Jetpack Compose.
Students learn constellations and planets, track the International Space Station (ISS) live, and
practise reading the sky, all while the app demonstrates privacy-respecting design.

**Author:** Shirui Chen (15030262)  
**Course:** CP3406 Assessment 3, Education App  
**Status:** Phase 2 (v0.2.0): offline learning, Room-backed results and progress. Online features remain planned.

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
domain/    plain Kotlin models and logic (moon phase, sky score, location rounding)
ui/        theme, shared components, navigation and one package per screen
di/        Hilt modules
```

- **State:** each screen has a ViewModel exposing a `StateFlow`; UI collects it with lifecycle awareness.
- **Navigation:** Navigation Compose with type-safe routes and an adaptive bar/rail
  (`NavigationSuiteScaffold`) that adapts to phones, tablets and foldables.
- **Storage:** Room for learning data and statistics, DataStore for preferences.

## Privacy and ethics design

These decisions come from my Assessment 2 research and the ACS codes it applied.

- **Data minimisation:** only approximate location is ever requested, rounded before any network call.
- **In-context consent:** location is asked for only when the user opens "Tonight's sky".
- **Refusal costs nothing:** every learning feature works without location; a city can be typed instead.
- **No backups, no ads, no third-party analytics SDKs.** Cloud backup is disabled in the manifest.
- **Fonts are bundled** instead of loaded online, so no third party sees app usage.
- **Restrained persuasion:** no streak anxiety; ambient music is off by default; calm mode stops motion.

## Getting started

1. Open the project in Android Studio (a recent stable release) and let Gradle sync.
2. Optional: get a free key at https://api.nasa.gov and add `nasa.api.key=YOUR_KEY` to
   `local.properties`. Without it the app uses NASA's rate-limited `DEMO_KEY`.
3. Run on a device or emulator with Android 8.0 (API 26) or newer.

Run the tests:

```
./gradlew testDebugUnitTest            # JVM unit tests
./gradlew connectedDebugAndroidTest    # Compose UI tests (needs a device or emulator)
```

## Roadmap

- [x] Project skeleton, theme, starfield background, adaptive navigation
- [x] Settings screen backed by DataStore, with unit tests
- [x] Room database and prefilled constellation/planet foundations
- [x] Four-question text-based practice, answer review and persistent statistics
- [ ] ISS tracking and prediction challenge
- [ ] Tonight's sky with approximate location and manual city entry
- [ ] Sound effects and ambient audio
- [ ] Privacy control centre (permission status, data sent, delete all data)

## Credits and licences

- Cormorant Garamond and Space Mono fonts, SIL Open Font License 1.1 (see `docs/licenses`).
- Planned data sources: Open-Meteo, wheretheiss.at and NASA APOD.

## AI assistance

Generative AI (Claude and ChatGPT) assisted with planning, code and test drafts for this project. Its use is recorded in the
separately submitted Declaration of AI-Generated Material.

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
- No network, account or location is needed for this stage. Online sky/ISS/APOD features are still pending.

The constellation practice currently teaches concepts and reasoning in text. Visual constellation
recognition, badges, streaks and a knowledge-based ISS lab are later features.
The Room schema is version 1. There is no fabricated migration demonstration; future schema changes
will need a real migration that preserves existing attempts.

## Validation status (26 November 2026)

The original skeleton was reported as running by the student. The Phase 2 changes have **not** been
compiled or run on Android in the editing environment: the Gradle 8.9 download failed with
`Network is unreachable`, and no Android SDK/emulator is available there.

Added tests, ready to run locally:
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
