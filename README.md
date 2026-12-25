# SIKA Android

Native Android companion to the SIKA Windows voice assistant. This repository is deliberately separate from [the original Python desktop app](https://github.com/samrat-smju/SIKA).

## Project identity

- App: SIKA AI Assistant
- Application ID: `com.samrat.sika`
- Platform: Android 8.0 (API 26)+
- Stack: Kotlin, Jetpack Compose, Material 3, MVVM, Room and DataStore
- Branches: `main` (production), `develop` (integration), `feature/android-foundation` (current feature work)

## Implemented in the current foundation

- Home dashboard with local-mode status and app navigation.
- Chat interface with deterministic local commands, timestamps, copy and saved history.
- Local notes with create, edit, delete and search, backed by Room.
- Push-to-talk entry using the Android speech-recognition activity and runtime microphone permission.
- Text-to-speech replies through Android TextToSpeech.
- English and Bangla recognition language choices (actual availability depends on installed speech services).
- Explicit confirmation before opening supported Android settings, camera, dialer or web search.
- Light, dark and system themes; three accent colors persisted in DataStore.
- Onboarding and privacy/availability explanation.

## Not yet implemented

Cloud AI, backend API integration, cloud synchronization, background reminders, dedicated offline speech engine, secure cloud credential storage, and production signing/release automation are not available in this foundation. Device-specific speech and TTS behavior still needs physical-phone verification. Do not describe the local command engine as a general-purpose cloud AI model.

## Build

Requirements: latest stable Android Studio, JDK 17, Android SDK Platform 37, and Build Tools 36.0.0.

```bash
./gradlew testDebugUnitTest
./gradlew lint
./gradlew assembleDebug
```

Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lint
.\gradlew.bat assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Architecture and privacy

- [Architecture](docs/ARCHITECTURE.md)
- [Privacy](PRIVACY.md)
- [Contributing](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

Notes, chat text and preferences are stored locally. Voice is requested only when the user taps the microphone and delegated to the Android speech service, which may use online recognition. SIKA does not store raw recordings. Web search opens an external search provider after confirmation.

## CI and release

GitHub Actions runs unit tests, Android lint and a debug APK build on pushes and pull requests to `main` and `develop`. A build is verified only after the workflow succeeds and an APK artifact is uploaded. CI evidence does not prove behavior on every physical device.
