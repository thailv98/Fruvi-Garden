# Architecture

Fruvi Garden is a single-module Android app (`:app`). It is written in Kotlin with Jetpack Compose and follows a Clean Architecture split with MVVM in the UI. It is local-first: everything is stored on the device, and nothing uses the network.

## Layers

```
feature/*  (Compose screens + ViewModels)
    │  observe StateFlow / Flow, send intents
    ▼
domain/    (pure Kotlin: models, catalogs, rules, learning generator, ProgressCoordinator)
    ▲  interfaces / plain classes
    │
data/      (repositories over Room + DataStore)
core/      (database, datastore, audio, design system, navigation, game engine, DI, time, locale)
```

- **domain** holds no Android UI code.
  - `GameRules`, `GardenRules`, `SmoothieRules`, `AchievementRules`, `LevelCurve`, `LearningGenerator`, `MemoryGame` and `ParentGateLogic` are pure functions or classes.
  - All of them are covered by JVM unit tests.
- **Catalogs** (`domain/catalog`) are data-driven definitions:
  - 30 fruits, 52 recipes, 37 achievements, 15 mission templates, 20 challenge levels, 10 decorations and 32 quiz questions.
  - The learning task bank in `domain/learning` holds 200 tasks.
  - Display text is referenced by string resource IDs, so all user-facing text is localized.
- **data** repositories:
  - `ProgressRepository` (player, coins and XP, stats, unlocked fruits, reward ledger)
  - `SmoothieRepository`, `GardenRepository`, `MissionRepository`, `AchievementRepository` and `LearningRepository`.
- **ProgressCoordinator** (`domain/usecase`) is the single entry point for every progress event: game finished, blend, plant, water, harvest, purchases, mission claim, learning result, unique views and music notes. After each event, `afterChange()` updates mission progress, evaluates achievements and applies level-up fruit unlocks. Newly unlocked achievements are emitted on a `SharedFlow`, and the navigation host shows a banner for them on any screen.

## Rewards are idempotent

Every reward is written through a reward ledger table with a unique key, using `grantOnce` and `spendOnce`. Examples:

- `smoothie:<session>`
- `harvest:<plot>:<plantedAt>`
- `mission:<date>:<id>`
- `ach:<id>`
- `learn:<session>`

The ledger write and the balance change happen in one Room transaction. Repeated taps, re-shown result screens, process death or concurrent claims therefore cannot pay twice. Tests cover these cases, including concurrent duplicate claims.

## Persistence

- **Room** (`FruviDatabase`, schema v2): tables `player`, `stats`, `unlocked_fruits`, `reward_ledger`, `challenge_progress`, `recipes`, `missions`, `achievements`, `garden_plots`, `decorations` and `learning_progress`.
  - Schemas are exported to `app/schemas/`.
  - The 1→2 step is an explicit `Migration`, tested with `MigrationTestHelper`. There is no destructive fallback.
- **DataStore Preferences** (`SettingsStore`) holds volumes, mute, music track, reduced motion, hazards, two-player mode and onboarding.
- The language choice lives in a small SharedPreferences file read by `LocaleHelper.wrap()` in `attachBaseContext`, so the right resources load before the first frame.

## Time

All time-based logic goes through `TimeProvider`, which tests replace with `FakeTimeProvider`.

- The garden stores absolute timestamps. Growth is computed on read, so plants grow while the app is closed.
- A clock set backwards is clamped to zero progress.
- Daily missions are keyed by the local calendar date in the device zone (`yyyy-MM-dd`), and a date-keyed `flatMapLatest` reloads them when the day or time zone changes. A mission from an earlier day can't be claimed.

## Game engine

`core/gameengine/GameEngine` is a deterministic, seedable simulation with no Android dependencies.

- **Physics:** fruit are launched upward against gravity.
- **Slicing:** the swipe segment is tested against each fruit's circle. Tap mode tests a point instead.
- **Scoring:** combos with a 0.45 s window, perfect slices, and per-mode config (`ModeConfig`).
- **Memory:** particles, splats, trails and floating text come from fixed-size object pools, so a round allocates almost nothing.
- **Frame steps** are clamped to 1/20 s, so a long pause cannot make fruit tunnel past a swipe.
- **Rendering:** `GameScreen` runs the loop with `withFrameNanos` and draws on one Compose `Canvas`.
- **Determinism:** the same seed produces the same spawn sequence. Two-player mode uses this so both players get identical fruit.

## UI

- Compose only, single activity (`MainActivity`) and Navigation Compose (`FruviNavHost`).
- Six bottom tabs keep their state (`saveState` / `restoreState`).
- Back pops go through `popIfResumed()`, so a double tap during a transition cannot pop two screens.
- Gameplay intercepts system Back to pause and resume instead of leaving.
- **Design system** (`core/designsystem`): theme (light and dark palettes, Baloo 2), `GameButton`, `GameCard`, `Pill`, `FruviScaffold`, a procedural `FruitImage` that draws all 30 fruits in code, the icon set, and the toast host.
- **Dependency injection** is manual: `AppContainer` is provided through `LocalAppContainer`, and ViewModels are created with `viewModel { ... }` factories. Tests build a container with an in-memory database, a fake clock and silent audio.
- **Accessibility:** content descriptions and state descriptions on game elements, `Role`s on custom controls, live regions for feedback, touch targets of at least 48 dp, and a reduced-motion setting.

## Audio

- `SoundManager` plays effects with `SoundPool` and music with `MediaPlayer`.
- Music pauses when the app goes to the background, using the process lifecycle.
- Settings provide separate music and sound-effect volumes, a mute switch and track selection.
- All audio was generated by `tools/generate_audio.py`.
- The Fruit Book's read-aloud uses the device's own `TextToSpeech` engine. If no engine or voice is present, the buttons are disabled.

## Localization

- English (`values/`) and Vietnamese (`values-vi/`) cover every string.
- Counts that can be 1 use `<plurals>`. Lint `PluralsCandidate` is suppressed only for counts that are always above 1, and a catalog test checks that.
- Bundle language splits are turned off, so both languages ship in every install. This keeps the in-app language switch working.

## Testing seams

- Every repository takes a `FruviDatabase` and a `TimeProvider`.
- The game engine takes a seed and a config.
- Learning generation takes a `Random`.
- The parent gate takes a `TimeProvider` and a `Random`.
- UI tests drive the real `FruviNavHost` with a test `AppContainer` (see TESTING_REPORT.md).
