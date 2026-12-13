# Architecture

Ring 0 keeps the foundation small, explicit and replaceable. This document
records the boundaries that later rings must not quietly break.

## Surfaces

| Surface | Technology | Directory |
| --- | --- | --- |
| Android app | Kotlin, Jetpack Compose, AGP 9 built-in Kotlin | `app/` |
| Origin Core | Rust, dependency-free | `core/origin-core/` |

Android is the first-class experience. iOS, desktop (Tauri) and web surfaces are
future adapters over the same contracts, not forks of the product.

## Boundaries

1. **App ↔ Core.** Rust owns foundational contracts (identity, permissions,
   data rules, device capability). Kotlin consumes them; it does not invent a
   competing source of truth.
2. **App ↔ Backend.** Appwrite is reached through `io.originlabs.originagent.core`
   (`Appwrite` + `AppwriteConfig` for transport, `IdentityRepository` for
   membership auth). Nothing in the UI talks to Appwrite directly, so the
   provider can be replaced behind the same seam.
3. **Client ↔ Server.** Client builds carry the endpoint and project ID only.
   Privileged credentials and entitlements live server-side and are enforced
   server-side.
4. **Local ↔ Cloud.** Local-first work must not depend on Appwrite. Guest Mode
   is useful without registration. Any cloud processing is explicit,
   permissioned and visibly indicated.
5. **Agent ↔ Tools.** Every MCP/UTCP/A2A integration passes through Origin's
   authorization, audit and sandbox rules. No integration bypasses them.
6. **App ↔ Ecosystem.** Ring 3 contracts live in `core/Ring3.kt` and are
   transport-neutral: an agent card, a JSON-RPC envelope, pairing tokens and a
   handoff package. `EcosystemRepository` persists only device identity and
   linkage locally, separate from user content, so a relay can be added behind
   the same seam without changing the UI.
7. **Runtime layers.** `Intelligence.kt` owns the Model Hub, the QVAC adapter
   and memory ranking; `Autonomy.kt` owns planning, skills, automations and
   subagents; `Workspace.kt` owns folders and library items; `Connect.kt` owns
   MCP/UTCP registration and probing; `EcosystemExt.kt` owns the directory,
   relay profile and conformance checks. The UI state holder composes these
   repositories; none of them talks to another's storage.

## Appwrite usage (candidate backend)

Appwrite is an evaluated backend for auth, databases, storage, functions,
realtime and messaging. It is **not** a constitutional or architectural
dependency:

- Keep an Origin-owned backend adapter (this repository starts with the client
  seam; a server adapter lands in Ring 1).
- Never embed server API keys in the app.
- Preserve data export, migration and backend replacement.
- Enforce membership entitlements server-side; membership, Royal recognition,
  app access and subscriptions remain distinct concepts.

## Data and secrets

- Local data: a versioned JSON snapshot in `OriginStore`, defined once by
  `SnapshotCodec` and shared by backup/restore and Ring 3 handoff. User-owned
  and portable. Encrypted SQLite is the next data milestone.
- Secrets: environment variables on the server; `.env` files are gitignored.
- The repository must never contain API keys, keystores or personal data.

## Quality gates

- Android: build + JVM unit tests, CI green.
- Rust: `fmt --check`, `clippy -D warnings`, `test`.
- Device testing: low-, mid- and high-end Android devices, starting from the
  API 26 / 4 GB baseline.

## ADR process

Consequential decisions get a short record in `docs/decisions/` using
`NNNN-title.md` with Context, Decision, Consequences. One decision per file.
