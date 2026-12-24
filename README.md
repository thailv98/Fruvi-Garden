# Fruvi Garden

Fruvi Garden is an offline Android fruit game for children and families. Players can:

- slice fruit in five game modes
- blend smoothies in the Smoothie Lab
- grow a fruit garden that keeps growing while the app is closed
- play seven learning games
- browse a bilingual Fruit Book
- make music on fruit xylophone bars
- play a pass-and-play match with a friend

All artwork is drawn in code, and all music and sound effects were synthesized for the project. The app has no ads, no in-app purchases, no accounts, no analytics and no network access. It requests no Android permissions.

| | |
|---|---|
| Package | `com.fruvi.garden` (debug: `com.fruvi.garden.debug`) |
| Version | 1.0.0 (versionCode 1) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 36 |
| Languages | English, Vietnamese (switchable in Settings) |
| Orientation | Portrait |

## Build

Requirements:

- JDK 17 or newer.
- Android SDK with platform 36 and build-tools.
- `local.properties` with `sdk.dir=...` (git-ignored).

Debug APK:

```bash
./gradlew :app:assembleDebug
```

Unit, integration and Robolectric UI tests:

```bash
./gradlew :app:testDebugUnitTest
```

Lint:

```bash
./gradlew :app:lintDebug
```

Release APK and App Bundle. These are R8-minified and unsigned until you add your own signing config (see RELEASE_CHECKLIST.md):

```bash
./gradlew :app:assembleRelease :app:bundleRelease
```

Instrumented tests (needs a connected device or emulator):

```bash
./gradlew :app:connectedDebugAndroidTest
```

Optional screenshot tour, rendered with Robolectric:

```bash
./gradlew :app:testDebugUnitTest --tests '*ScreenshotTour*' -Dfruvi.screenshots=true -Dfruvi.screenshotDir=/absolute/output/dir
```

Regenerate the original audio assets:

```bash
python3 tools/generate_audio.py
```

## Project layout

```
app/src/main/java/com/fruvi/garden/
  core/        audio, common (time, locale), database (Room), datastore, design system, DI, navigation, game engine
  domain/      catalogs (fruits, recipes, achievements, missions, challenges, decorations, quiz), learning, models, use cases
  data/        repository implementations (progress, smoothies, garden, missions, achievements, learning)
  feature/     one package per screen group (home, gameplay, smoothie, garden, collection, learning, encyclopedia,
               twoplayer, music, parent, about, settings, splash)
app/src/test/  JVM unit tests, Room integration tests, Robolectric Compose UI tests, screenshot tour
app/src/androidTest/  instrumented smoke tests for real devices
app/schemas/   exported Room schemas (v1, v2)
tools/         audio generator
licenses/      third-party font licence (Baloo 2, SIL OFL 1.1)
```

## Documentation

- [ARCHITECTURE.md](ARCHITECTURE.md): layers, data flow, persistence and key decisions
- [GAME_DESIGN.md](GAME_DESIGN.md): modes, scoring, economy, garden, learning
- [FEATURES.md](FEATURES.md): feature and screen inventory
- [TESTING_REPORT.md](TESTING_REPORT.md): what was run, and what was not
- [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md): steps the developer must finish before upload
- [PRIVACY_POLICY.md](PRIVACY_POLICY.md): ready-to-host privacy policy
- [STORE_LISTING.md](STORE_LISTING.md): store copy and Play Console declaration notes
- [CHANGELOG.md](CHANGELOG.md)
- [PROJECT_STATUS.md](PROJECT_STATUS.md)

## Licences

Code and the original assets belong to this project. The Baloo 2 font is used under the SIL Open Font License 1.1 (`licenses/Baloo2-OFL.txt`).
