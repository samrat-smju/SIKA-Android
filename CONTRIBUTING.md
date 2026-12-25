# Contributing to SIKA Android

## Development setup

1. Install the latest stable Android Studio and JDK 17.
2. Install Android SDK Platform 36 and Build Tools 36.0.0.
3. Clone this repository and open it in Android Studio.
4. Use the checked-in Gradle wrapper.

## Branching

- `main`: production-ready code.
- `develop`: integration branch.
- `feature/<name>`: isolated feature work.
- `fix/<name>`: targeted bug fixes.

Open pull requests into `develop`. Promote reviewed, CI-green changes from `develop` to `main`.

## Checks

Run before opening a pull request:

```bash
./gradlew testDebugUnitTest
./gradlew lint
./gradlew assembleDebug
```

Add or update tests for behavior changes. Do not disable tests, suppress meaningful lint findings, commit generated build folders or commit secrets.

## Android safety

Use public Android APIs and explicit intents. Request permissions only at the feature boundary and explain their purpose. Never implement hidden recording, arbitrary command execution or unauthorized device control.
