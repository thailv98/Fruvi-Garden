# Game Design

**Audience.** Children (roughly 4–10) playing alone or with a parent or sibling.

**Pillars**
- Gentle and readable: bright shapes, large touch targets, short sessions.
- Nothing is lost permanently: plants never wither, and there are no punishing timers outside game rounds.
- Learn while playing: fruit names, colours and counting, in English and Vietnamese.

All numbers below come from the source (`GameRules.kt`, `Garden.kt`, `Models.kt`, the catalogs).

## Fruit slicing modes

| Mode | Length | Fail state | Hazards | Notes |
|---|---|---|---|---|
| Classic | Endless | 3 lives; each missed fruit costs one | Spiky chestnuts (Parent Zone toggle) | Gets harder every 15 s, up to level 10 |
| Time Attack | 60 s | None | No | Streak bonus every 10 slices without a miss |
| Relax | Until **Finish** is tapped | None | Never | Slower, lower gravity, no ramp-up; 0.6× rewards |
| Challenge | Per level (time limit + max mistakes) | Time out or too many mistakes | Some levels | 20 levels. Objectives: slice N fruits, a specific fruit, reach a score, a combo, or N perfect slices |
| Tap | 60 s | None | No | Tap instead of swipe; floaty fruit; 0.9× rewards |
| Two-player | 30 s per player | None | No | Pass-and-play on the same seed, so both players get identical fruit |

**Scoring**
- Each slice scores the fruit's base value × the combo multiplier.
- The multiplier is 1 + 0.25 per extra fruit in the same swipe, capped at ×3.
- A slice through the inner third of a fruit is a **Perfect Slice**: +5.
- A swipe that ends with a combo of 3 or more adds combo × 10.
- Difficulty ramps with play time: shorter spawn intervals, larger bursts, slightly faster launches, and more hazards (capped at 20%).

**Round rewards**
- Coins = score / 25 + perfect slices.
- XP = score / 12 + fruit sliced / 2.
- Both are scaled by the mode factor above.
- Winning a challenge level adds 30 + 10 × level coins and 20 + 8 × level XP.

## Progression

- **Player level:** reaching level *L* takes 40 × (L−1) × L total XP. The maximum level is 50.
- **Fruit unlocks:** each fruit has an unlock level and unlocks automatically on reaching it. It can also be bought earlier with coins, priced by rarity: 80 / 160 / 300 / 500 / 800.
- **Rarity tiers:** Common, Uncommon, Rare, Epic and Legendary. Rarity also sets seed price, growth time and harvest reward.
- **Achievements:** 37, each granting coins and XP once. A banner appears on whatever screen the player is on.
- **Daily missions:** 3 per local day, drawn deterministically from 15 templates, with no two of the same type. Each can be claimed once. They reset at local midnight, and a timezone change can't produce a second set of claims.

## Smoothie Lab

- Pick 2–5 unlocked fruits and blend.
- 52 recipes match on the exact ingredient set, in any order.
- **First discovery:** 30 + 15 × ingredients coins and 20 + 10 × ingredients XP.
- **Repeat recipe:** a small reward.
- **Unknown mix:** 3 coins, so experimenting is never punished.
- Each blend session pays once. The Recipe Book shows discovered recipes and hints for the rest: one ingredient and the number of fruits.

## Fruit Garden

- **Plots:** 3 start free and the garden grows to 9. Plot *i* (i ≥ 3) costs 150 + 120 × (i − 3).
- **Growth:** five stages (Seed, Sprout, Growing, Flowering, Ready to harvest) at 15%, 40%, 75% and 100%.
- **Growth time:** the rarity's minutes (5 / 10 / 20 / 30 / 45). Each plot level above 1 makes growth 10% faster.
- **Offline growth:** growth uses wall-clock time, so plants grow while the app is closed. A clock moved backwards never removes progress.
- **Watering:** skips 20% of total growth time, once per stage, and chained watering can't skip a stage.
- **Upgrades:** plot levels 1–5, each costing 100 × the current level. Each level adds 25% to the harvest reward.
- **Decorations:** 10 original items, bought once each and placed in the garden.

## Learning

**Games**

| Game | What it trains |
|---|---|
| Name the Fruit | Fruit names |
| Colour Match | Colours |
| Fruit Counting | Counting |
| Find the Same | Matching |
| Shadow Guess | Shapes |
| Memory Cards | Memory |
| Fruit Quiz | General fruit facts |

**Content.** A bank of 200 tasks: 30 each for recognition, colours, counting, matching and shadows, 32 quiz questions and 18 memory boards. Every round is a random draw with no repeats.

**Difficulty**

| Level | Options | Questions | Memory pairs | Counting range | Fruit pool |
|---|---|---|---|---|---|
| Easy | 3 | 6 | 3 | 1–5 | The 15 most familiar fruit |
| Medium | 4 | 8 | 6 | 1–10 | The first 24 fruit |
| Hard | 6 | 10 | 8 | 4–15 | All 30; distractors share the answer's colour |

**Rewards and stars**
- Rewards: 2 coins and 3 XP per correct answer, plus 5 coins and 4 XP per star.
- Stars: 3 for 90% or more correct, 2 for 60% or more, 1 otherwise.
- The best stars are kept for each game and level. Each session pays once.

## Fruit Book and Music

- **Fruit Book:** 30 entries with the name in both languages, a pronunciation guide, colour family, rarity, description and fun fact. Read-aloud uses the device's own offline text-to-speech voice.
- **Fruit Music:** 8 xylophone bars (a C-major scale) and 3 original melodies. Notes count toward a stat and its achievements.

## Child safety

- No ads, purchases, accounts, chat, network or tracking.
- **Parent Zone** is behind a multiplication gate, with a 30-second lockout after 3 wrong answers. It holds:
  - the hazards, two-player and reduced-motion toggles
  - a progress reset with two confirmations
  - the only external link (Google Play)
- The privacy policy is shown in the app.
- Nicknames are limited to 16 characters, and the profile tells children to use a nickname, not their real name.
