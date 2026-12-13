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

**v0.3.0 — Ring 0 baseline + Ring 1 shell, redesigned.** An early, local-first alpha.

- **Origin Design Language surface.** Dark aurora canvas, glass surfaces,
  bundled Inter/Space Grotesk type, and custom Canvas sigil and navigation
  glyphs — an original interface, not a stock template.
- **Five destinations.** Home, Agent, Spaces, Discovery and Library, with animated
  transitions and a floating glass nav bar.
- **Guest Mode by default.** Agent, Spaces and Library work with no account and
  no network; data stays on the device.
- **Membership identity.** Email/password sign-in and sign-up through the
  Appwrite Android SDK (`IdentityRepository`), with sign-out, from the settings
  sheet.
- **Local interaction shell.** A deterministic on-device responder
  (`OriginEngine`) that honestly reports it is not a generative model yet.
- **Memory, Spaces and Library.** Keep context with `remember <text>` or from a
  Space; search, filter and delete it in the Library.
- **Data portability.** Export and import a JSON backup through the system file
  picker.
- **Rust `origin-core`.** Rings, access modes, processing locality and device
  baseline contracts, with tests.
- **CI.** Android build/unit tests and Rust fmt/clippy/test.

Planning, cloud models, MCP/UTCP, automation and the rest of Rings 1–2 are **not**
implemented. See [docs/rings.md](docs/rings.md) for the honest breakdown.

## Download

Latest Android build: **[Download page](https://sircollins-agency.github.io/OriginAgent-Downloads/)** ·
**[GitHub Releases](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/latest)** ·
**[Appwrite mirror](https://fra.cloud.appwrite.io/v1/storage/buckets/downloads/files/origin-agent-v0.3.0/download?project=6b1d1bf60017dd0ef7d7)**

- Direct APK: [`origin-agent-v0.3.0.apk`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v0.3.0/origin-agent-v0.3.0.apk)
  (12.9 MB, SHA-256 `f3b1f720418d4420e3cd2f5d216ff1b42ee6569ae0698f63036bad4fa5af6366`)
- Package: `io.originlabs.originagent`
- Minimum: Android 8.0 (API 26)
- All channels serve the same binary; verify with
  [`SHA256SUMS.txt`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v0.3.0/SHA256SUMS.txt).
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
│       ├── core/            Store, identity, engine, Appwrite seam
│       ├── ui/              OriginApp shell
│       │   ├── screens/     Home, Agent, Spaces, Discovery, Library
│       │   ├── components/  ODL components (sigil, glass, nav)
│       │   └── theme/       Origin Design Language tokens
│       └── MainActivity.kt  Entry point
├── core/                    Rust workspace (Ring 0 contracts)
│   └── origin-core/
├── docs/                    Blueprint, architecture, ring status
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

The four rings, in order:

| Ring | Focus | State |
| --- | --- | --- |
| 0 | Trust, contracts, identity, data, recovery | Baseline delivered |
| 1 | Interaction, models, memory, Spaces, Folders, Library | Interaction shell + Memory + Spaces |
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
