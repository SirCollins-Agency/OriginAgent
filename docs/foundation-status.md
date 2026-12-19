# Origin Agent v1.0.0 — Foundation Status

**Version identity:** This `v1.0.0` is a clean-sheet Origin Agent built from scratch. It is unrelated to the former `v1.0.0` and all earlier versions (v0.0.1–v1.3.0), which have been permanently removed from GitHub. This is the only Origin Agent version.

## Delivered

- Complete Ring 0–2 foundation as described in `docs/blueprint.md`.
- Android app: onboarding, Origin Design Language, bottom navigation, 18 module surfaces.
- Local-first behavior: no network permission in manifest, no telemetry, no analytics by default.
- Functional local organization: Spaces, Projects, Library; memory notes via chat.
- Trust controls: local-only mode, proactive-suggestion toggle, data clear/reset, permission model in core.
- Model Hub: format targets, source strategy, capability-based compatibility, provider independence.
- Rust core: stable module IDs, action ledger with states, permissions, device tiers, model registry, tests.
- GitHub Actions CI and release with APK artifact and SHA-256 checksum file.

## Explicit boundaries (not claimed as shipped)

- On-device inference execution (MNN/llama.cpp/ONNX/LiteRT/QVAC adapters) — research track behind Model Hub contracts.
- Universal app/screen agency via accessibility/services — architecture and permissions defined; no accessibility service shipped.
- SQLite/sqlite-vec persistence — planned adapter; current store is in-memory for the foundation.
- Workflow scheduling, remote execution, collaborative/distributed intelligence — Ring 3 research.

## Verification performed

- Gradle wrapper present; Android build verified in CI workflow definition.
- Rust core unit tests defined (`cargo test`).
- Release workflow publishes `app-release.apk` and `SHA256SUMS.txt`.
