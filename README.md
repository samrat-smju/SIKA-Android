# SIKA Android

Native Android companion to the SIKA Windows voice assistant. This repository is deliberately separate from [the original Python desktop app](https://github.com/samrat-smju/SIKA).

> Development status: bootstrap in progress. The app is being implemented incrementally; do not treat planned features as shipped until they are present and verified.

## Identity

- App: SIKA AI Assistant
- Application ID: `com.samrat.sika`
- Platform: Android 8.0 (API 26)+
- Stack: Kotlin, Jetpack Compose, Material 3, MVVM, Room, DataStore
- Branches: `main` (production), `develop` (integration)

## Principles

- Native Android APIs; no WebView wrapper around the desktop app.
- Local-first notes and conversation history.
- Speech recognition is provided by the device speech-recognition service and may require network access. Offline recognition is shown only when the device service supports it.
- Cloud AI is optional and is not represented as available until a provider is configured.
- Sensitive device actions require explicit user confirmation and use public Android intents.
- No API keys, passwords or signing secrets are committed.

## Build

Open this project in the latest stable Android Studio, install Android SDK Platform 36, and run:

```bash
./gradlew testDebugUnitTest
./gradlew lint
./gradlew assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The Gradle wrapper is checked in so local builds and CI use the same Gradle distribution.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Privacy](PRIVACY.md)
- [Contributing](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

## Release and verification

GitHub Actions runs unit tests, Android lint, and the debug build on pushes and pull requests to `main` and `develop`. A build is considered verified only when the workflow succeeds and the resulting APK is available as an artifact. Physical-device microphone and installation checks must be reported separately from CI.
