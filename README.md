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

**v0.1.0 — Ring 0 scaffold.** Early foundation, not a shipped product.

- Android app with an ODL-inspired first screen (Kotlin, Jetpack Compose).
- Appwrite Android SDK wired through a single client module.
- Rust `origin-core` crate with the first shared contracts and tests.
- CI for Android build/unit tests and Rust fmt/clippy/test.

## Repository layout

```text
.
├── app/                     Android application (Kotlin + Compose)
│   └── src/main/java/io/originlabs/originagent/
│       ├── core/            Appwrite config + client (single instance)
│       ├── ui/theme/        Origin Design Language foundation
│       └── MainActivity.kt  First Ring 0 surface
├── core/                    Rust workspace (Ring 0 contracts)
│   └── origin-core/
├── docs/                    Blueprint, architecture, decisions
├── gradle/libs.versions.toml
├── appwrite.config.json     Appwrite CLI project link
└── .github/workflows/ci.yml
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
| Console project | My first project |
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

The four rings, in order:

| Ring | Focus | State |
| --- | --- | --- |
| 0 | Trust, contracts, identity, data, recovery | In progress |
| 1 | Interaction, models, memory, Spaces, Folders, Library | Planned |
| 2 | Planning, skills, MCP/UTCP, automation, extensions | Planned |
| 3 | A2A, SDKs, cross-device continuity, ecosystem | Planned |

Build and validate each ring before later complexity is allowed to compromise
the foundation.

## Contributing

Work lands on `main` through short-lived branches and pull requests; CI must be
green. Read [SECURITY.md](SECURITY.md) before touching identity, permissions,
integrations or update paths.

## License

Proprietary. Copyright (c) 2026 OriginLabs. All rights reserved. See
[LICENSE](LICENSE).
