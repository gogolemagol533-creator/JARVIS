# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.


## Phase 3 — AI engine and API management — 2026-11-29
- Added a dedicated OpenAI-compatible HTTP client for model discovery and chat completion.
- Added Android Keystore-backed encrypted API-key storage and migration from the prior plaintext preference.
- Added endpoint/API configuration validation and safe user-facing HTTP/network errors.
- Added model discovery and manual model-ID entry.
- Added configurable temperature, maximum response tokens, connect/response timeout, and streaming preference.
- Added SSE streaming to the conversation UI, streamed tool-call assembly, and request cancellation.
- Added one bounded retry for transient model-list GET failures; chat requests are not replayed.
- Expanded validator/retry unit tests. Latest-source workflow run #31 (`46237833798`) passed tests, debug build, APK package/component/DEX/archive/signature verification, and artifact upload. Downloaded APK (2,087,743 bytes) was independently inspected and ZIP integrity verified; SHA-256 `2dd2ced3276439cbd18850f95a9b1ff269e35577d2c9f97ff99ebd0ce43b001f`.

## [Unreleased]

## Phase 5 — Command center task-state integration — 2026-11-29
- Connected the existing `AgentTaskStateMachine` to the live chat request lifecycle in `MainActivity`.
- Added a visible task-progress strip showing current lifecycle stage and short activity detail.
- Chat-only responses and tool-call flows display lifecycle states; failures/cancellation show terminal state.
- Tool results are currently reviewed by the model follow-up only; independent screen/postcondition verification is not implemented yet.
- Source commit `2e5cad09498132c87ed575dd28c55d84640a8b63`; CI run #62 pending.

## Phase 4 — Voice system (initial implementation) — 2026-11-29
- Introduced an Activity-scoped `VoiceInteractionController` to own Android SpeechRecognizer and TextToSpeech lifecycle instead of the legacy speech-recognition Activity-result flow.
- Added partial transcript status feedback, final transcript callbacks into the existing chat pipeline, and a retry policy that stops on missing microphone permission.
- Recognition now pauses during AI processing and resumes after TTS completion; fallback resume covers unavailable speech output.
- Added Activity background pause/resume and resource cleanup on destruction.
- Added three policy tests for permission-error handling and bounded retry/resume delays.
- **Phase 4 remains in progress:** CI has not yet verified the latest source; wake-word/always-on background listening and real-device voice testing remain pending.


### Phase 2 — Brand, UX and onboarding preferences — 2026-11-29
- Introduced a premium graphite command-center home screen with restrained cyan/silver accents, clearer information hierarchy, and reusable visual components.
- Moved API configuration into a dedicated dialog while retaining existing preference keys and API/model operations.
- Added first-launch onboarding for assistant introduction, Persian/English voice language, response detail style, API setup, microphone permission, and optional Accessibility setup.
- Added a persistent voice-language preference consumed by Android speech recognition and TextToSpeech.
- Added a persistent Concise/Balanced/Detailed response preference applied to the AI system instruction, with a home-screen Preferences dialog for later changes.
- Added a custom vector JARVIS launcher icon and registered it in the Android manifest.
- Aligned API endpoint validation with HTTPS-only cleartext policy.
- Fixed a Kotlin compile issue found by CI in an earlier visual-only iteration.
- Verified application source commit `a2b0fd7a7899f83bd1df91044fe92de06b30812d` in CI run #11 (`46236733292`): unit tests, APK build, archive/manifest/DEX/signature checks, and artifact upload all succeeded.
- Downloaded and independently inspected the CI artifact ZIP and embedded APK. APK size: 849,690 bytes. SHA-256: `307274ee15588e292c786e577725f3adb3d6cc44e1f662ef6e9de87258a022cd`.
- Application UI localization and target-device usability review remain pending.

### CI validation hardening — 2026-11-29
- Added `.github/workflows/android.yml` for push, pull-request, and manual builds.
- Added unit tests, debug APK assembly, archive/manifest/DEX/signature checks, and verified artifact upload.

### Phase 1 foundation — 2026-11-29
- Added a pure Kotlin agent task lifecycle model and strict transition validator.
- Added six JUnit tests for valid transitions, confirmation pause, mandatory verification, cancellation, terminal-state protection, and reset.
- Added JUnit 4.13.2 as a test-only dependency.

### Phase 0 baseline — 2026-11-29
- Inspected the tracked source tree, Gradle configuration, Android manifest, main Activity, accessibility service, resources, and Actions workflow.
- Verified the pre-Phase-2 baseline CI build and inspected its APK archive and manifest.
- Added permanent engineering instructions in AGENTS.md.
