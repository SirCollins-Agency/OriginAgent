# Ring status

This file is deliberately blunt: it distinguishes what ships from what is
planned, so the product is never described as more complete than it is.

**v1.1.0** is the current stable release. It keeps the local document workspace
from v1.0.0 and turns the remaining runtime-only pieces into working surfaces:
real on-device model download and inference, a personalisation screen, a folder
Explorer, automation that runs in the background through WorkManager, a hosted
public directory and an encrypted live pairing relay. The hosted pieces are real
Appwrite services; they require a connection, and the app says so when they are
unavailable. There is still no bundled model weight inside the APK and no Play
Store listing.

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
| Core interaction | Delivered | Agent surface with thinking state. A selected on-device model answers first; otherwise a configured endpoint; otherwise the deterministic responder, with the active route and fallback reason shown. No weights are bundled in the APK |
| Model Hub | Delivered | Dedicated Models surface with three real paths. **On this device:** a curated catalogue of six public models plus search across the public LiteRT and GGUF catalogues, resumable download from the model's own source, SHA-256 verification before install, a custom `.task`/`.litertlm`/`.gguf` URL importer, and local inference through LiteRT-LM, MediaPipe `LlmInference` or the bundled QVAC runtime. **Endpoint:** OpenAI-compatible presets, live `/v1/models` probe and model selection |
| QVAC | Runtime + adapter delivered | QVAC preview SDK `0.26.0` is fetched at build time and runs `.gguf` files in its own worker process on Android 9+ arm64; a configured QVAC endpoint is still probed, never assumed. See [qvac.md](qvac.md) |
| Memory ranking | Delivered | Explainable lexical ranking with recency and Space affinity (`MemoryRanker`); local model endpoints receive ranked memory context, remote endpoints receive only the prompt |
| Personalisation | Delivered | A dedicated screen where a person states display name, pronouns, tone, response length, context and boundaries. The block is stored on-device and added to every prompt; nothing is inferred silently, and it can be cleared |
| Spaces | Delivered | Create/delete, membership counts, used to group memory and files |
| Document intake | Delivered | Markdown, plain text and PDF through the system picker; text extracted on device (PDFBox-Android), 40 MB/120k-character guard, truncation stated honestly; scanned PDFs are catalogued but not read |
| Folders | Delivered | `Folder` persistence and snapshot fields round-trip; create, rename, delete and move an item between folders. Deleting a folder leaves its items unfiled |
| Explorer | Delivered | A dedicated surface for folders and their contents: create, rename, delete, filter by folder or Unfiled, and move any item. Spaces remain a separate concept |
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
| Automations | Delivered | A dedicated Automation screen creates, edits, pauses and deletes automations. Each run composes a brief from the instruction, ranked memory and Spaces, writes it to the Library, updates run history and notifies when notifications are allowed |
| Background execution | Delivered | Enabled daily/weekly automations are scheduled as unique WorkManager work, so they survive process death and reboot. Android may defer work to protect the battery; a run still records a Library brief when it happens. On-open automations run on demand. No external action runs in the background |
| MCP / UTCP | Delivered | A real JSON-RPC 2.0 `initialize` probe and a UTCP document GET from the MCP tab, with short timeouts, on/off state, removal and honest results |
| Secure extension boundaries | Baseline | Every endpoint is named, permissioned and owner-recorded; secrets stay local |

## Ring 3 — Universal Ecosystem

| Area | State | Notes |
| --- | --- | --- |
| A2A agent card | Foundations delivered | `origin-agent/a2a-card/1`: identity, skills, modes, capabilities, provider. Declares a local endpoint; no hosted URL is faked. |
| JSON-RPC envelope | Foundations delivered | `message/send` with a typed text part and routing metadata; serialises and decodes in tests. |
| Pairing | Foundations delivered | Six-digit, grouped, 10-minute token with a SHA-256 fingerprint; a possession factor for a transfer, not a password. |
| Cross-device continuity | Foundations delivered | A self-describing handoff package carries device identity, card and snapshot; the receiver checks the schema and token, then applies the snapshot and registers the sender. The snapshot now includes files and folders. |
| Device registry | Foundations delivered | Local list of linked devices with transport, first link and last seen; capped at 12. |
| Agent directory | Delivered | `DirectoryRepository` keeps a local directory of self and linked agents; the Directory tab adds, updates, removes and resyncs entries from the current card. A hosted public directory can be published to, listed and saved locally |
| Hosted public directory | Delivered | `origin_network/agents` in Appwrite: publish an endpoint, list public agents, save one locally or remove your own. Readable by anyone with the app, writable only by the session that created the document. Requires a connection |
| Relay profile | Runtime foundations | Bring-your-own relay endpoint with a real reachability probe; disabled and honest when unset. |
| Conformance | Runtime foundations | Card and envelope checks with per-check reasons and a score (`Conformance`), run locally. |
| Hosted relay / live pairing | Delivered | `origin_network/pairing_sessions` + `pairing_replies`: a ten-minute session, a SHA-256 of the code stored instead of the code, and an AES-GCM encrypted handoff payload. The host applies the handoff and closes the session. Requires a connection on both devices |
| Distributable SDK | Not implemented | The card/envelope contract is stable enough to build against; a published package is still ahead. |
| Third-party interoperability | Not verified | No external agent has been connected; conformance is structural, not certified. |

### What Ring 3 means in this build

The Nexus exposes the ecosystem pieces that already work: an agent card, a
JSON-RPC envelope, a transfer token, a checked handoff and a local device
registry. The directory tab now combines a local list with the hosted public
directory, and the live pairing card performs a real encrypted handoff through
Appwrite when both devices are online. MCP/UTCP management remains a working
tab. Nothing claims a certified peer or a delivered message: the relay applies a
handoff only after the receiving device decrypts and accepts it, and every
failure is shown as a failure.

The hosted services are real but deliberately small: they use Appwrite's
anonymous sessions, so no account is required for local features and no Origin
API key ships in the app. The complete Appwrite configuration is in
[`appwrite.config.json`](../appwrite.config.json). Local content is never
uploaded by the directory or relay; only a handoff that a person explicitly
sends crosses the network, encrypted with the pairing code.

## What "delivered" means here

"Delivered" means the feature exists, builds, is covered by JVM tests where
practical, and works offline where it is local. Hosted features are also real
services, but they are explicitly marked as requiring a connection. It does not
mean store-certified. The app targets **Android 8.0 (API 26)+** with a
**4 GB RAM** reference device; large heap is enabled for the documented PDF
limit, and a network security config permits the cleartext HTTP that local
inference runtimes serve. Device testing on representative Android 8+ hardware
is still required: this environment has no emulator or physical device, so
on-device inference and MediaPipe backend compatibility are verified by build
and unit tests, not by a hardware run. Release APKs are signed with Origin's
protected keystore when it is configured; debug builds keep the Android debug
key.

"Runtime foundations" means the model, persistence and logic exist and are
tested, but the feature may not yet have a dedicated screen or background
execution. It is groundwork, not a promise that the interaction is finished.

WorkManager obeys the platform's battery rules. A scheduled automation may run
later than its nominal cadence on an aggressive OEM build, and a task-killed app
will resume its schedule when WorkManager next runs. The Library brief is the
record of what actually happened; a notification is not.

See [roadmap.md](roadmap.md) for the sequenced next milestones.
