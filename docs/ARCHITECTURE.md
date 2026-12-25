# SIKA Android Architecture

## Overview

The Android application is a native Kotlin app using Jetpack Compose and Material 3. It is separate from the Python/PySide6 desktop repository.

## Layers

- **Presentation**: Compose screens and navigation state in `ui/SikaApp.kt`.
- **ViewModel**: `SikaViewModel` exposes lifecycle-aware state and orchestrates user operations.
- **Domain**: `LocalAssistant` implements deterministic local command interpretation and produces explicit action requests.
- **Data**: `SikaRepository` mediates Room persistence for notes and conversation history; DataStore persists app preferences.
- **Platform**: Android speech recognition, TextToSpeech and safe intents are invoked through public Android APIs.

## Data flow

1. UI input is validated and sent to the ViewModel.
2. The ViewModel asks the local assistant for a deterministic response.
3. User and assistant text are persisted in Room.
4. Any device action is represented as a typed action and requires explicit confirmation in the UI.
5. The launcher checks that an appropriate Android activity exists before opening it.

## Persistence

Room database `sika-local.db` stores notes and messages. Preferences DataStore stores theme, accent, recognition language and onboarding state. This initial version uses schema version 1; future schema changes must add and test migrations.

## Voice and privacy

Voice input is user-initiated. The app requests microphone permission at the point of use and delegates recognition to Android's speech service. No raw audio recording is uploaded by SIKA. The app does not claim offline recognition without a separately installed offline engine.

## Extension points

Cloud AI should be implemented behind a provider interface and a secure backend boundary. Do not embed private API keys in the APK. Cloud sync and reminders need explicit product, privacy and lifecycle design before implementation.
