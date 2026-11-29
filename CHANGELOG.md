# Changelog

All notable JARVIS changes are recorded here. Entries distinguish documentation, implementation, and verification.

## [Unreleased]

### Baseline inspection — 2026-11-29
- Inspected the complete tracked source tree on `main`, including Gradle files, Android manifest, Activity, accessibility service, resources, and GitHub Actions workflow.
- Recorded the actual prototype capabilities and known gaps in `DEVELOPMENT_STATUS.md`.
- Verified that GitHub Actions run #9 built and uploaded a real debug APK.
- Downloaded and checked the artifact ZIP and APK archive; inspected the compiled manifest for the expected application ID, launcher Activity, and accessibility service.
- Added permanent engineering constraints and project context in `AGENTS.md`.
- No application source behavior changed in this baseline checkpoint.
- No unit/instrumentation/device tests were run; APK signature and on-device runtime behavior remain unverified.
