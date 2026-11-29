# JARVIS Mobile Agent

Native Android personal AI assistant, developed incrementally.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current app experience
- Dark graphite command-center home screen with restrained cyan/silver accents and vector launcher icon.
- Onboarding and preferences for Persian/English voice, response detail, API configuration, microphone, and optional Accessibility.
- OpenAI-compatible API client with encrypted API-key storage, model discovery/manual ID, generation settings, SSE streaming, cancellation, safe errors, and bounded model-list retry.
- Activity-scoped voice controller with partial recognition feedback, foreground lifecycle guards, TTS, and capped recoverable retries.
- Accessibility service for visible text, app launch, gestures, text entry, Back, and Home.
- Live task lifecycle integration and progress strip in the chat request flow, backed by the pure Kotlin state machine.
- CI-verified Phase 5 debug APK; see [Development Status](DEVELOPMENT_STATUS.md) and [Changelog](CHANGELOG.md).

## Current limitations
- MainActivity remains monolithic; complete MVVM/repository migration is pending.
- Provider/API and voice behavior have not been tested on a physical device.
- Task-state `VERIFYING` is currently a model review of tool results, not fresh screen observation or independent postcondition proof.
- Tool orchestration is not yet a bounded multi-round agent loop.
- Central sensitive-action confirmation enforcement is not implemented.
- Voice is foreground-only: no wake-word or always-on/background microphone service.
- Conversation history is in memory only; persistent memory and history are pending.
- Floating overlay, Compose UI, UI localization, and architecture migration remain future phases.

## Build and verification
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, Gradle 8.9 in CI, compile SDK 35, min SDK 26.
- CI workflow runs unit tests, builds the debug APK, verifies archive/package/components/DEX/signature, and uploads artifact.
- Phase 5 verification: [CI run #66](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46239636912), source commit `ada94c076c6446f92aa8be5b611e98a90e96ddc0`.

## Setup
1. Install the CI debug APK.
2. Configure an HTTPS OpenAI-compatible API endpoint/key; select or enter a model.
3. Enable Accessibility manually only if phone interaction is desired.
4. Grant microphone permission for voice.
5. Begin with read-only, low-risk requests.

Never commit API keys, passwords, signing keys, or personal data.
