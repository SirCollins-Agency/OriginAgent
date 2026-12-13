# Ring status

This file is deliberately blunt: it distinguishes what ships from what is
planned, so the product is never described as more complete than it is.

**v1.0.0** is the first stable release. It completes the local document
workspace on top of the Explore-first shell: Markdown, plain-text and PDF files
can be brought into a Space or the Library and read on the device. It also
surfaces the intelligence systems that were previously runtime-only: a Model Hub
with live endpoint discovery and Hugging Face search, visible planning and
sub-agents, a tool/skill registry, MCP/UTCP endpoint management and a dynamic
local agent directory. Hosted services remain explicitly not shipped.

## Ring 0 — Trust and Foundation

| Area | State | Notes |
| --- | --- | --- |
| Rust core + contracts | Delivered | `core/origin-core`: rings, access modes, processing locality, device baseline; `fmt`/`clippy`/`tests` in CI |
| Identity | Baseline delivered | Guest Mode by default; email/password membership via the Appwrite Android SDK |
| Permissions | Baseline | Client carries only endpoint + project ID; no server keys in the app |
| Security | Baseline | `SECURITY.md`, local-first default, OAuth-based MCP, no secrets in repo |
| Data architecture | Delivered | Versioned JSON store, Origin-owned model types, export/import, schema `origin-agent/1.0` |
| Recovery | Delivered | JSON export/import through the system file picker; membership sign-out keeps local data |
| Extension boundaries | Contracts + probe | Rules documented in `architecture.md`; MCP/UTCP endpoints are named, owner-recorded and probed |
| Instrumentation | Minimal | Build/test gates in CI; structured telemetry not yet added |
| ODL foundations | Delivered | Bundled Inter/Space Grotesk, aurora + glass surfaces, one generated 24dp icon grid, Home → Explore navigation, motion and empty states |

## Ring 1 — Essential Intelligence

| Area | State | Notes |
| --- | --- | --- |
| Core interaction | Shell delivered | Agent surface with thinking state; deterministic on-device responder, no bundled generative model |
| Model Hub | Delivered | Dedicated Models surface: OpenAI-compatible endpoint presets, live `/v1/models` probe, model selection, Hugging Face GGUF discovery, privacy labels and an always-visible deterministic fallback. Origin bundles no weights |
| QVAC | Adapter delivered | Provider-neutral local inference plane; a configured node is probed, never assumed. See [qvac.md](qvac.md) |
| Memory ranking | Delivered | Explainable lexical ranking with recency and Space affinity (`MemoryRanker`); local model endpoints receive ranked memory context, remote endpoints receive only the prompt |
| Personalisation | Runtime foundations | Profile built from memory, Spaces and conversation (`PersonalizationEngine`); the brief skill renders it, but there is no separate profile screen |
| Spaces | Delivered | Create/delete, membership counts, used to group memory and files |
| Document intake | Delivered | Markdown, plain text and PDF through the system picker; text extracted on device (PDFBox-Android), 40 MB/120k-character guard, truncation stated honestly; scanned PDFs are catalogued but not read |
| Folders | Runtime + Library filters | `Folder` persistence and snapshot fields round-trip; the Library filters by folder and moves a kept item between folders; no dedicated folder-management screen yet |
| Explorer | Library browsing | Folder-aware browsing lives inside the Library; a dedicated Explorer screen is still ahead |
| Library | Delivered | Memory plus Markdown/text/PDF files: segmented Memory · Files, search across title/page text/filename, Space and folder filters, pinned items, detail sheet, delete |
| Tool execution | Delivered | Recall, brief, capture, organise, QVAC check and A2A conformance skills run from the Skills surface with declared permissions; the planner can create and capture locally |

## Ring 2 — Autonomous Intelligence

The Plans, Skills and MCP tabs in the Systems surface make the runtime
watchable: plans are proposed, stepped through and stopped, and no external
action runs without a person confirming it.

| Area | State | Notes |
| --- | --- | --- |
| Planning | Delivered | `Planner` decomposes a goal into Recall → Frame → Organise → Act → Capture → Verify steps. Plans persist with per-step status, run safe steps automatically and pause at the action step for confirmation |
| Sub-agents | Delivered | Researcher, planner, librarian and connector roles are selectable when creating a plan; the chosen role is recorded as the plan source |
| Skills | Delivered | `SkillRegistry` names capability, category and permission; the Skills surface can enable, disable and run each skill by hand with visible output |
| Automations | Runtime foundations | Daily, weekly and on-open automations persist with run history and due checks (`AutonomyRepository`); there is no editor screen yet |
| MCP / UTCP | Delivered | A real JSON-RPC 2.0 `initialize` probe and a UTCP document GET from the MCP tab, with short timeouts, on/off state, removal and honest results |
| Secure extension boundaries | Baseline | Every endpoint is named, permissioned and owner-recorded; secrets stay local |
| Background execution | Not implemented | Automations do not run while the app is closed; there is no scheduler service yet |

## Ring 3 — Universal Ecosystem

| Area | State | Notes |
| --- | --- | --- |
| A2A agent card | Foundations delivered | `origin-agent/a2a-card/1`: identity, skills, modes, capabilities, provider. Declares a local endpoint; no hosted URL is faked. |
| JSON-RPC envelope | Foundations delivered | `message/send` with a typed text part and routing metadata; serialises and decodes in tests. |
| Pairing | Foundations delivered | Six-digit, grouped, 10-minute token with a SHA-256 fingerprint; a possession factor for a transfer, not a password. |
| Cross-device continuity | Foundations delivered | A self-describing handoff package carries device identity, card and snapshot; the receiver checks the schema and token, then applies the snapshot and registers the sender. The snapshot now includes files and folders. |
| Device registry | Foundations delivered | Local list of linked devices with transport, first link and last seen; capped at 12. |
| Agent directory | Delivered | `DirectoryRepository` keeps a local directory of self and linked agents; the Directory tab adds, updates, removes and resyncs entries from the current card |
| Relay profile | Runtime foundations | Bring-your-own relay endpoint with a real reachability probe; disabled and honest when unset. |
| Conformance | Runtime foundations | Card and envelope checks with per-check reasons and a score (`Conformance`), run locally. |
| Distributable SDK | Not implemented | The card/envelope contract is stable enough to build against; packages land with the relay milestone. |
| Hosted relay / live pairing | Not implemented | Needs a hosted service; the card is transport-neutral so a relay can serve it later. |
| Third-party interoperability | Not verified | No external agent has been connected; conformance is structural, not certified. |

### What Ring 3 means in this build

The Nexus exposes the ecosystem pieces that already work: an agent card, a
JSON-RPC envelope, a transfer token, a checked handoff and a local device
registry. The directory and MCP/UTCP management now live as working tabs in the
Systems surface, backed by persisted state and unit tests. Nothing on the
surface claims a hosted relay or a certified peer.

## What "delivered" means here

"Delivered" means the feature exists, builds, is covered by JVM tests where
practical, and works offline. It does not mean store-certified. The app targets
**Android 8.0 (API 26)+** with a **4 GB RAM** reference device; large heap is
enabled for the documented PDF limit, and a network security config permits the
cleartext HTTP that local inference runtimes serve. Device testing on
representative Android 8+ hardware is still required. Release APKs are signed
with Origin's protected keystore when it is configured; debug builds keep the
Android debug key.

"Runtime foundations" means the model, persistence and logic exist and are
tested, but the feature may not yet have a dedicated screen or background
execution. It is groundwork, not a promise that the interaction is finished.

See [roadmap.md](roadmap.md) for the sequenced next milestones.
