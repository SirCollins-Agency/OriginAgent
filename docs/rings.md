# Ring status

This file is deliberately blunt: it distinguishes what ships from what is
planned, so the product is never described as more complete than it is.

## Ring 0 — Trust and Foundation

| Area | State | Notes |
| --- | --- | --- |
| Rust core + contracts | Delivered | `core/origin-core`: rings, access modes, processing locality, device baseline; `fmt`/`clippy`/`tests` in CI |
| Identity | Baseline delivered | Guest Mode by default; email/password membership via the Appwrite Android SDK |
| Permissions | Baseline | Client carries only endpoint + project ID; no server keys in the app |
| Security | Baseline | `SECURITY.md`, local-first default, OAuth-based MCP, no secrets in repo |
| Data architecture | Baseline delivered | Versioned JSON store, Origin-owned model types, export/import |
| Recovery | Baseline delivered | JSON export/import through the system file picker; membership sign-out keeps local data |
| Extension boundaries | Contracts only | Rules documented in `architecture.md`; enforcement lands with Ring 2 tooling |
| Instrumentation | Minimal | Build/test gates in CI; structured telemetry not yet added |
| ODL foundations | Delivered (alpha) | Original design system: bundled Inter/Space Grotesk, dark aurora + glass surfaces, custom Canvas glyphs, five-destination navigation, motion and empty states. Light and dark palettes both resolve through the same tokens and follow the system setting. |

## Ring 1 — Essential Intelligence

| Area | State | Notes |
| --- | --- | --- |
| Core interaction | Shell delivered | Agent surface with thinking state; deterministic on-device responder, no generative model yet |
| Local/cloud models, Model Hub | Not implemented | Requires `ModelHub` contract + model runtimes |
| Memory | Delivered (local) | Create/delete, persisted locally; not yet synced |
| Personalisation | Not implemented | Depends on model + memory ranking |
| Spaces | Delivered (basic) | Create/delete, membership counts, used to group context |
| Folders | Not implemented | Planned on top of Spaces |
| Explorer | Not implemented | Planned |
| Library | Delivered (local) | Searchable memory with Space filters and JSON export/import; not yet a document/asset library |
| Tool execution | Not implemented | Ring 2 dependency |

## Ring 2 — Autonomous Intelligence

Not implemented. Planning, multi-step execution, reusable skills, MCP/UTCP
integration execution, browser/app automation, subagents, scheduling and secure
extensions are all future work. The Appwrite MCP connection used during
development is a build-time tool, not an in-app capability.

## What "delivered" means here

"Delivered" means the feature exists, builds, is covered by JVM tests where
practical, and works offline. It does not mean production-hardened. Device
testing on representative Android 8+/4 GB hardware is still required.
