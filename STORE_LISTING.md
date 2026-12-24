# Store Listing and Play Console Preparation

All copy below is original and written for Fruvi Garden. Check every declaration against the build you upload. Google's policies change, so re-read the current requirements:

- Families policy: https://support.google.com/googleplay/android-developer/answer/9893335
- Target audience and content: https://support.google.com/googleplay/android-developer/answer/9859455
- Data safety: https://support.google.com/googleplay/android-developer/answer/10787469
- Target API level: https://support.google.com/googleplay/android-developer/answer/11043825

Following these steps does not guarantee approval.

## Store copy (English)

**App name** (30 characters max): `Fruvi Garden: Fruit Fun` (23)

**Short description** (80 characters max):
`Slice fruit, blend smoothies, grow a garden and learn fruit names. No ads.` (74)

**Full description:**

```
Welcome to Fruvi Garden, a bright and friendly fruit world for kids and families!

SLICE FRUIT IN FIVE WAYS
• Classic – slice everything, but don't let fruit fall!
• Time Attack – how many can you slice in 60 seconds?
• Relax – no timer, no pressure, just juicy slicing.
• Challenge – 20 levels with fun goals to clear.
• Tap – tap the floating fruit, perfect for little fingers.

BLEND SMOOTHIES
Choose 2 to 5 fruits, press blend and discover more than 50 recipes. Your Recipe Book keeps every smoothie you find.

GROW A FRUIT GARDEN
Plant seeds, water them and watch them grow through five stages, even while the app is closed. Harvest fruit, upgrade plots and decorate your garden.

LEARN WHILE YOU PLAY
Seven learning games: Name the Fruit, Colour Match, Fruit Counting, Find the Same, Shadow Guess, Memory Cards and a Fruit Quiz, with 200 activities on Easy, Medium and Hard levels.

FRUIT BOOK
30 fruits with names in English and Vietnamese, how to say them, colours, descriptions and fun facts.

MORE TO ENJOY
• Fruit Music: play xylophone fruit bars and original melodies
• Two-player mode: take turns on one device with the very same fruits
• Daily missions, 37 achievements, levels, coins and a fruit collection
• English and Vietnamese
• Original music and sound effects, with volume controls

MADE FOR FAMILIES
• No ads and no in-app purchases
• No accounts and no internet needed
• No data collection
• A Parent Zone with a grown-up question for settings and links
```

**Suggested keywords (for your own ASO notes; Play has no keyword field):** fruit game for kids, fruit slice, smoothie maker, garden game, learn fruits, English Vietnamese kids, counting game, memory game, offline kids game, no ads kids game.

**Category:** Game → Casual (or Educational). **Tags:** Casual, Kids, Offline.

## Graphics plan

- **App icon:** 512 × 512 PNG, 32-bit, no transparency. Export from the adaptive icon in `app/src/main/res/drawable/ic_launcher_foreground.xml` + `ic_launcher_background.xml`, keeping the subject inside the centre 66% safe zone.
- **Feature graphic:** 1024 × 500 PNG or JPG.
  - Concept: the sunny sky gradient from the app.
  - The "Fruvi Garden" wordmark on the left.
  - A strawberry, an orange and a watermelon in mid-slice with juice splashes on the right.
  - A small garden bed along the bottom.
  - No text other than the title, and no claims or badges.
- **Phone screenshots:** 6–8, portrait, 1080 × 1920 or larger, captured from a release build on a device or emulator:
  1. Home screen, with the coins, level and quick access visible.
  2. Classic mode mid-swipe with a combo popup.
  3. Smoothie Lab: blender and the result cup.
  4. Fruit Garden with plants at several growth stages.
  5. Learning menu (and one question).
  6. Fruit Book detail page (e.g. Dragon Fruit).
  7. Two-player winner screen.
  8. Optional: Fruit Music.

  Use real gameplay only. Captions, if added, must describe what's on screen. The Robolectric screenshot tour (see README) is useful for layout review, but capture store images from a real device.

## Data safety form (matches the current code)

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | Not applicable (nothing is collected or transmitted) |
| Do you provide a way for users to request that their data is deleted? | Data stays on the device. Users can delete it with Parent Zone → Reset, Android's Clear storage, or by uninstalling. |

The reason for "No": game progress and the nickname are stored only on the device and are never sent anywhere. Google's definition of "collection" covers data transmitted off the device. Text-to-speech receives only a fruit name, through the on-device engine.

## Inventories

**SDKs and libraries in the release build:** AndroidX only (Activity, Core, Core SplashScreen, Compose UI, Foundation, Material 3, Lifecycle, Navigation, Room, DataStore), plus Kotlin stdlib and kotlinx-coroutines. There are no ad, analytics, attribution, crash-reporting, social or payment SDKs. Check with `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`.

**Permissions:** none declared by the app.
- The merged manifest has `com.fruvi.garden.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. AndroidX Core adds this signature-level permission, private to the app, to protect its internal receivers. Users never see or grant it.
- There is no INTERNET permission.

**Exported components:**
- `MainActivity` is exported because it is the launcher.
- AndroidX ProfileInstaller's receiver is exported but protected by the `android.permission.DUMP` permission. It is used only by developer tools to install baseline profiles.

**External links:** one link, `market://details?id=com.fruvi.garden`, which falls back to `https://play.google.com/store/apps/details?id=com.fruvi.garden`. It sits in the Parent Zone, behind the gate. There are no other links, web views or browsers.

**Package visibility (`<queries>`):** the market VIEW intent (for the rating link) and the TTS service (for read-aloud).

## Target audience and content

- **Target age groups:** suggested *5 and under* and *6–8*, optionally *9–12*. Choosing any under-13 group puts the app under the Families policy.
- **Appeals to children:** yes.
- **Ads:** none. Answer "No, my app does not contain ads".
- **Content rating (IARC questionnaire guidance):**
  - Violence: cartoon fruit being sliced with juice splashes. There are no characters, people, animals, blood or weapons.
  - No fear, sexuality, language, drugs, gambling or simulated gambling, and no loot boxes or purchases.
  - No user interaction or sharing, no location, and no digital purchases.
  - The expected result is an all-ages rating, but the questionnaire decides.

## Families policy checklist

- [x] No ads and no ad SDKs
- [x] No collection or transmission of personal information, and no device identifiers
- [x] No location, camera, microphone or contacts access, and no permissions
- [x] No account or login
- [x] External link is behind a parental gate
- [x] No in-app purchases
- [x] Content appropriate for children, with original art and audio
- [x] Privacy policy document prepared (PRIVACY_POLICY.md). **The developer must host it and add the URL.**
- [x] Targets the API level Play requires (targetSdk 36)
- [ ] Developer contact email and privacy policy URL entered in Play Console (developer)
- [ ] Teacher Approved: optional, and only by application (developer decision)
