## Phase 12 — Settings hub and diagnostics (implementation started; CI/device test pending) — 2026-11-29
- Reworked the header SETUP action to open a central settings hub with routes to API/model configuration, voice/response preferences, personal memory, conversation history, Accessibility settings, and system diagnostics.
- Added a diagnostics view showing API host (not full URL/key), API-key configured state, model selection, language/style, streaming status, microphone permission, Accessibility status, memory status/count, and saved-history count.
- API key remains masked/not displayed; diagnostics are informational and do not claim to verify live connectivity.
- CI validation pending.

## Phase 11 — Conversation and history (complete; CI verified, device test pending) — 2026-11-29
- Bounded local conversation history preserves message roles and tool metadata, restores on app startup, and supports clearing with confirmation without affecting memory.
- CI run #160 (`46247875742`) succeeded: unit tests, debug APK build, APK package/components/DEX/archive/signature verification, and artifact upload. Physical-device testing remains pending.

## Phase 9 — App launcher and device commands (complete; CI verified, device test pending) — 2026-11-29
- Searchable installed-app launcher with label/package matching, package-name search, and duplicate-label disambiguation.
- Favorites can be pinned/unpinned by long-press and are persisted; favorites sort first.
- Agent app catalog `list_apps` is read-only. App launch resolves exact matches first and accepts only unique partial matches; ambiguous matches are rejected.
- CI run #138 (`46246272841`) passed tests, debug APK build, package/component/DEX/archive/signature verification, and artifact upload. Physical-device testing remains pending.


## Phase 10 — Memory and personalization (complete; CI verified, device test pending) — 2026-11-29
- Introduced a bounded personal-memory manager (24 notes maximum, 300 characters per note) with add/edit/delete/clear and duplicate protection.
- Added settings UI for user-authored memory notes, opt-in prompt injection toggle, and persistence in app-local preferences; long-press removes a note, tap edits it.
- Memory is never auto-extracted from conversations; context is added only when enabled and is treated as user context, not instructions. Test coverage added for limits, duplicate/blank rejection, CRUD, and prompt context.
- CI run #149 (`46247025211`) passed tests, debug APK build, APK verification, and artifact upload. Physical-device testing remains pending.


# Phase 8 — Floating Assistant (implementation; CI pending, device test pending) — 2026-11-29
- Extended the existing foreground floating overlay service: movable orb, compact panel, open-main-app shortcut, hide/stop action, and nearest-edge docking.
- Orb coordinates are clamped to display bounds and now persisted across service restarts with SharedPreferences.
- Panel width is responsive on narrower displays; background microphone remains off in this floating service.
- Added pure `FloatingOrbPosition` geometry helpers and unit tests for screen bounds, small displays, and nearest-edge docking.
- CI run #118 (`46244667972`) passed unit tests, APK build, package/component/DEX/archive/signature verification, and artifact upload. The position persistence update is in the latest commit and awaits CI. Physical-device validation remains pending.


# Phase 7 — Autonomous Agent (complete; CI verified, device testing pending) — 2026-11-29
- Android chat integrates a bounded model/tool loop: maximum 6 model rounds and 10 tool calls per user task, sequential tool-result feedback, cancellation, lifecycle updates, and exception containment.
- Centralized `AgentToolSafetyPolicy` classifies tools: screen inspection is read-only, app launch/back/home are navigation, and screen tap/type/swipe actions require user approval; unknown tools default to confirmation.
- Sensitive actions display a confirmation dialog with bounded argument details and a 90-second wait; rejection/cancel/timeout stops the interaction rather than allowing the model to retry.
- Added policy unit tests and platform-neutral loop/budget tests for feedback, limits, cancellation, tool failures, and denied confirmation.
- CI run #106 (`46243976889`) passed unit tests, debug APK build, package/component/DEX/archive/signature checks, and artifact upload. Physical-device validation remains pending.

# Phase 7 implementation notes
- AgentLoopBudget and AgentLoopEngine provide reusable, bounded orchestration primitives; the Android chat currently uses its integrated loop directly.
- Android-side safety policy and explicit consent dialog are implemented and covered by policy tests; independent MainActivity end-to-end loop tests and physical-device tests remain future QA work.

# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## Phase 6 — Accessibility and Android interaction (complete; device review pending) — 2026-11-29
- Bounded accessibility tree inspection (350 nodes / 12,000 characters), semantic unique-label click resolution, focused-field text entry, and coordinate fallback gestures with bounds validation and duration caps.
- Matcher and gesture-validator tests cover ambiguity, blank labels, exact/partial matching, screen bounds, non-finite coordinates, and swipe duration.
- CI #96 (`46243437638`) succeeded: tests, debug APK build, APK verification, and artifact upload.

## Phase 5 — Command center/task-state integration — 2026-11-29
- Connected the existing `AgentTaskStateMachine` to the live chat lifecycle in `MainActivity`.
- Added visible task-progress UI for current lifecycle state and detail.
- Chat-only and tool-call flows show lifecycle progress; failures and cancellation are surfaced.
- Added lifecycle integration coverage.
- CI run #66 (`46239636912`) succeeded on commit `ada94c076c6446f92aa8be5b611e98a90e96ddc0`: tests, debug APK build, APK package/components/DEX/archive/signature checks, and artifact upload passed.
- The VERIFYING state is a model review of action/tool results only; independent post-action observation and verification remain deferred to Phase 6/7.

## Phase 4 — Voice system — 2026-11-29
- Activity-scoped SpeechRecognizer/TTS callback controller, partial transcript, language selection, and speech lifecycle integration.
- Recognition pauses during AI work and resumes after TTS completion; foreground lifecycle guards, cleanup, and bounded retries.
- CI run #57 (`46239051994`) passed tests, debug APK build and verification.
- Wake-word/always-on background listening and physical-device testing remain deferred.

## Phase 3 — AI engine and API management — 2026-11-29
- Dedicated OpenAI-compatible client, HTTPS/API configuration validation, Android Keystore-backed encrypted key storage and legacy migration.
- Model discovery/manual model ID, temperature/token/timeouts/streaming settings, SSE streaming, tool-call delta assembly, cancellation and safe error handling.
- Bounded transient retry only for model-list GET; chat POST requests are not automatically replayed.
- CI run #31 (`46237833798`) passed tests/build/APK verification.

## Phase 2 — Brand, UX and onboarding preferences — 2026-11-29
- Graphite command-center layout, API settings dialog, first-run onboarding, voice-language and response-detail preferences, custom vector icon.
- CI run #11 (`46236733292`) passed unit tests and APK verification.

## Phase 1 — Foundation
- Added agent task lifecycle model and transition tests.

## Phase 0 — Repository inspection
- Inspected source, build configuration, manifest, accessibility service, resources, and CI baseline.


## Phase 11 — Conversation and history (implementation underway; CI/device test pending) — 2026-11-29
- Added bounded persistent conversation history retaining message roles and tool-call metadata, with a 160-entry cap and serialized-size budget.
- History is stored locally, restored on app startup into the activity log, and can be cleared through a confirmation flow without deleting personal memory notes.
- Added unit coverage for restore, role/tool metadata preservation, add/serialization, message trimming, malformed storage, clear, and size budget.
- CI and physical-device validation pending.
