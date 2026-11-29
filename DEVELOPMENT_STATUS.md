# JARVIS Development Status

Last reviewed: 2026-11-29  
Repository: `gogolemagol533-creator/JARVIS`  
Branch: `main`

## Current checkpoint
- **Phase 0 — Repository inspection and recovery: completed.**
- **Phase 1 — Foundation: initial agent lifecycle and test foundation implemented; broader MVVM/repository separation remains.**
- **Phase 2 — Brand identity and UX: initial design implementation and CI verification completed; target-device visual/usability review remains.**
- **Phase 3 — AI engine and API management: implementation completed; final latest-commit CI verification pending.**
- **Phase 15 — CI/CD and APK automation: existing workflow has previously passed full tests/build/APK checks; latest Phase 3 source is awaiting its final workflow run.**
- Latest Phase 3 implementation commit: `d447d7b15a617347b3e7f7525734462ac79986cc`.
- Phase 2 CI run #11: `46236733292`, conclusion `success`.

## Phase 0 / 1 baseline
- Permanent project instructions and baseline status were introduced in commit `a6cd94583d5a376342e57dd8a2f11981d536dcdd`.
- Agent lifecycle model and six unit tests were added in commit `398efc68a458b090a4076ed3e57aaa167f576e25`.
- Test/build/verification workflow was added in commit `324b0ca240b986b18b0c82dabb14c4519d9c671f`.

## Phase 2 implementation
- Replaced the form-first home screen with a dark graphite command-center layout.
- Added a restrained silver/cyan brand system, JARVIS voice-console motif, clearer typography, reusable buttons/panels, and creator attribution.
- Moved API base URL and key fields into a dedicated API settings dialog while retaining existing preference keys and API/model behavior.
- Added first-launch onboarding covering the assistant introduction, default voice language, response detail style, API connection, microphone, and optional Accessibility setup. Intro and nonessential setup steps can be skipped and completed later.
- Added persistent user-selectable Persian/English voice-language preference; it controls Android Speech Recognition language and TextToSpeech locale.
- Added persistent Concise/Balanced/Detailed response preference; the selected style is applied to the model's system instruction.
- Added a preferences dialog accessible from the home screen so language and response style can be changed after onboarding.
- API setup accepts HTTPS endpoints, aligned with the app's cleartext-traffic policy.
- Added a custom vector JARVIS launcher icon and registered it in the Android manifest.
- Preserved existing API calls, model retrieval, speech recognition flow, TTS, transcript, and Accessibility settings route. No existing functional subsystem was intentionally deleted.
- **Still pending:** Persian/English localization of the application UI itself, visual/usability review on the target device, and a physical-device runtime test.

## Phase 3 implementation
- Extracted API transport operations into `OpenAiCompatibleClient`; Activity no longer directly constructs HTTP connections.
- Added API configuration validation for HTTPS URLs, host, embedded credentials, query/fragment rejection, nonempty API key, timeout bounds, temperature, and response-token bounds.
- Added encrypted API key storage using AndroidX EncryptedSharedPreferences with an Android Keystore-backed master key.
- Added first-run migration from the legacy plaintext `jarvis` preference key; the legacy key is removed only after encrypted storage can be read back.
- Added real model-list retrieval, sorted/deduplicated IDs, manual model-ID override, and model selection fallback.
- Added configurable temperature (0.0–2.0), maximum response tokens, connect timeout (1–120 sec), response timeout (1–180 sec), and streaming on/off.
- Added Server-Sent Events chat streaming with text updates in the Activity UI and reconstruction of streamed tool-call IDs, function names, and arguments.
- Added a request-cancel control that disconnects the active HTTP connection.
- Added provider-safe HTTP error messages for auth, endpoint/model, timeout, rate limit, and server errors; raw response bodies are not shown.
- Added a bounded one-retry policy for transient model discovery GET failures (5xx/network I/O); chat POST requests are intentionally not replayed automatically.
- Expanded configuration tests and added retry-policy tests.
- Final CI on the latest source commit is pending; a previous intermediate Phase 3 commit (`6e475b41a5ddb011f3de6125b03a6fb95b3f29fb`) passed unit tests, debug APK assembly, archive/manifest/DEX/signature checks, and artifact upload. The later manual-model, timeout, retry, and scroll-dialog changes still require latest-run confirmation.

## Actual current application architecture
- `MainActivity.kt`: still contains UI, API network requests, speech recognition activity, TTS, chat history and tool dispatch. Phase 2 changes presentation and preferences only; it does not claim a completed MVVM migration.
- `JarvisAccessibilityService.kt`: currently contains screen text traversal and basic UI/device actions.
- `core/agent/`: task lifecycle state machine; not yet integrated with Activity execution.
- `app/src/test/`: JUnit tests for task-state transitions.

## Known issues / remaining work
1. Final CI verification for latest Phase 3 source is pending.
2. Live provider integration and streamed tool-call compatibility have not been tested with a configured API on a physical device.
3. Conversation history exists only in Activity-owned memory; persistence remains pending.
4. Current Activity does not yet consume the new task state machine; bounded multi-round planning, post-action observation, and independent verification remain pending.
5. Accessibility results are not consistently followed by a fresh screen observation and postcondition check.
6. Safety is currently expressed in prompt text; no hardcoded central confirmation gate exists yet.
7. Speech input uses Android's recognition UI, not a persistent wake-word service; voice output relies on installed system voices.
8. No floating overlay, persistent memory, Room database, Compose UI, or MVVM/repository migration is implemented.
9. UI language preferences currently control voice input/output and AI response language; the entire application interface has not yet been localized.
10. No physical-device test has been evidenced.

## Phase tracker
| Phase | Status | Notes |
|---|---|---|
| 0 — Repository inspection and recovery | Complete | Source, tree, configuration, CI, and APK inspected |
| 1 — Foundation and architecture | In progress | Lifecycle state model/tests complete; repository/ViewModel boundaries remain |
| 2 — Brand identity and UX | Implementation complete; device review pending | Command center, icon, onboarding, voice language, response style and API settings implemented |
| 3 — AI engine and API management | Implementation complete; CI pending | Secure key, model discovery/manual ID, generation settings, SSE streaming, cancel, bounded model-list retry |
| 4 — Voice system | Pending | Managed recognition/TTS lifecycle, streaming/continuous voice and wake-word handling |
| 5 — Command center | Pending | Further state integration after architecture work |
| 6 — Accessibility and Android interaction | Pending | Semantic nodes, bounds, observations and safe actions |
| 7 — Autonomous agent | Pending | Validated tools, bounded planning and verification loop |
| 8 — Floating assistant | Pending | Overlay and foreground-service compliance |
| 9 — App launcher and device commands | Pending | Package visibility and supported device APIs |
| 10 — Memory and personalization | Pending | User-controlled persistent memory |
| 11 — Conversation and history | Pending | Persistent and bounded context |
| 12 — Settings and personalization | Pending | Persistent settings and diagnostics |
| 13 — Security and safety | Pending | Enforced confirmations |
| 14 — Testing and QA | In progress | Six unit tests pass; UI/device tests remain |
| 15 — CI/CD and APK automation | In progress | Current pipeline runs tests, builds, validates, and uploads APK; PR trigger not yet exercised |

## Next action
Proceed to Phase 3 by extracting API configuration and model discovery into a testable repository/service boundary. Prioritize secure API-key storage and safe error handling. Do not rewrite the entire Activity in one pass.
