# JARVIS Mobile Agent

Native Android assistant prototype and incremental development project.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current verified capabilities

- OpenAI-compatible API configuration and model-list retrieval.
- Persian system speech-recognition activity integration.
- Persian Android Text-to-Speech integration.
- Chat Completions requests with one tool-call batch.
- Accessibility service for visible text, app launch, coordinate gestures, text entry, Back, and Home.
- A pure Kotlin agent-task lifecycle foundation with unit tests.

The repository is under active development. See [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) for phase tracking and verified limitations.

## Current prototype limitations

- API key is currently stored in ordinary SharedPreferences. Do not treat this prototype storage as encrypted.
- Conversation history is currently in memory only and is not retained across process restarts.
- Tool execution is not yet a full observe/act/verify loop; the lifecycle foundation does not mean the Activity already uses it.
- Sensitive-action confirmation is not yet enforced by a central policy engine.
- Speech input uses Android's recognition UI, not a persistent wake-word service.
- A floating overlay, persistent memory, Room database, and Compose UI are not yet implemented.
- Physical-device installation and behavior require testing on the target device.

## Build and verification

- Android Gradle Plugin: 8.7.3
- Kotlin Android plugin: 2.0.21
- JDK: 17
- Gradle: 8.9 in CI
- Compile SDK: 35
- Minimum SDK: 26

The GitHub Actions workflow at `.github/workflows/android.yml` runs unit tests, builds the real debug APK, checks APK integrity and required manifest components, verifies the debug signature, and uploads the APK only after validation. It runs on pushes to `main`, pull requests targeting `main`, and manual dispatch.

The repository currently has no checked-in Gradle Wrapper; CI installs the pinned Gradle version directly. Open the repository in a compatible Android Studio installation or use the Actions artifact for the verified CI build.

## Setup

1. Install the debug APK on an Android device.
2. Open JARVIS and enter an OpenAI-compatible API Base URL and API key.
3. Load models and select the desired model.
4. Enable JARVIS Accessibility manually in Android Settings only when you intend to use phone interaction.
5. Grant microphone permission to use speech recognition.
6. Start with low-risk read-only requests.

Never publish API keys in GitHub commits, issue reports, or screenshots.
