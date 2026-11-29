# JARVIS Mobile Agent (prototype source)

Android-native starter for a Persian voice assistant using GapGPT's OpenAI-compatible API and Android Accessibility.

## What is included
- API base URL + API key fields (stored locally in SharedPreferences; not encrypted in this prototype)
- Fetch `/models` and choose model
- Speech-to-text using Android system speech recognizer (`fa-IR`)
- Persian TTS via system TTS
- Chat Completions tool calling loop
- Accessibility service: read UI text, launch installed apps, tap coordinates, type into focused fields, swipe, back, home

## Limitations / safety
- This is a prototype source, not a finished APK. It has not been built or tested on a device in this environment.
- Speech recognition relies on an installed system recognition provider and may use network services.
- Accessibility must be manually enabled in Android settings.
- UI agent may misread screens; do not use it for financial, destructive, or sensitive actions. It asks for confirmation by assistant prompt but confirmation enforcement for send/delete/payment is not yet a hardcoded guard.
- Floating overlay, continuous wake-word listening, screenshots/vision fallback, chat persistence, secure API-key storage, and hard safety confirmation flow are not yet implemented.
- Some Android APIs/settings may require specific permissions or manufacturer-specific behavior.

## Build
Open this project in Android Studio and build an APK, or use Gradle after installing Android SDK and Gradle. Requires Android SDK 35 and Android Gradle Plugin 8.7.3.

## Setup
1. Install APK and open JARVIS.
2. Enter API Base URL: `https://api.gapgpt.ir/v1`
3. Enter your API key. Never share keys in chat or screenshots.
4. Tap `LOAD MODELS`, then choose a model.
5. Tap `ACCESSIBILITY` and enable JARVIS service.
6. Return, tap `START LISTENING`, and test simple requests.
