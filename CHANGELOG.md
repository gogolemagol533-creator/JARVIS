# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## [Unreleased]

### Phase 2 — Brand and UX — 2026-11-29
- Introduced a premium graphite command-center home screen with restrained cyan/silver accents, clearer information hierarchy, and reusable visual components.
- Moved API configuration into a dedicated dialog while retaining existing preference keys and API/model operations.
- Added first-launch onboarding for assistant introduction, API setup, microphone permission, and optional Accessibility setup.
- Added a custom vector JARVIS launcher icon and registered it in the Android manifest.
- Aligned API endpoint validation with HTTPS-only cleartext policy.
- Fixed a Kotlin compile issue found by CI in a typography helper call.
- Verified the corrected application source in CI run #9 (`46236509656`): unit tests, APK build, archive/manifest/DEX/signature checks, and artifact upload all succeeded.
- Downloaded and independently inspected the CI artifact ZIP and embedded APK. APK SHA-256: `4456b9a63feaae384fc269fc41f176861f17a58f974b12c33894302c6109edc3`.
- Target-device UI/interaction review, UI language selection, and assistant-style customization remain pending.

### CI validation hardening — 2026-11-29
- Added `.github/workflows/android.yml` for push, pull-request, and manual builds.
- Added unit tests, debug APK assembly, archive/manifest/DEX/signature checks, and verified artifact upload.

### Phase 1 foundation — 2026-11-29
- Added a pure Kotlin agent task lifecycle model and strict transition validator.
- Added six JUnit tests for valid transitions, confirmation pause, mandatory verification, cancellation, terminal-state protection, and reset.
- Added JUnit 4.13.2 as a test-only dependency.

### Phase 0 baseline — 2026-11-29
- Inspected the tracked source tree, Gradle configuration, Android manifest, main Activity, accessibility service, resources, and Actions workflow.
- Verified CI run #9 from the pre-Phase-2 baseline created a debug APK; downloaded and inspected archive integrity and key binary manifest attributes.
- Added permanent engineering instructions in AGENTS.md.
