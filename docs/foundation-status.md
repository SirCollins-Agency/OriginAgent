# Foundation Status (Blueprint v0.4.0 alignment)

This build delivers a **usable, coherent Blueprint-aligned foundation** (v0.1.0). It implements the full module surface and core local-first experiences, while advanced/runtime capabilities are wired as modular contracts and delivered progressively by ring.

## Delivered

- **Ring 0 — Foundation**
  - Origin identity/tagline and onboarding (Guest Mode first, optional membership framing).
  - ODL-based light/dark theme tokens and calm visual system (Material 3 foundation, original palette).
  - Modular navigation + capability boundaries; Explore is first-class.
  - Local-first in-memory store (no network, no telemetry).
  - Trust posture: no secrets, no hidden collection, explicit controls.
  - Rust `origin-core` module registry + tests.

- **Ring 1 — Core product surfaces (functional locally)**
  - Origin Interaction: chat UI, suggestions, local response engine, inline message actions (edit/copy/save/resend).
  - Explore: searchable module hub with status/ring labels.
  - Spaces / Projects / Library: real local create/list flows; memory notes saved from chat to Library.
  - Customize: theme mode (System/Light/Dark), local-only & proactive toggles.
  - Settings: mode display, trust/update/about navigation, clear chat/memory/reset local data.

- **Ring 2 — Capability module surfaces + contracts**
  - Files, Connect (MCP/UTCP/A2A/OpenAPI-ready), Skills, Workflow, Media, Remote, Model Hub, Trust, Updates screens.
  - Model Hub states QVAC as planned local runtime adapter behind replaceable contracts.
  - Update/release pipeline via GitHub Actions; APK artifacts + SHA256 checksums.

## Progressive (next rings, contract-ready)

- Real on-device model runtime wiring (QVAC adapter), model import/management, and inference.
- Persistent local storage (Origin Data), memory graph, and export/import.
- Real filesystem picker/scoped storage actions, project file indexing.
- Connectors execution (MCP/UTCP/A2A), skills runtime, workflow engine with approvals/history.
- Proactive intelligence, background work (WorkManager) with user-visible controls.
- Remote authenticated sessions, multimodal pipelines, sync/backup.

## Compatibility

Target: Android 8.0+ / ~4GB RAM. Heavy capabilities are designed to be resource-aware and optional.
