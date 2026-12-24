# Changelog

## 1.0.0 (versionCode 1), unreleased

First complete build, prepared for Google Play review.

### Phase 1: Foundation and core gameplay
- Kotlin, Jetpack Compose and Clean Architecture/MVVM project with Gradle Kotlin DSL and a version catalog.
- Deterministic game engine with five modes: Classic, Time Attack, Relax, Challenge (20 levels) and Tap. It supports combos, perfect slices and hazards, and uses object pooling.
- 30 fruits drawn in code, a design system, original synthesized audio, and the Baloo 2 font (OFL).
- Room and DataStore persistence. Splash, Home, Play menu, Challenges, Gameplay, Results and Settings screens.

### Phase 2: Game world and progression
- Smoothie Lab with 52 recipes, an animated blender and the Recipe Book.
- Fruit Garden: 3–9 plots, five growth stages, offline growth, watering, upgrades and 10 decorations.
- Coins, XP, 50 levels, a collection, the player profile, 37 achievements and timezone-safe daily missions.
- Room schema v2 with a tested migration. Every reward is recorded in a ledger so it pays only once.

### Phase 3: Education and advanced features
- Seven learning games on a bank of 200 tasks, at three difficulty levels.
- Fruit Book with bilingual names, pronunciation and offline read-aloud.
- Two-player pass-and-play match on a shared seed.
- Fruit Music xylophone with three original melodies.
- Parent Zone (gate with lockout, toggles, double-confirmed reset), the in-app privacy policy and the About screen.

### Phase 4: Audit and release preparation
- Fixed a crash on Android 8–13: daily mission dates used an API 34 method.
- Back and quit taps during a screen transition can no longer pop two screens.
- Both languages now ship in every App Bundle install.
- Plural strings added for counts that can be 1. Compose string reads moved to `LocalResources`. Lint is clean.
- New UI tests:
  - every game mode, round results, and system Back during gameplay
  - settings persistence, nested back navigation and state restoration
- Instrumented smoke tests.
- Documentation set: README, ARCHITECTURE, GAME_DESIGN, FEATURES, TESTING_REPORT, RELEASE_CHECKLIST, PRIVACY_POLICY, STORE_LISTING.
