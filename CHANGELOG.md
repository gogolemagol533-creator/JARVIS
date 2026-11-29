# Phase 7 — Autonomous agent (in progress) — 2026-11-29\n- Added `AgentLoopEngine`: bounded multi-round decision loop, sequential tool calls, transcript feedback, cancellation checks, tool-error containment, and confirmation callback for consequential tools.\n- Added tests for tool feedback, denied confirmation, round-limit stopping, cancellation, and recoverable tool errors. CI #86/#87 currently running/queued; implementation is not yet CI-verified. Android chat integration remains pending.\n\n# Phase 7 — Autonomous agent foundation — 2026-11-29 (in progress)\n- Added `AgentLoopBudget` with hard limits for model rounds and tool calls (default 6 rounds / 10 calls). Limits are monotonic within each run and reject invalid zero/negative configuration.\n- Added unit tests for each cap, independent budgets, and invalid limits. Full multi-round orchestration, per-action confirmation gates, and cancellation handling remain to be integrated.\n\n# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## Phase 6 — Accessibility and Android interaction (in progress) — 2026-11-29
- Added bounded accessibility tree inspection (350-node/12,000-character limits) with visible text/descriptions and node interaction flags.
- Added semantic label-based click tool: unique exact/partial labels resolve; ambiguous results are rejected.
- Prompt now prefers inspection and semantic clicking; coordinate gestures remain fallback.
- Added matcher unit tests for exact, unique partial, ambiguous, blank, and duplicate-label cases.
- CI #78 (`46240814374`) failed one matcher test due to an incorrect test expectation; the test was corrected and CI #79 (`46242147306`) queued. Phase 6 is not yet complete.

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
