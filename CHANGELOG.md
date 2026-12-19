# Changelog

## v1.0.0 — Ring 0–2 Foundation

**Important:** This `v1.0.0` is a new, clean-sheet Origin Agent. It does **not** refer to, continue, or contain any earlier `v1.0.0` or older Origin Agent release. All previous versions (v0.0.1–v1.3.0, including the former v1.0.0) have been permanently removed from GitHub. This is the only Origin Agent version.

Clean-sheet implementation of Origin Agent Blueprint v0.4.0. Replaces all prior foundations and removes all earlier blueprint files.

### Added
- Ring 0: identity, Origin Design Language (adaptive light/dark), onboarding, trust posture, local-only default, stable module contracts, clear/export-ready data controls.
- Ring 1: local-first Interaction with edit/copy/save/resend and suggestions; memory notes; Spaces, Projects, Library CRUD; Files/Folders surfaces; Customize and Settings.
- Ring 2: Model Hub (format/source/compatibility contracts), Connect/Skills/Workflow/Media/Remote surfaces, auditable action states and permissions, device-aware compatibility registry, release/checksum distribution.
- Rust `origin-core` with unit tests.
- GitHub Actions CI and tag-triggered release workflow with APK and SHA-256 checksums.

### Changed
- Version `1.0.0` (versionCode 10000).
- Single governing blueprint: `docs/blueprint.md` (Blueprint v0.4.0). Earlier blueprint documents deleted.

### Security
- No network permission in manifest; no telemetry; no committed secrets.

### Boundaries
- On-device inference, real accessibility agency, SQLite persistence, remote execution, and Ring 3 capabilities are explicitly future tracks, not claimed as shipped.
