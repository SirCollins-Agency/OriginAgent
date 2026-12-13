# Ring status

This file is deliberately blunt: it distinguishes what ships from what is
planned, so the product is never described as more complete than it is.

**v0.5.0** adds an Explore-first front door and the runtime foundations for
Rings 1–3. Some foundations are exercised by the interface today; others are
implemented, persisted and unit-tested but not yet surfaced as screens. Both
states are called out below.

## Ring 0 — Trust and Foundation

| Area | State | Notes |
| --- | --- | --- |
| Rust core + contracts | Delivered | `core/origin-core`: rings, access modes, processing locality, device baseline; `fmt`/`clippy`/`tests` in CI |
| Identity | Baseline delivered | Guest Mode by default; email/password membership via the Appwrite Android SDK |
| Permissions | Baseline | Client carries only endpoint + project ID; no server keys in the app |
| Security | Baseline | `SECURITY.md`, local-first default, OAuth-based MCP, no secrets in repo |
| Data architecture | Delivered | Versioned JSON store, Origin-owned model types, export/import, schema `origin-agent/0.5` |
| Recovery | Delivered | JSON export/import through the system file picker; membership sign-out keeps local data |
| Extension boundaries | Contracts + probe | Rules documented in `architecture.md`; MCP/UTCP endpoints are named, owner-recorded and probed |
| Instrumentation | Minimal | Build/test gates in CI; structured telemetry not yet added |
| ODL foundations | Delivered (alpha) | Bundled Inter/Space Grotesk, aurora + glass surfaces, one generated 24dp icon grid, Home → Explore navigation, motion and empty states |

## Ring 1 — Essential Intelligence

| Area | State | Notes |
| --- | --- | --- |
| Core interaction | Shell delivered | Agent surface with thinking state; deterministic on-device responder, no bundled generative model |
| Model Hub | Runtime foundations | `ModelCatalog`, `ModelHubRepository` and a QVAC HTTP adapter (`/v1/models`, `/v1/chat/completions`) with health probe and deterministic fallback; the picker UI lands next |
| QVAC | Adapter delivered | Provider-neutral local inference plane; a configured node is probed, never assumed. See [qvac.md](qvac.md) |
| Memory ranking | Runtime foundations | Explainable lexical ranking with recency and Space affinity (`MemoryRanker`); recall still uses the deterministic responder in the UI |
| Personalisation | Runtime foundations | Profile built from memory, Spaces and conversation (`PersonalizationEngine`); not yet rendered as a distinct screen |
| Spaces | Delivered (basic) | Create/delete, membership counts, used to group context |
| Folders | Runtime + snapshot | `Folder` repository and snapshot fields exist and round-trip; folder management UI is next |
| Explorer | Runtime + snapshot | Folder-aware library browsing model exists; dedicated Explorer screen is next |
| Library | Delivered (memory) | Searchable memory with Space filters and JSON export/import; documents, plans and briefs are modelled but not yet browsable |
| Tool execution | Local skills | Recall, brief, capture, organise, QVAC check and A2A conformance skills are registered with explicit permissions; agent-driven invocation is next |

## Ring 2 — Autonomous Intelligence

Runtime foundations are in place; the watchable execution surface is the next
milestone.

| Area | State | Notes |
| --- | --- | --- |
| Planning | Runtime foundations | `Planner` decomposes a goal into Recall → Frame → Organise → Act → Capture → Verify steps; plans persist with step status. No automatic execution yet |
| Skills | Runtime foundations | `SkillRegistry` names capability, category and permission; no silent invocation |
| Automations | Runtime foundations | Daily, weekly and on-open automations persist with run history and due checks (`AutonomyRepository`) |
| Subagents | Runtime foundations | Researcher, planner, librarian and connector roles are catalogued with scoped descriptions |
| MCP / UTCP | Probe delivered | A real JSON-RPC 2.0 `initialize` probe and a UTCP document GET, with short timeouts and honest results |
| Secure extension boundaries | Baseline | Every endpoint is named, permissioned and owner-recorded; secrets stay local |
| Background execution | Not implemented | Automations do not run while the app is closed; there is no scheduler service yet |

## Ring 3 — Universal Ecosystem

| Area | State | Notes |
| --- | --- | --- |
| A2A agent card | Foundations delivered | `origin-agent/a2a-card/1`: identity, skills, modes, capabilities, provider. Declares a local endpoint; no hosted URL is faked. |
| JSON-RPC envelope | Foundations delivered | `message/send` with a typed text part and routing metadata; serialises and decodes in tests. |
| Pairing | Foundations delivered | Six-digit, grouped, 10-minute token with a SHA-256 fingerprint; a possession factor for a transfer, not a password. |
| Cross-device continuity | Foundations delivered | A self-describing handoff package carries device identity, card and snapshot; the receiver checks the schema and token, then applies the snapshot and registers the sender. |
| Device registry | Foundations delivered | Local list of linked devices with transport, first link and last seen; capped at 12. |
| Agent directory | Runtime foundations | `DirectoryRepository` keeps a local directory of self and linked agents, synced from the current card. |
| Relay profile | Runtime foundations | Bring-your-own relay endpoint with a real reachability probe; disabled and honest when unset. |
| Conformance | Runtime foundations | Card and envelope checks with per-check reasons and a score (`Conformance`), run locally. |
| Distributable SDK | Not implemented | The card/envelope contract is stable enough to build against; packages land with the relay milestone. |
| Hosted relay / live pairing | Not implemented | Needs a hosted service; the card is transport-neutral so a relay can serve it later. |
| Third-party interoperability | Not verified | No external agent has been connected; conformance is structural, not certified. |

### What Ring 3 means in this build

The Nexus exposes the pieces that already work: an agent card, a JSON-RPC
envelope, a transfer token, a checked handoff and a local device registry. The
newer directory, relay probe and conformance checks run in the runtime and are
covered by unit tests; they are not yet a dedicated Nexus tab. Nothing on the
surface claims a hosted relay or a certified peer.

## What "delivered" means here

"Delivered" means the feature exists, builds, is covered by JVM tests where
practical, and works offline. It does not mean production-hardened. Device
testing on representative Android 8+/4 GB hardware is still required.

"Runtime foundations" means the model, persistence and logic exist and are
tested, but the feature may not yet have a dedicated screen or background
execution. It is groundwork, not a promise that the interaction is finished.
