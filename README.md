# JARVIS Mobile Agent

Native Android personal AI assistant, developed incrementally.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current app experience

- Dark graphite JARVIS command-center home screen with restrained cyan/silver accents.
- Custom vector JARVIS launcher icon.
- First-launch onboarding for introduction, Persian/English voice language, response detail, API setup, microphone, and optional Accessibility.
- Dedicated API setup dialog for endpoint, encrypted API credential, manual model ID, generation parameters, timeouts, and streaming preference.
- API key stored with AndroidX encrypted preferences backed by Android Keystore; legacy plaintext key migration runs at first launch.
- OpenAI-compatible transport separated into `OpenAiCompatibleClient`, with model retrieval, chat completion, SSE streaming (including streamed tool-call deltas), request cancellation, safe error messages, and one bounded retry for transient model-list retrieval errors.
- Model discovery and optional manual model ID.
- Adjustable temperature, maximum response tokens, connect timeout, response timeout, and streaming toggle.
- Persian/English voice preference used by a dedicated voice controller for Android speech recognition and Text-to-Speech.
- Recognition callback loop with partial-result feedback, foreground/lifecycle guards, and retry capped at five recoverable attempts.
- Recognition pauses during AI processing and resumes after TTS finishes; Activity lifecycle pause/resume and resource cleanup are handled. CI-verified APK was built for this Phase 4 checkpoint.
- Persistent Concise/Balanced/Detailed response preference applied to the AI system instruction.
- Accessibility service for visible text, app launch, coordinate gestures, text entry, Back, and Home.
- Pure Kotlin agent task lifecycle foundation and unit tests.

See [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) for phase tracking and verified limitations.

## Current limitations

- API integration is still initiated from a monolithic `MainActivity`; the full MVVM/repository migration is not complete.
- Streaming transport is implemented but has not been tested against a live provider/API account on a physical device.
- Retry is deliberately limited to model-list retrieval; chat POST requests are not automatically replayed to avoid duplicate provider processing.
- Conversation history is currently in memory only.
- The Activity does not yet use the Agent state machine; multi-round observe/act/verify is not complete.
- Sensitive-action confirmation is not yet enforced by a central policy engine.
- Phase 4 voice loop is CI verified, but physical-device behavior is untested. Voice recognition is not wake-word, always-on, or background listening. Wake-word detection and a privacy-compliant foreground service are deferred to the floating-assistant phase.
- A floating overlay, persistent memory, Room database, Compose UI, and central settings/repository architecture are not yet implemented.
- Voice-language choice controls speech and default AI language; the whole application UI has not yet been localized.
- Phase 4 CI run #57 passed tests, APK build, and APK verification. Physical-device installation, voice behavior, accessibility interaction, and target-device usability review remain unverified.

## Build and verification

- Android Gradle Plugin: 8.7.3
- Kotlin Android plugin: 2.0.21
- JDK: 17
- Gradle: 8.9 in CI
- Compile SDK: 35
- Minimum SDK: 26

The GitHub Actions workflow at `.github/workflows/android.yml` runs unit tests, builds the debug APK, checks APK integrity and required manifest components, verifies the debug signature, and uploads the APK only after validation. It runs on pushes to `main`, pull requests targeting `main`, and manual dispatch.

Latest Phase 3 source build and verification: [GitHub Actions run #31](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46237833798), source app commit `d447d7b15a617347b3e7f7525734462ac79986cc` (documentation-only commit `4b208d4b4d4c2009226c6ecbf680118cc8d95ef6` followed). Artifact: `JARVIS-debug-apk`, ID `15300279771`. Downloaded APK SHA-256: `2dd2ced3276439cbd18850f95a9b1ff269e35577d2c9f97ff99ebd0ce43b001f`; APK archive integrity was independently verified.

The repository has no checked-in Gradle Wrapper; CI installs Gradle 8.9 directly. Open the repository in a compatible Android Studio installation or use the Actions artifact for a CI build.

## Setup

1. Install the debug APK on an Android device.
2. Open JARVIS and configure an HTTPS OpenAI-compatible API Base URL and key in API Settings.
3. Save settings to load available models; alternatively enter a manual model ID.
4. Tune temperature, token limit, timeouts, and streaming as supported by your provider.
5. Enable JARVIS Accessibility manually in Android Settings only when you intend to use phone interaction.
6. Grant microphone permission to use speech recognition.
7. Start with low-risk read-only requests.

Never publish API keys in GitHub commits, issue reports, or screenshots.
