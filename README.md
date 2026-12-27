# My Smart School (Smart Kids Play Zone)

**नेपालको रमाइलो शैक्षिक गेम 🇳🇵** — Built with Kotlin, Jetpack Compose, Material Design 3, and offline-first Room persistence for Android **Phones, Tablets, and Chromebooks**.

- **Creator:** JAHAGIR (क्रिएटेड बाइ जहागिर)
- **Contact / WhatsApp:** +9779800961009
- **Current Version:** `2.2.0` (`versionCode = 4`)
- **Package / Application ID:** `com.aistudio.mysmartschool.kqzvnx`

## Key Features
- **33+ Educational & Arcade Games:** Nepali, English, Math, Fun Learning, 1–4 Player Snake, and 2–4 Player Classic Nepal Ludo (with player name setup, yard badges, and animated winner celebration).
- **Bilingual UI (`ने | EN`):** Instant Nepali and English switching across all screens.
- **Adaptive Responsive Layout:** Flush Liquid Glass bottom navigation bar on phones and side navigation rail on tablets and Chromebooks.
- **Offline-First Storage:** Local Room database for student profile, stars, badges, and progress history.
- **Voice & Sound Effects:** Multi-language Android TTS with automatic fallback plus loud synthesized game audio.
- **GitHub Auto-Update & Universal APK CI:** Built-in GitHub Releases checker (`AppUpdateManager`) and GitHub Actions workflow (`.github/workflows/android-release.yml`).

## Project Requirements (For Importing into Android Studio / AI Studio / GitHub)
- **JDK:** 21
- **Gradle:** 9.3.1 (via Gradle Wrapper)
- **Android SDK:** `compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`
- **APK Architecture:** Universal APK (no ABI splits — works on `arm64-v8a`, `armeabi-v7a`, `x86_64`, and `x86`, including Chromebooks)

## Build & Test Commands
```bash
# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build Universal Debug APK
./gradlew :app:assembleDebug

# Build Universal Release APK (requires KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD env vars)
./gradlew :app:assembleRelease
```

## Public GitHub Release Workflow
Push a semantic version tag (for example `v2.2.0`) or trigger **Build & Publish Public Release APK** from the GitHub Actions tab to automatically test, build the Universal APK, and publish a public GitHub Release.
