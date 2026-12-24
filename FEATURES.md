# Features

Status key: ✅ implemented and covered by an automated test · ☑️ implemented, verified by screenshot or manual review only.

## Required screens (31)

| # | Screen | Where in code | Status |
|---|---|---|---|
| 1 | Splash | `feature/splash/SplashScreen.kt` | ✅ (instrumented smoke test compiles; screenshot) |
| 2 | Home | `feature/home/HomeScreen.kt` | ✅ |
| 3 | Main Play Menu | `feature/gameplay/PlayMenuScreen.kt` | ✅ |
| 4–8 | Classic, Time Attack, Relax, Challenge and Tap gameplay | `feature/gameplay/GameScreen.kt` + `core/gameengine` | ✅ every mode is started from the menu in a UI test; engine rules are unit tested |
| 9 | Game Results | `feature/gameplay/ResultsScreen.kt` | ✅ |
| 10 | Smoothie Lab | `feature/smoothie/SmoothieScreens.kt` | ✅ |
| 11 | Ingredient Selection | same | ✅ |
| 12 | Blender | same | ✅ |
| 13 | Smoothie Results | same | ✅ |
| 14 | Recipe Book | same | ☑️ |
| 15 | Fruit Garden | `feature/garden/GardenScreens.kt` | ✅ |
| 16 | Plant Details (seed picker, growth, water, harvest) | same | ✅ |
| 17 | Garden Upgrade (shop: plots, upgrades, decorations) | same | ✅ |
| 18 | Fruit Encyclopedia (list + detail) | `feature/encyclopedia/EncyclopediaScreens.kt` | ✅ |
| 19 | Learning Menu | `feature/learning/LearningScreens.kt` | ✅ |
| 20 | Learning Gameplay (6 question games + Memory Cards) | same | ✅ |
| 21 | Quiz / Learning Results | same | ✅ |
| 22 | Two-Player Menu | `feature/twoplayer/TwoPlayerScreens.kt` | ✅ |
| 23 | Two-Player Gameplay (P1 → handoff → P2 → winner) | same | ✅ |
| 24 | Player Profile | `feature/collection/CollectionScreens.kt` | ✅ |
| 25 | Achievements | same | ☑️ (unlock logic ✅) |
| 26 | Daily Missions | same | ✅ |
| 27 | Collection | same | ✅ |
| 28 | Settings | `feature/settings/SettingsScreen.kt` | ✅ |
| 29 | About | `feature/about/AboutScreens.kt` | ✅ |
| 30 | Parent Zone | `feature/parent/ParentZoneScreen.kt` | ✅ |
| 31 | Privacy Policy | `feature/about/AboutScreens.kt` | ✅ |

Fruit Music (`feature/music/MusicScreen.kt`) is an additional screen ✅.

## Content counts

| Content | Count | Requirement |
|---|---|---|
| Fruits (EN + VI name, pronunciation, colour, description, fun fact) | 30 | ≥ 30 |
| Smoothie recipes | 52 | ≥ 50 |
| Learning games / tasks | 7 / 200 | 7 / ≥ 100 |
| Achievements | 37 | ≥ 30 |
| Daily mission templates | 15 (3 per day) | — |
| Challenge levels | 20 | — |
| Garden decorations | 10 | — |
| Music tracks / sound effects / xylophone notes | 2 / 13 / 8 | — |

## Systems

- **Progress:** coins, XP, levels (max 50), stats, unlocks and a collection. Rewards are idempotent through a ledger.
- **Missions:** daily missions reset on the local calendar day, are timezone-safe and can be claimed once.
- **Achievements:** 37, evaluated after every progress event.
- **Garden:** offline growth, five stages and anti-chaining watering.
- **Two-player:** local mode on a shared seed.
- **Audio:** music and SFX volumes, mute, track choice. Music pauses when the app is in the background.
- **Settings:** EN/VI language switch, plus reduced motion and system dark mode.
- **Parent Zone:** gate with lockout, toggles, double-confirmed reset, and the external link kept behind the gate.

## Not included, by design

No ads, in-app purchases, accounts, cloud sync, analytics, crash reporting, network access, notifications or permissions.
