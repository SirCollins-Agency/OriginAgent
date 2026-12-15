# Origin Agent

> **One Agent. An Evolving Intelligence Ecosystem.**

Origin Agent is the universal personal agent pioneered by **OriginLabs** within
the **OneOrigin** ecosystem: a unified intelligence and execution environment
that brings models, tools, knowledge and services into one coherent, adaptive,
human-centred experience.

This repository is the product's canonical home. It is governed by the
**preferred and definitive** [Blueprint v0.2.0](docs/blueprint-v0.2.0.md), the
updated and consolidated statement of product and architecture direction. Its
Ring 0 foundation is Android-first, Rust-first where it matters, local-first by
policy, and Appwrite-backed for cloud services behind an Origin-owned adapter.

## Status

**v1.2.0 — a calmer, more premium universal home, with real local/endpoint intelligence underneath.**

- **A new first moment.** A darker, quieter home with one clear door: **Explore Origin**. The existing Origin palette stays, but the hierarchy is simpler and more intentional — identity, promise, trust signals, then action.
- **A more universal Explore hub.** Agent first, then workspace and intelligence systems, with the local-first/privacy contract stated plainly.
- **Chat that respects your control.** Every message can be copied, edited, reviewed, resent/rerun or deleted inline. Replies render as structured, scannable answers with contextual next steps into Spaces, Library, Automation, Models and Nexus.

**v1.1.0 — real local models, background automation and the hosted network.**

- **One front door.** Home shows exactly one action: **Explore**. Agent,
  Spaces, Nexus, Library, Automation, Personalisation and Explorer live behind
  it, and the dock mirrors that choice (Home · Explore) instead of competing
  with every shortcut.
- **Explore hub.** A featured Agent card followed by the rooms of the workspace,
  with settings and the local-first contract in one place.
- **Bring your own files.** Add **Markdown, plain-text or PDF** files from the
  system picker into the Library or directly into a Space. Text is extracted on
  the device (PDFBox-Android), so files become searchable, portable and usable
  as context without a cloud step. Scanned PDFs are catalogued honestly: they
  need selectable text before Origin can read them.
- **A Library for memory and files.** Switch between **Memory** and **Files**,
  search titles, page text and filenames, filter by Space and folder, pin what
  matters, open a readable detail sheet and move an item between folders.
- **On-device models that really run.** Open **Models** and pull a public
  model straight from its source. A curated set of verified LiteRT-LM
  `.litertlm` and MediaPipe `.task` builds runs from 176 MB to 1.6 GB, and a
  search over the public Hugging Face LiteRT and GGUF catalogues shows the real
  files a repository publishes, with size, quantisation and a recommended fit
  for the phone. Downloads resume after interruption, are checked against the
  published SHA-256 and installed in app-private storage. `.litertlm` runs
  through LiteRT-LM, `.task` through MediaPipe, and `.gguf` through the bundled
  QVAC preview runtime on Android 9+ 64-bit ARM devices; Android 8 and 32-bit
  phones keep the first two paths. A selected model answers on the phone with
  ranked memory and the stated personalisation block; the prompt and memory
  never leave the device. A custom URL can be added with a checksum. Origin
  bundles no model weights in the APK.
- **Model Hub, live and usable.** The same screen can connect any
  OpenAI-compatible runtime (QVAC, Ollama, LM Studio, llama.cpp, OpenRouter,
  Groq, Together, Mistral, DeepSeek, OpenAI), probe its real `/v1/models` list,
  pick a served model and chat. Search the public Hugging Face LiteRT and GGUF
  catalogues, inspect the real file list and pull the file that fits. If
  nothing answers, the deterministic responder keeps the Agent working and
  names the fallback.
- **Personalisation you state yourself.** Display name, pronouns, tone, response
  length, context and boundaries are edited on a dedicated screen, stored
  on-device and added to every prompt. Nothing is inferred silently and clearing
  the profile returns Origin to neutral instructions.
- **An Explorer for the workspace.** Create, rename and delete folders, filter
  by folder or Unfiled, and move any Library item. Deleting a folder never
  deletes its contents.
- **Automation that keeps happening.** A dedicated Automation screen creates,
  edits, pauses and deletes automations. Enabled daily/weekly jobs are scheduled
  as unique WorkManager work, survive process death and reboot, write a real
  brief to the Library, update run history and notify when notification
  permission is granted. On-open automations run on demand.
