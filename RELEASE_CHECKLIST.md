# Release Checklist

Status as of 24 December 2026. ✅ means it was done and verified in this repository. ⬜ means the **developer** must do it. Signing keys and the Play Console upload are intentionally left to the developer. No key or keystore is in the repository.

## Configuration (verified)

- ✅ Application ID `com.fruvi.garden` (debug builds use `.debug`, so they can be installed side by side)
- ✅ versionCode 1, versionName 1.0.0
- ✅ minSdk 26, targetSdk 36, compileSdk 36
- ✅ Release build type: R8 minify and resource shrinking on, `isDebuggable = false`, `proguard-rules.pro` reviewed
- ✅ No debug-only dependencies in release. `ui-tooling` and `ui-test-manifest` are `debugImplementation`, and the Room schemas are debug-only assets.
- ✅ No secrets, API keys or keystores in the repository
- ✅ App label `@string/app_name` ("Fruvi Garden") in both languages
- ✅ Adaptive launcher icon (foreground, background and monochrome vectors) under `mipmap-anydpi-v26`
- ✅ Manifest reviewed:
  - no `<uses-permission>`
  - only the launcher activity is exported
  - `allowBackup=false` plus `dataExtractionRules` (no cloud backup; device-to-device transfer only)
  - `localeConfig` for per-app language
  - portrait orientation
- ✅ Release R8 rules strip `Log.v`, `Log.d` and `Log.i`. The app logs no user data.
- ✅ App Bundle ships both languages (`bundle.language.enableSplit = false`) so the in-app language switch keeps working.
- ✅ Lint: 0 errors, 0 warnings (`./gradlew :app:lintDebug`)

## Build outputs (verified in this environment)

- ✅ `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release-unsigned.apk`
- ✅ `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab` (unsigned)
- ✅ Unit, integration and Robolectric UI tests pass (see TESTING_REPORT.md)
- ✅ Instrumented test APK builds (`assembleDebugAndroidTest`)

## Developer steps before upload

1. ⬜ **Create an upload key**, kept outside the repository, e.g. `keytool -genkeypair -v -keystore ~/keys/fruvi-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000`.
2. ⬜ **Add signing without committing secrets**, e.g. in `~/.gradle/gradle.properties`:
   ```
   FRUVI_STORE_FILE=/home/you/keys/fruvi-upload.jks
   FRUVI_STORE_PASSWORD=...
   FRUVI_KEY_ALIAS=upload
   FRUVI_KEY_PASSWORD=...
   ```
   Then add a `signingConfigs { create("release") { ... } }` block that reads those properties, and set `signingConfig` on the release build type. Alternatively, sign the AAB afterwards with `jarsigner`. Enrol in **Play App Signing**.
3. ⬜ Run the instrumented tests on at least one API 26 emulator and one recent device: `./gradlew :app:connectedDebugAndroidTest`. They have not been run here because no emulator was available.
4. ⬜ Install the signed release on a real phone and play through every mode, Smoothie Lab, Garden (including closing the app while a plant grows), Learning, Two-player, Music, Parent Zone and the language switch, in both light and dark mode. Do this on one small and one large screen.
5. ⬜ Host `PRIVACY_POLICY.md` at a public URL you control. Fill in the developer name and contact email, then enter the URL in Play Console.
6. ⬜ Complete Play Console declarations using STORE_LISTING.md: Data safety ("No data collected"), target audience, content rating questionnaire, ads ("No"), Families policy, and app access (no login).
7. ⬜ Create store graphics: a 512 px icon, a 1024 × 500 feature graphic, and phone screenshots from a real device, following the plan in STORE_LISTING.md.
8. ⬜ Upload the signed AAB to an internal testing track first, review the pre-launch report, then promote.
9. ⬜ For each future release, increase `versionCode`. If the Room schema changes, add a `Migration` and a migration test. Do not use a destructive fallback.

## Known limitations

- Read-aloud in the Fruit Book depends on the device having a text-to-speech engine with English and Vietnamese voices. When none is available, the buttons are disabled and a note is shown.
- The vectors were reviewed in screenshots only, so check the launcher icon's look on a real launcher before release.
