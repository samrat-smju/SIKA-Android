# SIKA Android Privacy

## Local data

This initial build stores notes, note timestamps, conversation text and app preferences in the app's private local storage using Room and DataStore. Data is not synchronized to a SIKA server.

## Microphone and speech recognition

The app requests `RECORD_AUDIO` only after the user chooses voice input. Recognition is delegated to Android's installed speech-recognition service through the system recognition intent. That service may process audio online depending on the device, provider and settings. SIKA does not claim that recognition is offline and does not upload or retain raw audio itself.

## Text-to-speech

Assistant replies can be spoken using Android TextToSpeech and installed voice data. Speech output behavior depends on the device's TTS engine.

## Network and AI

This initial build does not integrate a cloud AI provider or cloud synchronization backend. It must not be represented as having online AI conversation or server-side search. Web search opens an external Android search provider only after user confirmation.

## Permissions

- `RECORD_AUDIO`: requested when the user starts voice input.
- No contacts, call-log, SMS, location, camera or broad-storage permission is requested. Camera and dialer actions are opened through Android intents and do not place calls.

## Deletion

The user can delete individual notes and clear conversation history inside the app. Uninstalling the app removes its private app data unless Android backup or device-level restore is enabled.

## Contact

For a privacy or security report, open a private security advisory in the GitHub repository.
