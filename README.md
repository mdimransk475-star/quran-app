# NOOR – Quran Audio Experience

A native Android (Kotlin + Jetpack Compose) Quran audio streaming and ambient soundscape application.

## Direct Debug APK Download

Once the **Build & Release Debug APK** GitHub Action completes on `main`, you can download the latest APK directly from GitHub Releases:

- **Direct APK Download:** https://github.com/mdimransk475-star/quran-app/releases/latest/download/Noor-Quran-Audio-debug.apk
- **All Releases:** https://github.com/mdimransk475-star/quran-app/releases
- **GitHub Actions Builds:** https://github.com/mdimransk475-star/quran-app/actions

## Automated Build Workflow

`.github/workflows/android-debug-apk.yml` automatically:
1. Decodes `debug.keystore.base64` into `debug.keystore` for consistent debug signing.
2. Runs unit tests (`./gradlew :app:testDebugUnitTest`).
3. Builds the debug APK (`./gradlew :app:assembleDebug`).
4. Publishes `Noor-Quran-Audio-debug.apk` to GitHub Releases and attaches it as a workflow artifact.
