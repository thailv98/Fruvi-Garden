# Fruvi Garden — Project Status

_Last updated: 2026-12-24_

## Current phase
Phase 2 (game world and progression) is complete. Phase 3 (education and advanced features) is next.

## Phase 1: Foundation and core gameplay (done)
- Gradle Kotlin DSL project (AGP 8.13.2, Kotlin 2.2.21, Compose BOM 2025.12.00, compileSdk/targetSdk 36, minSdk 26)
- Domain catalogs: 30 fruits, 52 smoothie recipes, 37 achievements, 15 mission templates, 20 challenge levels, 10 decorations and 32 quiz questions, with EN and VI strings
- Pure-Kotlin game engine: physics, spawning, slicing, combos, pooled particles
- Room database and DataStore settings
- Procedural original fruit art, design system, original synthesized audio, Baloo 2 font (OFL)
- Screens: Splash, Home, Play menu, Challenge select, Gameplay (all 5 slice modes), Results, Settings

## Phase 2: Game world and progression (done)
- Room schema v2 with an explicit 1→2 migration, covered by a migration test. The new tables hold recipes, daily missions, achievements, garden plots, decorations and learning progress.
- A progress coordinator updates missions, achievements and level unlocks after every reward event. Rewards are kept idempotent by a ledger table.
- Smoothie Lab:
  - Hub, ingredient selection (2–5 fruits), animated blender and result screen.
  - A recipe book of 52 recipes with tier filters and ingredient hints.
- Fruit Garden:
  - 3 to 9 plots, five growth stages, growth while the app is closed, and watering once per stage that can't be chained.
  - Harvest rewards, plot upgrades to level 5, and 10 original decorations that can be placed in the garden.
- Collection: fruits can be unlocked with coins before their unlock level. Summary cards show recipes, achievements, decorations and level.
- Player Profile: nickname, avatar chosen from unlocked fruits, and stats.
- Achievements screen with live progress. A banner and sound play wherever the player is when one unlocks.
- Daily Missions:
  - Three missions per local day, picked deterministically, with distinct types.
  - Each mission can be claimed only once. A countdown shows when they reset, and changing time zone is handled safely.
- The bottom bar has all 6 tabs: Home, Play, Smoothie, Garden, Collection, Settings.
- EN/VI strings for all new screens, with plurals.

## Verification (run in this environment)
- `./gradlew :app:testDebugUnitTest`: 115 tests, 92 executed and passing, 0 failures. The 23 skipped tests are opt-in screenshot renders.
  - Robolectric UI tests cover the Phase 2 flows: tab navigation, smoothie discovery, the garden cycle, the garden shop, fruit unlock, mission claim and profile save.
- `./gradlew :app:assembleDebug`: succeeds.
- No emulator is available here (no KVM). UI tests run under Robolectric instead.

## Next
- Phase 3: encyclopedia, 7 learning games, two-player mode, Fruit Music, Parent Zone, privacy and about screens.
- Phase 4: audit, lint, release build, documentation set.
