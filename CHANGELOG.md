# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## [Unreleased]

### CI validation hardening — 2026-11-29
- Replaced the previous build-only workflow with `.github/workflows/android.yml`.
- Added pull-request validation for changes targeting `main`.
- Pinned CI Gradle to 8.9 and Android SDK/build-tools inputs.
- Added the JUnit test task before APK assembly.
- Added APK archive, application ID, launcher Activity, Accessibility service/permission, DEX, and debug-signature checks.
- Artifact upload now runs only after all validation steps succeed.

### Phase 1 foundation — 2026-11-29
- Added a pure Kotlin agent task lifecycle model and strict state-transition validator.
- Added JUnit tests for valid transitions, confirmation pause, mandatory verification, cancellation, terminal-state protection, and reset.
- Added JUnit 4.13.2 as a test-only dependency.
- Updated README and DEVELOPMENT_STATUS.md to describe verified capabilities and unimplemented areas accurately.

### Phase 0 baseline — 2026-11-29
- Inspected the tracked source tree, Gradle configuration, Android manifest, main Activity, accessibility service, resources, and Actions workflow.
- Verified CI run #9 created a real debug APK; downloaded and inspected archive integrity and key binary manifest attributes.
- Added permanent engineering instructions in AGENTS.md.
- No existing application functionality was removed during baseline inspection.
