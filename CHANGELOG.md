# Changelog

All notable changes to this project are documented here.

## [0.1.0] - 2026-12-25

### Added
- Initial native Android app foundation.
- Jetpack Compose interface with Home, Chat, Notes, History and Settings destinations.
- Local Room persistence for notes and conversation messages.
- Android speech-recognition intent with runtime microphone permission.
- Android TextToSpeech output.
- Explicit confirmation before supported device actions.
- Theme, accent and speech-language preferences persisted with DataStore.
- Unit tests, Compose smoke test and Android CI workflow.

### Limitations
- Cloud AI, cloud sync, push reminders and dedicated offline speech are not configured.
- Device-specific speech and TTS support requires physical-device validation.
