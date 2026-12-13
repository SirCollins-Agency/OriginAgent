# Origin Agent

> **One Agent. An Evolving Intelligence Ecosystem.**

Origin Agent is the universal personal agent pioneered by **OriginLabs** within
the **OneOrigin** ecosystem: a unified intelligence and execution environment
that brings models, tools, knowledge and services into one coherent, adaptive,
human-centred experience.

This repository is the product's canonical home. It opens with the Ring 0
foundation described in [Blueprint v0.1.0](docs/blueprint-v0.1.0.md):
Android-first, Rust-first where it matters, local-first by policy, and
Appwrite-backed for cloud services behind an Origin-owned adapter.

## Status

**v0.5.0 — Explore-first navigation and Rings 1–3 runtime foundations.** An
early, local-first alpha.

- **One front door.** Home now shows exactly one action: **Explore**. Agent,
  Spaces, Nexus and Library live behind it, and the dock mirrors that choice
  (Home · Explore) instead of competing with five shortcuts.
- **Explore hub.** A featured Agent card followed by the three rooms of the
  workspace, with settings and the local-first contract in one place.
- **Origin Design Language 2.0.** A near-black aurora canvas, layered glass
  surfaces, bundled Inter/Space Grotesk type, and a single 24dp line-icon grid
  used across every surface. The custom Canvas sigil is the only drawn mark;
  everything else is a quiet, consistent line icon.
- **Guest Mode by default.** Agent, Spaces, Nexus and Library work with no
  account and no network; data stays on the device.
- **Membership identity.** Email/password sign-in and sign-up through the
  Appwrite Android SDK (`IdentityRepository`), with sign-out, from the settings
  sheet.
- **Local interaction shell.** A deterministic on-device responder
  (`OriginEngine`) that honestly reports it is not a generative model yet.
- **Model Hub + QVAC adapter.** A provider-neutral local inference plane
  (`QvacClient`, `ModelCatalog`, `ModelHubRepository`) speaks the
  OpenAI-compatible HTTP shape, probes health honestly and falls back to the
  deterministic floor. No model is bundled. See [qvac.md](docs/qvac.md).
- **Essential intelligence runtime.** Explainable memory ranking,
  personalisation profiles, folder and library-item models, and a versioned
  `origin-agent/0.5` snapshot that carries them.
- **Autonomous intelligence runtime.** A planner with visible steps, a skill
  registry with explicit permissions, persisted automations and subagent roles.
- **Ecosystem runtime.** An MCP/UTCP endpoint registry with a real JSON-RPC 2.0
  probe, a local agent directory, a bring-your-own relay profile and structural
  conformance checks, alongside the existing Ring 3 card/envelope/token/handoff.
- **Memory, Spaces and Library.** Keep context with `remember <text>` or from a
  Space; search, filter and delete it in the Library.
- **Ring 3 foundations (real, not staged).** An A2A-shaped agent card, a
  JSON-RPC 2.0 `message/send` envelope, a short-lived pairing token, a local
  device registry, and a schema- and token-checked cross-device handoff package.
  There is no relay or hosted directory yet; the card declares a local endpoint
  rather than pretending to be reachable.
- **Data portability.** Export and import a JSON backup through the system file
  picker; the same versioned snapshot powers Ring 3 handoff.
- **Rust `origin-core`.** Rings, access modes, processing locality and device
  baseline contracts, with tests.
- **CI.** Android build/unit tests and Rust fmt/clippy/test.

The Explore-first interface is finished. Several newer runtime foundations are
implemented and unit-tested but do not yet have dedicated screens. See
[docs/rings.md](docs/rings.md) for the precise split between delivered,
runtime-foundation and not-implemented work.

## Download

