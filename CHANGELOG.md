## Phase 15 — CI/CD and APK automation — 2026-11-29
- Retained the existing push/PR CI pipeline: unit tests, debug APK build, package/component/DEX/archive/signature verification, and 14-day artifact upload.
- Added a tag-based beta release workflow for `vX.Y.Z`, with manual dispatch for an existing tag.
- Beta workflow reruns unit tests, applies version metadata from the tag, builds and verifies the APK, computes SHA-256, and publishes APK plus checksum as a GitHub prerelease.
- APKs are clearly identified as debug-signed beta builds; production signing is reserved for a future protected keystore/secrets setup.
- No signing keys or secrets are committed.

## Phase 14 — Testing and QA (complete; CI verified) — 2026-11-29
- Added agent-loop regression coverage for bounded rounds/tool calls, cancellation, confirmation denial, stop-on-denial, and redacted exception details.
- Expanded task lifecycle tests for invalid transitions, cancellation from confirmation, terminal states, and reset behavior.
- Fixed a Kotlin syntax issue caught by CI.
- CI run #173 (`46269029479`) passed unit tests, debug APK build, APK verification, and artifact upload.

## Phase 13 — Security and Safety
- Centralized tool-risk policy, fail-closed unknown-tool handling, strict input validation, confirmation for sensitive actions, cancellation, bounded execution, and safe error redaction.
- Security validation CI run #169 (`46249785227`) passed.
