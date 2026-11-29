# JARVIS Mobile Agent

Native Android personal AI assistant, developed incrementally.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current app experience

- Dark graphite JARVIS command-center home screen with restrained cyan/silver accents.
- Custom vector JARVIS launcher icon.
- First-launch onboarding for introduction, Persian/English voice language, response detail, API setup, microphone, and optional Accessibility.
- Dedicated API setup dialog for endpoint and key.
- Persistent Persian/English voice preference used by Android speech recognition and Text-to-Speech.
- Persistent Concise/Balanced/Detailed response preference included in AI system instructions.
- OpenAI-compatible API model retrieval and chat completion flow.
- Accessibility service for visible text, app launch, coordinate gestures, text entry, Back, and Home.
- Pure Kotlin agent task lifecycle foundation and six unit tests.

See [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) for phase tracking and verified limitations.

## Current prototype limitations

- API key remains stored in ordinary SharedPreferences, not encrypted. The settings screen discloses this limitation.
- Conversation history is currently in memory only.
- The Activity does not yet use the new Agent state machine; multi-round observe/act/verify is not complete.
- Sensitive-action confirmation is not yet enforced by a central policy engine.
- Speech input uses Android's recognition UI, not a persistent wake-word service.
- A floating overlay, persistent memory, Room database, MVVM/repository migration, and Compose UI are not yet implemented.
- Voice-language choice controls speech and default AI language; the whole application UI has not yet been localized.
- The new UI has passed CI build checks but has not yet been reviewed on the target Android device.

## Build and verification

- Android Gradle Plugin: 8.7.3
- Kotlin Android plugin: 2.0.21
- JDK: 17
- Gradle: 8.9 in CI
- Compile SDK: 35
- Minimum SDK: 26

The GitHub Actions workflow at `.github/workflows/android.yml` runs unit tests, builds the debug APK, checks APK integrity and required manifest components, verifies the debug signature, and uploads the APK only after validation. It runs on pushes to `main`, pull requests targeting `main`, and manual dispatch.

Latest verified application build: [GitHub Actions run #11](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46236733292), source commit `a2b0fd7a7899f83bd1df91044fe92de06b30812d`.

The repository has no checked-in Gradle Wrapper; CI installs Gradle 8.9 directly. Open the repository in a compatible Android Studio installation or use the Actions artifact for the CI build.

## Setup

1. Install the debug APK on an Android device.
2. Open JARVIS and enter an HTTPS OpenAI-compatible API Base URL and API key in API Settings.
3. Load models and select the desired model.
4. Enable JARVIS Accessibility manually in Android Settings only when you intend to use phone interaction.
5. Grant microphone permission to use speech recognition.
6. Start with low-risk read-only requests.

Never publish API keys in GitHub commits, issue reports, or screenshots.
