# JARVIS Development Status

Last reviewed: 2026-11-29  
Repository: `gogolemagol533-creator/JARVIS`  
Branch: `main`

## Current checkpoint
- **Phase 0 — Repository inspection and recovery: completed.**
- **Phase 1 — Project foundation and architecture: in progress.**
- **Phase 15 — CI/CD and APK automation: improved baseline; CI validation pending.**
- Previous Phase 1 code checkpoint: `398efc68a458b090a4076ed3e57aaa167f576e25`.
- This checkpoint moves the build workflow to `.github/workflows/android.yml`, adds pull-request builds, runs unit tests, and validates the produced APK before publishing it.

## Repository inventory
- `app/src/main/java/com/ahmad/jarvis/MainActivity.kt`: single Activity, programmatic Android Views, API configuration/model fetch, recognizer intent, Persian TTS, chat completion, and one tool-call round.
- `app/src/main/java/com/ahmad/jarvis/JarvisAccessibilityService.kt`: visible text traversal, installed-app launch, gesture tap/swipe, focused-field text set, Back, and Home.
- `app/src/main/java/com/ahmad/jarvis/core/agent/`: task lifecycle state machine.
- `app/src/test/java/com/ahmad/jarvis/core/agent/`: unit tests for legal transitions and safety-related lifecycle states.
- `app/build.gradle`: application ID `com.ahmad.jarvis`, compile SDK 35, min SDK 26, target SDK 28, Java 17, JUnit 4 dependency.
- Root `build.gradle`: Android Gradle Plugin 8.7.3 and Kotlin Android plugin 2.0.21.
- `.github/workflows/android.yml`: current CI workflow; tests, APK build, artifact verification, and upload.

## Verified baseline
- Default branch: `main`.
- Baseline source commit: `157ef521b0eb2e8765b3a2fe344d95eddc500ea6`.
- Baseline CI run #9: `46217116117`, completed successfully.
- Baseline artifact ZIP and APK archive integrity passed; compiled manifest confirmed package `com.ahmad.jarvis`, launcher Activity, and Accessibility service.
- APK certificate and physical-device behavior remain unverified.

## Phase 1 implementation
- Added `AgentTaskState` and `AgentTaskStateMachine`.
- Completion cannot be entered directly from execution; it requires verification.
- Added six JUnit tests for startup, normal verification, confirmation pause, invalid completion, terminal-state behavior, and reset safety.
- Added JUnit 4.13.2 as test-only dependency.
- Existing Activity and Accessibility behavior remain unchanged by the architecture checkpoint.

## Current known risks / remaining work
1. API key is stored in ordinary `SharedPreferences`, not encrypted.
2. Chat history exists only in an Activity-owned in-memory `JSONArray`.
3. Current Activity does not yet consume the new task state machine.
4. Tool loop lacks bounded multi-round planning, post-action observation, and independent verification.
5. Accessibility results are not consistently followed by a fresh screen observation and postcondition check.
6. Safety is currently expressed in prompt text; no hardcoded confirmation gate exists yet.
7. UI is platform Views, not Compose/Material 3.
8. No Gradle Wrapper exists; CI currently pins Gradle 8.9.
9. No physical-device test has been evidenced.

## Phase tracker
| Phase | Status | Notes |
|---|---|---|
| 0 — Repository inspection and recovery | Complete | Source, tree, configuration, CI, and APK inspected |
| 1 — Foundation and architecture | In progress | Lifecycle state model and tests; repository/ViewModel boundaries remain |
| 2 — Brand identity and UX | Pending | Preserve current controls while evolving UI |
| 3 — AI engine and API management | Pending | Secure configuration, request lifecycle, model management |
| 4 — Voice system | Pending | Managed recognition/TTS lifecycle, Persian and English |
| 5 — Command center | Pending | UI state must reflect real subsystem state |
| 6 — Accessibility and Android interaction | Pending | Semantic nodes, bounds, observations and safe actions |
| 7 — Autonomous agent | Pending | Validated tools, bounded planning and verification loop |
| 8 — Floating assistant | Pending | Overlay and foreground-service compliance |
| 9 — App launcher and device commands | Pending | Package visibility and supported device APIs |
| 10 — Memory and personalization | Pending | User-controlled persistent memory |
| 11 — Conversation and history | Pending | Persistent and bounded context |
| 12 — Settings and personalization | Pending | Persistent settings and diagnostics |
| 13 — Security and safety | Pending | Enforced confirmations and privacy controls |
| 14 — Testing and QA | In progress | Unit-test suite introduced; CI execution pending |
| 15 — CI/CD and APK automation | In progress | PR trigger and APK validation added; result pending |

## Next action
Verify that the new workflow runs the six tests and builds/validates the APK. Then continue Phase 1 by introducing a repository boundary around API configuration and model retrieval without changing the existing user-facing flow.
