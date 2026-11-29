# JARVIS Development Status

Last reviewed: 2026-11-29
Repository: `gogolemagol533-creator/JARVIS`
Branch: `main`

## Current checkpoint
- **Phase 0 — Repository inspection and recovery: completed (inspection only).**
- **Phase 1 — Project foundation and architecture: not started.**
- Working baseline before this documentation checkpoint: `157ef521b0eb2e8765b3a2fe344d95eddc500ea6`.
- The GitHub connection currently has repository push/admin permissions.
- No application source files have been changed by this checkpoint; it establishes persistent project instructions and a factual baseline.

## Repository inventory
- `app/src/main/java/com/ahmad/jarvis/MainActivity.kt`: single Activity, programmatic Android Views, API configuration/model fetch, recognizer intent, Persian TTS, chat completion, and one tool-call round.
- `app/src/main/java/com/ahmad/jarvis/JarvisAccessibilityService.kt`: visible text traversal, installed-app launch, gesture tap/swipe, focused-field text set, Back, and Home.
- `app/src/main/AndroidManifest.xml`: launcher Activity, Internet/audio/overlay/package-visibility permissions, and exported accessibility service protected by `BIND_ACCESSIBILITY_SERVICE`.
- `app/src/main/res/xml/accessibility_config.xml`: accessibility service configuration.
- `app/build.gradle`: application ID `com.ahmad.jarvis`, compile SDK 35, min SDK 26, target SDK 28, Java 17.
- Root `build.gradle`: Android Gradle Plugin 8.7.3 and Kotlin Android plugin 2.0.21.
- `settings.gradle`: one `:app` module.
- `.github/workflows/main.yml`: current debug APK workflow.
- No Gradle wrapper, unit-test source set, UI tests, Room database, or persistent application state is present in the inspected tree.

## Verified baseline
- GitHub default branch: `main`.
- Latest inspected source commit: `157ef521b0eb2e8765b3a2fe344d95eddc500ea6`.
- Latest inspected CI run at review time: run #9, ID `46217116117`, completed with conclusion `success`.
- The run's Build APK and Upload APK steps both completed successfully.
- Artifact: `JARVIS-debug-apk`, artifact ID `15292136602`.
- Downloaded artifact ZIP integrity passed; contained `app-debug.apk` (832,227 bytes).
- APK ZIP integrity passed. Binary manifest inspection confirmed package ID `com.ahmad.jarvis`, launcher Activity `com.ahmad.jarvis.MainActivity`, and accessibility service `com.ahmad.jarvis.JarvisAccessibilityService`.
- The APK contains DEX files and the accessibility configuration resource.
- APK signature details, installation, runtime behavior, and physical-device behavior have not been independently verified.
- No unit, instrumentation, UI, API integration, or device tests were present in the workflow.

## Confirmed technical risks / gaps
1. API key is stored in ordinary `SharedPreferences`, not encrypted.
2. Chat history exists only in an Activity-owned in-memory `JSONArray`; it is not persisted.
3. The tool-calling path executes one returned batch and makes one follow-up request; it does not yet implement a bounded, iterative observe/act/verify agent loop.
4. Accessibility action return values are not consistently followed by a fresh screen observation and postcondition check. A dispatched gesture is not equivalent to a verified user goal.
5. The current safety requirement appears in the system prompt only; there is no hardcoded confirmation gate for consequential actions.
6. Speech input repeatedly launches the system recognition Activity rather than using a fully managed continuous recognition session. Wake-word detection is not implemented.
7. The UI is built with platform Views, not Compose/Material 3; the main Activity currently owns several unrelated responsibilities.
8. The current workflow does not trigger on pull requests, run tests, or inspect APK internals. It currently lives at `.github/workflows/main.yml`, not the requested `android.yml`.
9. The build currently depends on the Gradle setup action's environment; there is no checked-in Gradle wrapper.
10. No real-device test has been evidenced.

## Phase tracker
| Phase | Status | Notes |
|---|---|---|
| 0 — Repository inspection and recovery | Complete | Source, tree, configuration, recent commits, and latest CI run inspected |
| 1 — Foundation and architecture | Pending | Design incremental migration and test foundation before moving existing code |
| 2 — Brand identity and UX | Pending | Preserve existing working controls while evolving UI |
| 3 — AI engine and API management | Pending | Secure configuration, model and request lifecycle |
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
| 14 — Testing and QA | Pending | Unit, integration, UI, build and device checks |
| 15 — CI/CD and APK automation | Partially present | Existing build workflow works; PR triggers and APK verification are missing |

## Next action
Begin Phase 1 by introducing a testable foundation in small increments: establish a reproducible Gradle entry point, identify Android/Gradle compatibility, add the minimum required architecture boundaries and tests, then build through CI before migrating existing Activity behavior. Do not rewrite the entire Activity in one step.
