# Changelog

All notable JARVIS changes are recorded here. Entries distinguish implementation from verification.

## [Unreleased]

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
