# JARVIS Mobile Agent

Native Android personal AI assistant, developed incrementally.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current app experience
- Graphite command-center interface and onboarding.
- Persian/English voice input and Android Text-to-Speech (foreground voice session).
- OpenAI-compatible client with encrypted API-key storage, model discovery/manual ID, generation settings, streaming, cancellation, and safe errors.
- Accessibility screen inspection with bounded node traversal and unique-label semantic click; coordinate gestures remain fallback.
- Task-state progress strip and agent lifecycle model.
- Phase 6 accessibility work is in progress; Phase 7 bounded multi-round agent-loop engine is being implemented (CI pending). See [Development Status](DEVELOPMENT_STATUS.md) and [Changelog](CHANGELOG.md).

## Current limitations
- MainActivity remains monolithic; complete MVVM/repository separation is pending.
- Provider/API and voice behavior have not been tested on a physical device.
- Semantic label click dispatch is not equivalent to verified UI outcome; the app must re-inspect.
- Text input currently requires an already-focused editable field.
- Bounded multi-round agent orchestration and central sensitive-action confirmation are not implemented.
- Voice is foreground-only: no wake-word or always-on/background microphone service.
- Conversation history is in memory only; persistent memory and history are pending.
- Floating overlay, Compose UI, UI localization, and architecture migration remain future phases.

## Build and verification
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, Gradle 8.9 in CI, compile SDK 35, min SDK 26.
- CI workflow runs unit tests, builds the debug APK, verifies archive/package/components/DEX/signature, and uploads artifact.
- Phase 5 CI: [run #66](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46239636912), successful.
- Phase 6 CI #78 failed a matcher test expectation, corrected in #79 (queued): [view #79](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46242147306). Phase 7 bounded agent budget foundation is underway.

## Setup
1. Install the CI debug APK.
2. Configure an HTTPS OpenAI-compatible API endpoint/key; select or enter a model.
3. Enable Accessibility manually only if phone interaction is desired.
4. Grant microphone permission for voice.
5. Begin with read-only, low-risk requests.

Never commit API keys, passwords, signing keys, or personal data.
