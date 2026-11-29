# JARVIS Engineering Instructions

## Project identity
- Product: JARVIS, a native Android personal AI assistant.
- Creator: Ahmadfiroozi.
- Application ID: `com.ahmad.jarvis`.
- Primary repository: `gogolemagol533-creator/JARVIS`.
- Primary branch: `main`.

## Mission
Develop the existing Android application into a dependable Persian/English AI assistant with real voice interaction, user-authorized Android accessibility interaction, observable multi-step task execution, persistent user-controlled memory, and a compact floating interface.

The current repository is an early prototype. Requirements in the project brief are targets, not claims that the current code already implements them.

## Non-negotiable change policy
1. Inspect relevant source, configuration, resources, and tests before editing.
2. Preserve functional behavior and reusable assets. Do not delete, replace, or simplify existing functionality to reduce effort.
3. Make the smallest coherent change that solves the identified problem. Avoid broad rewrites without a tested migration path.
4. Never fake an API response, tool result, permission, action, test, build, APK, or device verification.
5. Do not mark a feature complete until the implementation exists and its required verification has passed.
6. Keep the repository buildable at each practical checkpoint. Record blockers honestly.
7. Update `DEVELOPMENT_STATUS.md` and `CHANGELOG.md` for meaningful work.

## Baseline implementation facts
- Android Gradle Plugin: 8.7.3.
- Kotlin Android plugin: 2.0.21.
- Java target: 17.
- Compile SDK: 35; min SDK: 26; current target SDK: 28.
- Application currently has one programmatic View-based `MainActivity` and one `JarvisAccessibilityService`.
- Network calls currently use `HttpURLConnection` and an OpenAI-compatible API.
- API base URL and generation settings are stored in app preferences; API credentials use AndroidX EncryptedSharedPreferences backed by Android Keystore, with migration from the legacy plaintext key.
- Voice input now uses an Activity-scoped `SpeechRecognizer` callback controller with partial results, foreground pause/resume, permission-aware stopping, and five capped recoverable retries; TTS uses Android `TextToSpeech`. Wake-word/background listening is not yet implemented.
- The current `MainActivity` now displays the existing agent task state machine during chat/tool-call flows; model-reviewed tool results are not yet independently verified against fresh screen state.
- Accessibility currently reads visible text and exposes app launch, coordinate tap, text input, swipe, Back, and Home actions.
- Conversation history is currently an in-memory `JSONArray`.
- Current source does not yet have Room, DataStore, Compose, a DI framework, a modular agent runtime, or a persistent floating overlay.
- The current project has no Gradle wrapper or repository test source tree.
- The existing workflow is `.github/workflows/main.yml`; it builds a debug APK and uploads an artifact.

Re-check these facts against source before relying on them; this section is a baseline, not a substitute for inspection.

## Architecture direction
Evolve incrementally toward clear boundaries for:
- Presentation and UI state.
- Domain models and use cases.
- AI/API transport and model configuration.
- Voice recognition and speech synthesis.
- Accessibility observation and interaction.
- Agent planning, validated tool registry, execution, and verification.
- Local persistence, memory, and conversation history.
- Permission and safety-confirmation policy.
- Settings and diagnostics.

Prefer Kotlin, Jetpack Compose/Material 3 for new UI where appropriate, MVVM, repositories, coroutines/Flow, Room, and DataStore. Add dependencies only when justified. Introduce interfaces and tests before moving working behavior. Keep Android platform interactions behind narrow abstractions.

## Security and privacy
- Never commit API keys, passwords, personal tokens, signing keys, or user data.
- Never print credentials or authorization headers to logs or error messages.
- API credentials must remain in Android-appropriate secure storage; do not reintroduce plaintext persistence.
- Validate API base URLs and handle network failures, cancellation, timeouts, and non-2xx responses.
- Request only permissions necessary for a clearly explained feature.
- Do not bypass Android permission prompts, sandboxing, background-execution limits, or accessibility safeguards.
- Do not automatically save sensitive information to memory. Memory must be inspectable, editable, and deletable by the user.

## Agent execution and safety
- Prefer semantic accessibility-node actions over coordinate gestures.
- Treat tool schemas and arguments as untrusted input; validate names, types, ranges, and state.
- Apply bounded execution loops, retry limits, cancellation, and timeouts.
- Observe the screen before actions when needed and re-observe after each action. A dispatched gesture or accepted intent is not proof of task completion.
- Verify the intended postcondition before reporting success.
- Require explicit user confirmation before sending messages, publishing, deleting important data, purchasing, financial activity, sharing sensitive information, or changing sensitive device settings.
- Do not expose unrestricted shell execution or arbitrary code execution to the model.

## Build and verification
- Read this file, `DEVELOPMENT_STATUS.md`, and `CHANGELOG.md` before resuming work.
- Use the repository's configured Android Gradle Plugin and JDK requirements.
- Run the narrowest relevant unit tests first, then the full test suite and debug build.
- CI must build the real application, run available checks, validate the produced APK (including package ID and required components), and fail when expected outputs are missing.
- Distinguish source-level review, CI build success, APK inspection, emulator testing, and physical-device testing. They are different levels of evidence.
- Never claim a device test unless it was actually performed on a device.

## Git practice
- Use descriptive, focused commits.
- Preserve the existing `main` history; do not force-push.
- Before moving a branch ref, verify the expected current head.
- Do not push secrets or generated local state.
- At each phase checkpoint, update progress documentation and verify the resulting commit and CI state.
