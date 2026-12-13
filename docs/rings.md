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
| ODL foundations | Delivered (alpha) | Original design system: bundled Inter/Space Grotesk, dark aurora + glass surfaces, one generated 24dp Lucide-line icon grid, five-destination navigation, motion and empty states. Light and dark palettes both resolve through the same tokens and follow the system setting. |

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

## Ring 3 — Universal Ecosystem

| Area | State | Notes |
| --- | --- | --- |
| A2A agent card | Foundations delivered | `origin-agent/a2a-card/1`: identity, skills, modes, capabilities, provider. Declares a local endpoint; no hosted URL is faked. |
| JSON-RPC envelope | Foundations delivered | `message/send` with a typed text part and routing metadata; serialises and decodes in tests. |
| Pairing | Foundations delivered | Six-digit, grouped, 10-minute token with a SHA-256 fingerprint; a possession factor for a transfer, not a password. |
| Cross-device continuity | Foundations delivered | A self-describing handoff package carries device identity, card and snapshot; the receiver checks the schema and token, then applies the snapshot and registers the sender. |
| Device registry | Foundations delivered | Local list of linked devices with transport, first link and last seen; capped at 12. |
| Relay / live pairing | Not implemented | Needs a hosted service; the card is transport-neutral so a relay can serve it later. |
| Agent directory | Not implemented | Depends on relay + publishing policy. |
| Distributable SDK | Not implemented | The card/envelope contract is stable enough to build against; packages land with the relay milestone. |
| Third-party interoperability | Not implemented | No external agent has been connected; A2A conformance is structural, not yet certified. |

### What Ring 3 means in this build

Ring 3 was pulled ahead of Ring 2 for one reason: its foundations are
transport-neutral. An agent card, an envelope, a token and a snapshot do not
need planning or tool execution to be useful. The Nexus screen exposes them as
a real, testable surface rather than a roadmap slide.

## What "delivered" means here

"Delivered" means the feature exists, builds, is covered by JVM tests where
practical, and works offline. It does not mean production-hardened. Device
testing on representative Android 8+/4 GB hardware is still required.
