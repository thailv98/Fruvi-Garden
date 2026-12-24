# Testing Report

**Date:** 24 December 2026.
**Environment:** Linux container, JDK 21 (bytecode target 17), Android SDK 36, Gradle 8.14.3. No KVM, so **no emulator or physical device was available**.

## What was run

| Command | Result |
|---|---|
| `./gradlew clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleRelease :app:bundleRelease :app:assembleDebugAndroidTest` | BUILD SUCCESSFUL (clean build) |
| `./gradlew --no-build-cache :app:testDebugUnitTest --rerun-tasks` | **156 tests: 118 executed and passed, 0 failures, 0 errors, 38 skipped** |
| `./gradlew :app:lintDebug` | **0 errors, 0 warnings** |
| `./gradlew :app:assembleRelease` | Unsigned, R8-minified APK (about 2.5 MB) |
| `./gradlew :app:bundleRelease` | Unsigned AAB (about 5.1 MB) |
| `./gradlew :app:assembleDebugAndroidTest` | Instrumented test APK compiles and builds |
| Screenshot tour (`-Dfruvi.screenshots=true`) | 38 screens rendered (EN/VI, light/dark) and reviewed by eye |

The clean build in the first row restored its test task from the Gradle build cache. The tests were therefore run again in the second row with the cache bypassed, and that fresh run is the result reported here.

The 38 skipped tests are the opt-in screenshot tour. It is skipped by default because it writes PNG files, and it was run separately (last row).

## Not run

- **Instrumented tests on a device or emulator** (`connectedDebugAndroidTest`, 2 tests in `app/src/androidTest`). They compile, but nothing here could run them. Run them before release (RELEASE_CHECKLIST.md step 3).
- **Manual play on real hardware.** Touch feel, audio output, real text-to-speech voices, launcher icon rendering, performance on low-end devices and actual low-memory kills have not been checked on a device.

## Test suites

| Suite | Type | Tests | Covers |
|---|---|---|---|
| `engine.GameRulesTest` | Unit | 12 | Geometry, combo multiplier and cap, perfect bonus, streaks, difficulty bounds, deterministic and mode-weighted rewards |
| `engine.GameEngineTest` | Unit | 21 | Each mode's rules and end conditions, lives, hazards, Relax never failing, challenge win/fail/timeout, double slicing, multi-slice combos, pause freezing input, rapid repeated touches, large frame gaps after resume (no tunnelling), object pool caps, same seed giving the same spawns |
| `domain.CatalogTest` | Unit | 8 | 30 fruits, ≥ 50 valid recipes, ≥ 30 achievements, challenge levels, deterministic daily missions, quiz and decorations, plural-safe counts |
| `domain.GardenRulesTest` | Unit | 8 | Five stages, offline growth, clock moved backwards, watering that can't be chained, prices |
| `domain.SmoothieRulesTest` | Unit | 5 | Selection limits, invalid input, order-independent matching |
| `domain.LevelCurveTest`, `domain.GameSummaryTest` | Unit | 4 | XP curve, route encoding and malformed input |
| `learning.LearningTest` | Unit | 8 | ≥ 100 tasks across 7 games; every question has unique options and contains the answer; randomization; difficulty rules; Memory game logic; parent gate (correct, wrong, lockout, unlock after cooldown); two-player winner |
| `data.ProgressRepositoryTest` | Integration (Room) | 10 | Empty database defaults, rewards granted once, concurrent duplicate claims, insufficient coins, best score, levelling, reset |
| `world.WorldProgressTest` | Integration (Room) | 19 | Smoothie rewards once per session, garden full cycle paid once, plots and upgrades, decorations, missions (cap, claim once, new day, timezone), achievements once, learning stars and rewards once, encyclopedia unique views, reset of all world tables |
| `world.MigrationTest` | Integration | 1 | Room schema 1 → 2 keeps player data |
| `ui.WorldFlowsUiTest` | Robolectric Compose UI | 7 | Bottom bar reaches every tab, smoothie discovery, garden plant/water/harvest, shop, fruit unlock, mission claim, profile save |
| `ui.EducationFlowsUiTest` | Robolectric Compose UI | 9 | Full learning round saved, memory flip, encyclopedia EN/VI and view count, parent gate, two-step reset, two-player match and its setting, music stats, Settings → Privacy/About |
| `ui.GameplayFlowsUiTest` | Robolectric Compose UI | 6 | Every game mode started from the Play menu, round → results → stats saved → Home, system Back pausing and resuming gameplay, nested back navigation, settings persisted to DataStore, Parent Zone unlock surviving state restoration |
| `AppSmokeTest` (androidTest) | Instrumented | 2 | Real activity launch, every tab, Parent Zone stays locked. **Compiled only, not executed** |

## Bugs found and fixed by tests and the audit

- **Daily mission date crashed on Android 8–13.** `LocalDate.ofInstant` needs API 34. Lint flagged it, and it was replaced with an API 26-safe call.
- **Double back or quit popped two screens.** It was found by the every-mode UI test, which ended up on a blank screen. Back pops now go through `popIfResumed()`.
- **Chained watering skipped growth stages.** Fixed in Phase 2, with a regression test.
- **Language split in the App Bundle** would have dropped Vietnamese for players who switch language in-app. Splits are now turned off.
- **Unsafe plurals** such as "1 lives left" are now proper plurals.

## Edge cases from the brief

| Case | Covered by |
|---|---|
| Rapid repeated touches / multiple touches | `GameEngineTest` (rapid touches, multi-slice), `popIfResumed` UI test |
| Background and foreground | Engine frame-gap clamp test. Music pauses through the process lifecycle (reviewed in code, not device-tested) |
| Audio interruption | `SoundManager` pauses in the background (code review only) |
| No available fruits / empty database | `ProgressRepositoryTest` (an empty database initialises with starter fruits and safe defaults) |
| Insufficient coins | Repository and UI shop tests |
| Invalid smoothie ingredients | `SmoothieRulesTest`, `WorldProgressTest` (invalid blends give nothing) |
| Repeated reward claims | Ledger tests, concurrent claim test, UI mission claim |
| Interrupted garden actions | Ledger keys make harvests idempotent (test); growth is computed from timestamps |
| Database migration | `MigrationTest` |
| Low-memory conditions | Pooled engine allocations (test). Process death is covered by persisted state and `rememberSaveable` (restoration test). Not device-tested |
| Dark mode / densities / screen sizes | Screenshot tour in light and dark and in two locales at one size. Other sizes **not** verified on devices |
