# WorldPulse

**WorldPulse — Home, Flights, Radar, World Time, Currency & Translator.** An offline-first Android travel cockpit featuring an **Orbit HUD Home dashboard**, **live ADS-B flight radar & Google Flights fare verification**, **auto-detected World Time across 140+ countries**, **real-time multi-currency converter**, **on-device neural translator**, and a **Media3 ExoPlayer progress-synced update/onboarding video stage**.

---

## Project Structure

```text
app/src/main/
├── java/com/example/
│   ├── MainActivity.kt                              # Edge-to-edge host, deep links & adaptive rail/dock
│   ├── data/
│   │   ├── model/
│   │   │   ├── ExpenseModels.kt                     # AppMode (HOME, FLIGHTS, LIVE_MAP, TIME, CONVERT, TRANSLATE, SETTINGS)
│   │   │   ├── LanguageCatalog.kt                   # Curated major international & Indian languages
│   │   │   └── WorldTimeDirectory.kt                # 140+ countries across 37 UTC timezones
│   │   ├── remote/
│   │   │   ├── LiveFlightRadarService.kt            # Open ADS-B live aircraft telemetry & airport directory
│   │   │   ├── LiveGoogleFlightsService.kt          # Live Google Flights SSR HTML parser & corridor sanity filter
│   │   │   └── CurrencyApiClient.kt                 # Keyless live FX API + offline DataStore cache
│   │   └── repository/QuickPocketRepository.kt
│   ├── engine/
│   │   ├── OfflineLanguagePackManager.kt
│   │   ├── OnDeviceTranslatorEngine.kt              # ML Kit Translation + Spoken Phrasebook
│   │   └── VoiceSpeechHelper.kt                     # Android SpeechRecognizer + TextToSpeech
│   ├── ui/
│   │   ├── theme/                                   # Orbit HUD + 20 themes, tabular numerals & bundled fonts
│   │   ├── viewmodel/
│   │   │   ├── QuickPocketViewModel.kt              # Unified workspace & OTA update state
│   │   │   └── DownloadSyncViewModel.kt             # Simulated 0f..100f variable-network StateFlow for Media3 sync
│   │   ├── components/
│   │   │   ├── BrandHeaderBar.kt                    # Top WorldPulse emblem, seasonal ticker & Settings/Widgets shortcuts
│   │   │   ├── ThumbModeSwitcher.kt                 # Floating bottom dock & landscape NavigationRail
│   │   │   ├── DeveloperOptionsDialog.kt            # 3-tap diagnostic tools, font picker & 9:16 Sync preview trigger
│   │   │   ├── UpgradeFlightCinemaStage.kt          # Fullscreen Media3 ExoPlayer + PlayerView stage for AppUpdateScreen
│   │   │   └── WhatsNewUpdatedDialog.kt             # Post-upgrade release notes modal
│   │   └── screens/
│   │       ├── HomeModeScreen.kt                    # Orbit HUD cockpit Home dashboard (Search, Route, Bento Grid)
│   │       ├── FlightModeScreen.kt                  # Live Flight Board, Google Flights Search & In-App Fare Matrix
│   │       ├── LiveMapScreen.kt                     # Keyless OpenMap radar & overhead alerts
│   │       ├── WorldTimeScreen.kt                   # Ticking clocks & timezone search
│   │       ├── ConvertModeScreen.kt                 # Real-time currency & unit calculator
│   │       ├── TranslateModeScreen.kt               # Bilingual text/voice translator
│   │       ├── SyncedLoadingScreen.kt               # Vertical 9:16 Media3 PlayerView + 0%–100% glassmorphism overlay
│   │       ├── AppUpdateScreen.kt                   # In-app GitHub Release OTA downloader & installer
│   │       └── WorldPulseSplashScreen.kt            # 4K opening video splash & Easter Egg replay
│   ├── update/
│   │   ├── ProgressSyncedVideoController.kt         # Media3 ExoPlayer dynamic speed & stall sync controller
│   │   └── AppUpdateNotifier.kt                     # GitHub Releases check, APK downloader & PackageInstaller helper
│   └── widget/                                      # Home-screen Flight, Overhead, Currency & World Time widgets
└── res/raw/
    ├── opening_splash_video.mp4                     # Vertical 9:16 opening animation (used by Splash & SyncedLoadingScreen)
    └── update_cinema_video.mp4                      # Fullscreen update cinema video (used by AppUpdateScreen)
```

---

## Gradle Dependencies (Media3 & Compose)

Declared in `gradle/libs.versions.toml` and enabled in `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.media3.exoplayer) // androidx.media3:media3-exoplayer:1.5.1
    implementation(libs.media3.ui)        // androidx.media3:media3-ui:1.5.1
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.material3)
}
```

---

## Replacing the Bundled Video Asset (`res/raw/`)

1. Replace `/app/src/main/res/raw/opening_splash_video.mp4` (9:16 vertical promotional video for launch & `SyncedLoadingScreen`) or `/app/src/main/res/raw/update_cinema_video.mp4` (OTA update background video for `AppUpdateScreen`).
2. Keep filenames strictly lowercase alphanumeric with underscores (`[a-z0-9_]+.mp4`) and encode as **H.264/AVC (Baseline/High)** + **AAC** so hardware decoders on all Android devices seek frame-accurately.
3. No code changes are required—`SyncedLoadingScreen` and `UpgradeFlightCinemaStage` resolve `R.raw.opening_splash_video` and `R.raw.update_cinema_video` automatically.

---

## How `ProgressSyncedVideoController` Works

1. Every **100 ms**, `ProgressSyncedVideoController` reads `progress = getDownloadProgress().coerceIn(0f, 100f)` and computes the target media timestamp:
   `targetPosMs = (progress / 100f) * player.duration`.
2. **Drift Evaluation (`diffMs = targetPosMs - player.currentPosition`):**
   - `diffMs < -600L`: Download stalled—pauses ExoPlayer cleanly until network throughput resumes.
   - `diffMs < -100L`: Video is ahead—smoothly decelerates via `PlaybackParameters(0.2f..0.9f, pitch = 1.0f)` and mutes audio to avoid pitch distortion.
   - `diffMs > 200L`: Download jumped ahead—smoothly accelerates via `PlaybackParameters(1.05f..2.5f, pitch = 1.0f)` with audio muted until caught up.
   - `-100L <= diffMs <= 200L`: Plays at native `1.0x` with user mute preference respected.
3. When `progress >= 100f` and `player.currentPosition` reaches the end of the timeline, `onSyncComplete()` fires once, and `DisposableEffect` releases `ExoPlayer` cleanly on lifecycle pause/dispose.

---

## Verification & Release Build

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```