- **A hosted public directory.** Publish this device's agent card to a real
  Appwrite collection, browse the newest public listings, save a peer locally or
  remove your own listing. The directory is public by design; it does not
  publish local content.
- **Live pairing.** A ten-minute relay carries an AES-GCM encrypted handoff
  between two online devices. The service stores only a SHA-256 hash of the
  code, so it cannot read the code or the payload. The receiving device applies
  the handoff and closes the session.
- **Plans and sub-agents.** Write a goal, optionally choose a specialist role
  (researcher, planner, librarian, connector) and get a visible plan with
  Recall → Frame → Organise → Act → Capture → Verify steps. Safe steps run with
  live status, results persist, and anything external pauses for confirmation.
- **Tools and skills.** A real registry with declared read/write/network
  permissions. Enable or disable a skill, run it by hand and read its output.
- **MCP and UTCP.** Add an endpoint, probe it with a real JSON-RPC 2.0
  `initialize` request or a UTCP manual fetch, switch it on or off and remove it.
  Secrets stay on the device.
- **A dynamic directory.** A local structured list of agents with transport and
  skills, plus the hosted public directory above and the self entry rebuilt from
  the live agent card.
- **Membership identity.** Email/password sign-in and sign-up through the
  Appwrite Android SDK (`IdentityRepository`), with sign-out, from the settings
  sheet.
- **Local interaction shell.** A deterministic on-device responder
  (`OriginEngine`) that honestly reports when it is not a generative model and
  why it was used.
- **Essential intelligence runtime.** Explainable memory ranking, personalisation
  profiles, folder and library-item models, and a versioned `origin-agent/1.0`
  snapshot that carries them.
- **Autonomous intelligence runtime.** A planner with visible steps, a skill
  registry with explicit permissions, persisted automations with background
  execution, and subagent roles.
- **Ecosystem runtime.** A real hosted public directory and encrypted live relay
  on top of the local directory, MCP/UTCP probes, a bring-your-own relay profile
  and structural conformance checks.
- **Ring 3 foundations (real, not staged).** An A2A-shaped agent card, a
  JSON-RPC 2.0 `message/send` envelope, a short-lived pairing token, a local
  device registry, and a schema- and token-checked cross-device handoff package
  that carries files, folders, plans and directory entries.
- **Data portability.** Export and import one JSON snapshot containing memory,
  files, folders, Spaces, conversations, plans and directory entries; the same
  snapshot powers Ring 3 handoff.
- **Rust `origin-core`.** Rings, access modes, processing locality and device
  baseline contracts, with tests.
- **CI.** Android build/unit tests and Rust fmt/clippy/test.

The hosted directory and live pairing are real services, but they are not
offline features: they need a connection and say so when unavailable. On-device
inference builds and is unit-tested, but has not yet been run on physical
Android hardware in this environment. A Play Store listing is still not shipped.
See [docs/rings.md](docs/rings.md) for the honest state and
[docs/roadmap.md](docs/roadmap.md) for the remaining gaps.

## Download

