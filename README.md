# JARVIS Mobile Agent

Native Android personal AI assistant, developed incrementally.

**Creator:** Ahmadfiroozi  
**Application ID:** `com.ahmad.jarvis`

## Current app experience
- Graphite command-center interface and onboarding.
- Persian/English foreground voice input and Android Text-to-Speech.
- OpenAI-compatible client with encrypted API-key storage, model discovery/manual ID, generation settings, streaming, cancellation, and safe errors.
- Accessibility screen inspection with bounded node traversal and ambiguity-safe semantic click; coordinate gestures remain fallback.
- Bounded multi-round agent orchestration with explicit confirmation for sensitive actions, cancellation, loop budgets, and fail-closed tool validation.
- Floating assistant overlay with draggable orb and compact panel.
- Installed-app launcher with safe ambiguity handling and favorites.
- Opt-in, user-authored personal memory and locally persisted conversation history.
- Central settings hub and privacy-conscious diagnostics.

## Build and verification
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, Gradle 8.9 in CI, compile SDK 35, min SDK 26.
- Main CI workflow runs unit tests, builds the debug APK, validates package/components/DEX/archive/signature, and uploads a 14-day artifact.
- Tagging a version as `vX.Y.Z` starts the beta release workflow. It reruns unit tests, builds a versioned APK, verifies package/signature/archive, calculates SHA-256, and publishes a GitHub prerelease with the APK and checksum.
- Beta APKs are debug-signed for testing only. Production distribution requires a protected release keystore and GitHub Actions secrets; no private signing material is stored in the repository.
- CI run #173 passed the Phase 14 QA regression suite and APK verification: [workflow run](https://github.com/gogolemagol533-creator/JARVIS/actions/runs/46269029479).

## Current limitations
- MainActivity remains monolithic; complete MVVM/repository migration is incomplete.
- Provider/API behavior, voice interaction, overlay, accessibility actions, and app launching still require physical-device testing.
- Semantic click dispatch does not prove the intended UI outcome; the app must re-inspect.
- Text input currently requires an already-focused editable field.
- Voice is foreground-only; wake-word and always-on/background microphone listening are not implemented.
- The CI beta release is debug-signed and is not a production-signed release.

## Setup
1. Install the CI debug APK or a tagged beta APK.
2. Configure an HTTPS OpenAI-compatible API endpoint/key; select or enter a model.
3. Enable Accessibility manually only if phone interaction is desired.
4. Grant microphone permission for voice.
5. Begin with read-only, low-risk requests.

Never commit API keys, passwords, signing keys, or personal data.