Latest public Android build: **[Download page](https://sircollins-agency.github.io/OriginAgent-Downloads/)** ·
**[GitHub Releases](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/latest)** ·
**[Appwrite mirror](https://fra.cloud.appwrite.io/v1/storage/buckets/downloads/files/origin-agent-v0.5.0/download?project=6b1d1bf60017dd0ef7d7)**

- Direct APK: [`origin-agent-v0.5.0.apk`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v0.5.0/origin-agent-v0.5.0.apk)
  (13.6 MB; the SHA-256 is published in `SHA256SUMS.txt`)
- Package: `io.originlabs.originagent`
- Minimum: Android 8.0 (API 26)
- All channels serve the same binary; verify with
  [`SHA256SUMS.txt`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v0.5.0/SHA256SUMS.txt).
- Alpha builds are signed with the Android debug key so they install directly.
  Store distribution will use a protected release keystore.

Public downloads live in
[SirCollins-Agency/OriginAgent-Downloads](https://github.com/SirCollins-Agency/OriginAgent-Downloads);
the source stays in this private repository.

## Repository layout

```text
.
├── app/                     Android application (Kotlin + Compose)
│   └── src/main/java/io/originlabs/originagent/
│       ├── core/            Store, intelligence, autonomy, workspace, Ring 3, Appwrite seam
│       ├── ui/              OriginApp shell
│       │   ├── screens/     Home, Explore, Agent, Spaces, Nexus, Library
│       │   ├── components/  ODL components (sigil, glass, nav)
│       │   ├── icons/       Generated Origin icon set (24dp grid)
│       │   └── theme/       Origin Design Language tokens
│       └── MainActivity.kt  Entry point
├── core/                    Rust workspace (Ring 0 contracts)
│   └── origin-core/
├── docs/                    Blueprint, architecture, Ring 3, ring status
├── gradle/libs.versions.toml
├── appwrite.config.json     Appwrite CLI project link
└── .github/workflows/       CI + tag-triggered releases
```

## Build

Prerequisites: **JDK 21**, **Android SDK Platform 37**, **Build Tools 37.0.0**.
Point the build at your SDK (this file is gitignored):

```properties
# local.properties
sdk.dir=/path/to/android-sdk
```

```bash
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease        # signed alpha APK (debug keystore)
./gradlew testDebugUnitTest      # JVM unit tests
cargo test --manifest-path core/Cargo.toml
```

The Android baseline is **Android 8.0 (API 26)** with a **4 GB RAM** reference
device. That is a floor, not a promise of optimized performance; real-device
testing decides what each device can support.

## Appwrite

The project is linked to Appwrite Cloud through
[`appwrite.config.json`](appwrite.config.json) and the client module in
`app/src/main/java/io/originlabs/originagent/core/`.

| Setting | Value |
| --- | --- |
| Console project | OriginAgent-Backend |
| Project ID | `6b1d1bf60017dd0ef7d7` |
| Endpoint | `https://fra.cloud.appwrite.io/v1` |
| SDK | `io.appwrite:sdk-for-android:32.0.0` (client) |
| CLI | `appwrite-cli` 29.0.0 |

Client code carries **only** the public endpoint and project ID. Server API
keys never enter the app, the repository, or client builds; server-side code
reads them from the environment. Guest Mode and local intelligence must keep
working without Appwrite.

### Appwrite MCP

The hosted MCP server (`https://mcp.appwrite.io`, OAuth) is configured in the
OpenCode global config at `~/.config/opencode/opencode.json`:

```json
{
  "$schema": "https://opencode.ai/config.json",
  "mcp": {
    "appwrite": {
      "type": "remote",
      "enabled": true,
      "url": "https://mcp.appwrite.io"
    }
  }
}
```

Authenticate once per machine: open the Appwrite console authorization link
issued by `opencode mcp auth appwrite` (or `/mcps` → **appwrite**), sign in, and
approve. Credentials are stored as an OAuth token; no API key is used.

Config changes apply live. Once connected, verify with `appwrite_get_context`
(the Appwrite tools appear automatically in the agent session).

## Appwrite SDK licensing

The official Appwrite Android SDK is GPL-3.0. Review
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) before choosing a distribution
license or shipping to a store.

## Blueprint and direction

- [Blueprint v0.1.0](docs/blueprint-v0.1.0.md) — vision, experience and technical direction.
- [Architecture](docs/architecture.md) — module boundaries and backend rules.
- [QVAC](docs/qvac.md) — local inference plane, fallbacks and model catalogue.
- [Ring 3](docs/ring3.md) — agent card, envelope, pairing and handoff contracts.

The four rings, in order:

| Ring | Focus | State |
| --- | --- | --- |
| 0 | Trust, contracts, identity, data, recovery | Baseline delivered |
| 1 | Interaction, models, memory, Spaces, Folders, Library | Interaction shell + intelligence runtime foundations |
| 2 | Planning, skills, MCP/UTCP, automation, extensions | Runtime foundations (planner, skills, automations, probes) |
| 3 | A2A, SDKs, cross-device continuity, ecosystem | Foundations + ecosystem runtime (directory, relay probe, conformance) |

Build and validate each ring before later complexity is allowed to compromise
the foundation.

## Contributing

Work lands on `main` through short-lived branches and pull requests; CI must be
green. Read [SECURITY.md](SECURITY.md) before touching identity, permissions,
integrations or update paths.

## License

Proprietary. Copyright (c) 2026 OriginLabs. All rights reserved. See
[LICENSE](LICENSE).