Latest public Android build: **[Download page](https://sircollins-agency.github.io/OriginAgent-Downloads/)** ·
**[GitHub Releases](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/latest)**

- Direct APK: [`origin-agent-v1.1.0.apk`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v1.1.0/origin-agent-v1.1.0.apk)
  (SHA-256 published in `SHA256SUMS.txt`)
- Package: `io.originlabs.originagent`
- Minimum: **Android 8.0 (API 26)**, reference hardware **4 GB RAM or more**.
  Large heap is enabled so PDF text extraction at the documented 40 MB limit
  stays realistic; Compose and PDFBox both support API 26.
- **GGUF support is Android 9+ on 64-bit ARM** because the bundled QVAC preview
  runtime publishes arm64 native code for API 29 and newer. Android 8 and
  32-bit phones install and run the same APK, but LiteRT-LM `.litertlm` and
  MediaPipe `.task` models are their on-device path; the Models screen says so
  before a GGUF download starts. No other feature is gated by this.
- **The APK is larger than 1.0.0** because it carries QVAC's arm64 native
  runtime. Native code is stored compressed in the APK; the installer expands
  it to roughly 120 MB of app storage on top of the download. Android 8 devices
  still receive it and simply never load it.
- Verify the download with
  [`SHA256SUMS.txt`](https://github.com/SirCollins-Agency/OriginAgent-Downloads/releases/download/v1.1.0/SHA256SUMS.txt);
  the landing page and GitHub Releases serve the same binary.
- This build is **130,067,731 bytes** with SHA-256
  `76c8c52d7beab181bf768dff28e1bd32fd57b63aeb697126cd6a8ed947b415d7`.
- The same checksum file is mirrored in Appwrite Storage:
  [`SHA256SUMS-v1.1.0.txt`](https://fra.cloud.appwrite.io/v1/storage/buckets/downloads/files/sha256sums-v1.1.0/download?project=6b1d1bf60017dd0ef7d7).
- The `v1.1.0` tag is built and published by the tag-triggered release workflow.
  The Appwrite `downloads` bucket keeps 1.0.0 and earlier builds and the 1.1.0
  checksums; its free-plan limit is 50 MB per file, so the larger 1.1.0 APK is
  served from GitHub Releases only.
- Direct builds are signed with Origin's protected release keystore in CI (the
  key is restored from an encrypted GitHub Actions secret). Debug builds keep
  the debug key. The 0.5.0 APK used the debug key, so upgrading from it needs a
  workspace export and a fresh install.
- Version 1.1.0 (`versionCode` 8) upgrades 1.0.0 in place: the workspace schema
  is unchanged (`origin-agent/1.0`) and local data is kept.
- Google Play distribution still needs a Play Console listing and review; that
  is a store process, not a build gap.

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
│       │   ├── screens/     Home, Explore, Agent, Spaces, Nexus, Library, Systems (models, plans, skills, MCP, directory)
│       │   ├── components/  ODL components (sigil, glass, nav)
│       │   ├── icons/       Generated Origin icon set (24dp grid)
│       │   └── theme/       Origin Design Language tokens
│       └── MainActivity.kt  Entry point
├── core/                    Rust workspace (Ring 0 contracts)
│   └── origin-core/
├── third_party/qvac-maven/   QVAC preview SDK, fetched by scripts/fetch-qvac.sh (gitignored)
├── docs/                    Blueprint, roadmap, architecture, Ring 3, ring status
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
./gradlew assembleRelease        # signed APK (release keystore, else debug key)
./gradlew testDebugUnitTest      # JVM unit tests
cargo test --manifest-path core/Cargo.toml
```

The Android baseline is **Android 8.0 (API 26)** with a **4 GB RAM** reference
device. That is a floor, not a promise of optimized performance; real-device
testing decides what each device can support.

The first Gradle sync downloads QVAC's published Maven archive
(`scripts/fetch-qvac.sh`) into `third_party/qvac-maven`, checks it against
Tether's published SHA-256 and unpacks it. That tree is gitignored, so a build
needs network access once; later builds reuse it.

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

- [Blueprint v0.2.0](docs/blueprint-v0.2.0.md) — **preferred and superior blueprint**; the definitive, authoritative vision, experience, architecture and technical direction. It governs where other documents differ.
- [Blueprint v0.1.0](docs/blueprint-v0.1.0.md) — legacy foundational edition, fully superseded by v0.2.0; retained for historical reference only.
- [Roadmap](docs/roadmap.md) — sequenced milestones with acceptance criteria.
- [Ring status](docs/rings.md) — what ships, what is groundwork, what is not built.
- [Architecture](docs/architecture.md) — module boundaries and backend rules.
- [QVAC](docs/qvac.md) — local inference plane, fallbacks and model catalogue.
- [Ring 3](docs/ring3.md) — agent card, envelope, pairing and handoff contracts.

The four rings, in order:

| Ring | Focus | State |
| --- | --- | --- |
| 0 | Trust, contracts, identity, data, recovery | Baseline delivered |
| 1 | Interaction, models, memory, Spaces, Files, Library | Delivered: shell, documents, on-device model downloads and inference, endpoint Model Hub, memory ranking, Personalisation, Explorer |
| 2 | Planning, skills, MCP/UTCP, automation, extensions | Delivered: plans, sub-agents, skills, MCP/UTCP, automation editor and WorkManager background execution |
| 3 | A2A, SDKs, cross-device continuity, ecosystem | Delivered: card, envelope, token, handoff, local and hosted directory, encrypted live pairing, conformance; not shipped: SDK package, certified third-party interoperability |

Build and validate each ring before later complexity is allowed to compromise
the foundation.

## Contributing

Work lands on `main` through short-lived branches and pull requests; CI must be
green. Read [SECURITY.md](SECURITY.md) before touching identity, permissions,
integrations or update paths.

## License

Proprietary. Copyright (c) 2026 OriginLabs. All rights reserved. See
[LICENSE](LICENSE).
