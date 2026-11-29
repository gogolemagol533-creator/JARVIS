# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## [Unreleased]

### Phase 2 — Brand and UX — 2026-11-29
- Introduced a premium graphite command-center home screen with restrained cyan/silver accents, clearer information hierarchy, and reusable visual components.
- Moved API configuration into a dedicated dialog while retaining existing preference keys and API/model operations.
- Added first-launch onboarding for assistant introduction, API configuration, voice permission, and optional Accessibility setup.
- Added a custom vector JARVIS launcher icon and registered it in the Android manifest.
- Preserved the existing speech, API, model, transcript, and Accessibility interaction code paths.
- Build and target-device UI verification are pending.

### CI validation hardening — 2026-11-29
- Added `.github/workflows/android.yml` for push, pull-request, and manual builds.
- Added unit tests, debug APK assembly, archive/manifest/DEX/signature checks, and verified artifact upload.

### Phase 1 foundation — 2026-11-29
- Added pure Kotlin agent task lifecycle state model and strict transition validator.
- Added six JUnit tests for valid transitions, confirmation pause, mandatory verification, cancellation, terminal-state protection, and reset.
- Added JUnit 4.13.2 as test-only dependency.

### Phase 0 baseline — 2026-11-29
- Inspected tracked source tree, Gradle configuration, Android manifest, main Activity, accessibility service, resources, and Actions workflow.
- Verified CI run #9 created a real debug APK; downloaded and inspected archive integrity and key binary manifest attributes.
- Added permanent engineering instructions in AGENTS.md.
