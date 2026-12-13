# Changelog

All notable changes to Origin Agent are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/), and versions use
[Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-13

The first stable release. Origin Agent is no longer an alpha: the local
workspace is complete enough to use as a daily document and memory surface,
with the Ring 1–3 foundations clearly separated from what is still ahead.

### Added

- **Document intake.** Markdown, plain-text and PDF files can be added from the
  system picker into the Library or directly into a Space. Text is extracted on
  the device with PDFBox-Android; nothing is uploaded and the original file is
  not copied into the app.
- **PDF handling that states its limits.** Selectable text is extracted up to
  120,000 characters and 200 pages; the item records its page count and whether
  the text was truncated. Password-protected, damaged and scanned PDFs get a
  clear message instead of a silent failure.
- **Library Files view.** A Memory · Files switch, search across titles, page
  text and filenames, Space and folder filters, pinned files, a full-text detail
  sheet, move-to-folder and delete.
- **Files in Spaces.** Add a file straight to a Space; the Space card counts
  memory and files together and the detail sheet lists both.
- **Portable files.** The `origin-agent/1.0` snapshot and the Ring 3 handoff
  package now carry folders, items, document format, page count and truncation
  state. Backup and restore include files.
- **Model Hub surface.** Open **Models** from Explore or the Agent header.
  Endpoint presets cover QVAC, Ollama, LM Studio, llama.cpp and six hosted
  OpenAI-compatible services. **Save & probe** calls the real `/v1/models` list,
  served models become selectable, and the active route is labelled local or
  remote. Prompts go to the chosen model; a visible fallback returns to Origin
  local with the reason.
- **Hugging Face discovery.** Search the public GGUF catalogue, see downloads,
  likes, gating and the model card link, and target a model id. A result is a
  lead, not an installed model, and the UI says so; no weights are bundled.
- **Plans and sub-agents.** The Plans tab creates a visible plan from a goal,
  optionally through a specialist sub-agent, persists steps and results, runs
  safe steps with live status, pauses at the action step for confirmation, and
  offers stop, reset and delete.
- **Tools and skills.** The Skills tab lists every registered skill with its
  permission, persists enable/disable state, and runs Recall, Brief, Capture,
  Organise, QVAC check and conformance with visible output.
- **MCP and UTCP management.** Add a named endpoint, choose MCP or UTCP, keep an
  optional auth header on the device, probe what actually answers, toggle it and
  remove it.
- **Dynamic local directory.** Add agents with transport and skills, update by
  re-adding, remove them, and resync the self entry from the agent card.
- **Intelligence snapshot fields.** Plans and directory entries now travel in
  the `origin-agent/1.0` snapshot and handoff; the self entry is rebuilt from
  the receiving device instead of being imported.
- **Android 8+ readiness.** `minSdk` is 26, the manifest enables a large heap
  for the documented PDF limit, and a network security config allows the
  cleartext HTTP that local inference runtimes serve, while remote prompts still
  carry no stored memory.
- **Tests** for format detection, Markdown titles, normalisation, truncation,
  document metadata round-trips, endpoint normalisation, local-network
  detection and Hugging Face parsing.

### Changed

- Version `1.0.0` (`versionCode` 7); `AppwriteConfig.APP_VERSION` and the agent
  card report the same version.
- Snapshot schema is now `origin-agent/1.0`; older backups still decode
  leniently because the reader does not require a schema match.
- README, ring status and Nexus copy describe a stable release rather than an
  alpha, and a sequenced [roadmap](docs/roadmap.md) records the next milestones.
- Direct-distribution release builds now use the protected Origin release
  keystore when it is configured locally or restored from CI secrets, and fall
  back to the debug key only when no keystore is present. The 0.5.0 APK was
  debug-signed, so moving to 1.0.0 requires exporting the workspace and
  installing fresh.

### Security

- Document text is read and stored locally; no file content, title or filename
  is sent to Appwrite or any model endpoint.
- Imported files are bounded to 40 MB before reading, and text is capped so a
  large document cannot exhaust the 4 GB reference device.
- Only readable formats are accepted; the picker's broad selection is validated
  by MIME type and extension before any parsing happens.

## [0.5.0] - 2026-12-13

### Added

- **Explore-first front door.** Home now presents exactly one action — Explore —
  and everything else lives behind it. The dock is reduced to Home · Explore.
- **Explore hub.** A featured Agent card, Spaces, Nexus, Library and Settings in
  one deliberate place, with the local-first contract stated plainly.
- **Intelligence runtime.** A provider-neutral Model Hub (`ModelCatalog`,
  `ModelHubRepository`), a QVAC HTTP adapter with a honest health probe and
  deterministic fallback (`QvacClient`, `IntelligenceRouter`), explainable
  memory ranking (`MemoryRanker`), personalisation profiles, and folder/library
  item models (`WorkspaceRepository`).
- **Autonomy runtime.** A goal planner with visible steps (`Planner`), a skill
  registry with explicit permissions, persisted daily/weekly/on-open automations
  (`AutonomyRepository`), subagent roles and the four-ring catalogue.
- **Ecosystem runtime.** An MCP/UTCP server registry with a real JSON-RPC 2.0
  `initialize` probe (`EndpointProbe`), a local agent directory, a
  bring-your-own relay profile with a reachability probe, and structural
  conformance checks with a score.
- **Snapshot `origin-agent/0.5`.** Folders, library items, automations and the
  message source survive export/import and handoff.
- **Test coverage** for the new intelligence, autonomy, workspace and ecosystem
  runtimes.

### Changed

- Bottom navigation reduced from five destinations to **Home · Explore**;
  back now steps module → Explore → Home.
- Nexus status copy describes only what ships; the ring roadmap is tracked
  separately and no longer interrupts the ecosystem surface.
- `docs/rings.md` now separates **delivered**, **runtime foundations** and
  **not implemented** states, and `docs/qvac.md` records the inference strategy.
- Version `0.5.0` (`versionCode` 6).

### Fixed

- Home no longer crowds first-run with quick actions, stats, prompts, a Spaces
  carousel and a ring card before a person has chosen to explore.

### Security

- QVAC bearer tokens and endpoint configuration stay in local preferences; no
  secret is written to the repository or bundled in the APK.
- External endpoints are named, permissioned and probed; there is no silent
  cloud routing.

## [0.4.0] - 2026-12-13

### Added

- **Ring 3 foundations.** Transport-neutral ecosystem primitives that ship and
  are covered by JVM tests:
  - an A2A-shaped **agent card** (`origin-agent/a2a-card/1`) with identity,
    skills, modes, capabilities and a declared local endpoint;
  - a **JSON-RPC 2.0** `message/send` envelope with a typed text part;
  - short-lived, grouped **pairing tokens** with a non-reversible fingerprint;
  - a local **device registry** that remembers linked devices and handoff
    counts;
  - a schema- and token-checked **cross-device handoff package** that carries device identity,
    the agent card, the transfer token and a portable snapshot.
- **Nexus destination.** Replaces Discovery with three tabs: Overview
  (delivered vs. ahead), Continuity (device, token, handoff, registry) and
  Developer (agent card, envelope, SDK boundary and honest limits).
- **Shared snapshot codec.** Backup/restore and Ring 3 handoff now use one
  versioned `SnapshotCodec`, so a workspace has exactly one definition.
- **Ring 3 tests.** Agent-card contract, envelope round-trip, token expiry and
  matching, handoff round-trip and foreign-document rejection.

### Changed

- **Premium icon system.** Every icon is now drawn on a single 24dp grid with a
  1.8dp round stroke, generated into `OriginIcons.kt` from Lucide geometry.
  Material icon dependencies and ad-hoc Canvas glyphs are gone from navigation
  and controls; the Origin sigil remains the one drawn brand mark.
- **Whole-surface redesign.** Home, Agent, Spaces, Library and the settings
  sheet were rebuilt on the new design system:scale-on-press surfaces, layered
  glass, segmented controls, code blocks, icon tiles and honest status pills.
- Discovery was renamed to **Nexus** and moved to the middle of the navigation
  bar (`Home · Agent · Spaces · Nexus · Library`).
- Version `0.4.0` (`versionCode` 5).
- Light and dark palettes were refined for contrast and calm.

### Security

- Handoff packages require the declared schema and reject expired tokens; a
  package from the same device is refused rather than re-applied.
- The pairing token is a short-lived possession factor for a transfer, not a
  password, and only a fingerprint is displayed after issuance.

## [0.3.1] - 2026-12-13

### Fixed

- Sign-in and sign-up errors are now shown inside the auth dialog instead of
  being hidden behind the settings sheet; the dialog stays open while busy and
  closes only when membership is established.
- System back on any non-Home destination returns to Home instead of leaving
  the app.

## [0.3.0] - 2026-12-13

### Added

- **Origin Design Language (ODL) surface.** A ground-up interface: dark aurora
  canvas, glass surfaces, custom Canvas sigil and navigation glyphs, bundled
  Inter and Space Grotesk type.
- **Light and dark themes.** One token set resolves to a deep aurora palette or a
  paper palette, following the system setting.
- **Five destinations:** Home, Agent, Spaces, Discovery and Library, with
  animated transitions and a floating glass nav bar.
- **Home:** live greeting, daily brief, quick prompts, ring progress and recent
  context.
- **Agent:** streaming-style "thinking" state, compose bar, and explicit
  `remember <text>` capture into the Library.
- **Library:** searchable memory, per-Space filters, and export/import through
  the system file picker.
- **Discovery:** honest capability roadmap that separates what ships from what is
  planned.
- **Settings sheet:** identity, the local-first contract, build and endpoint
  details, and sign-in/sign-up without leaving the flow.

### Changed

- Navigation replaced the four-tab shell (Chat/Memory/Spaces/Settings) with
  Home · Agent · Spaces · Discovery · Library plus a settings sheet.
- Version `0.3.0` (`versionCode` 3).
- Launcher foreground and colour tokens aligned to the new palette.

### Fixed

- `remember <text>` now actually persists a memory and replies accurately instead
  of only describing the command.

## [0.2.0] - 2026-12-13

### Added

- **Ring 0 baseline:** local-first identity model, membership auth through the
  Appwrite Android SDK (`IdentityRepository`), and data portability via JSON
  export/import.
- **Guest Mode:** chat, Memory and Spaces are fully usable with no account and no
  network.
- **Ring 1 shell:** deterministic on-device interaction (`OriginEngine`), durable
  Memory, and Spaces for grouping context.
- **Settings:** identity, export/import, version and backend details.
- **Automated releases:** tag-triggered workflow builds, tests and publishes the
  APK with `SHA256SUMS.txt`.
- Unit tests for the interaction shell.
- **Public download channel:** landing page
  (`sircollins-agency.github.io/OriginAgent-Downloads`), GitHub Releases in the
  public `OriginAgent-Downloads` repository, and an Appwrite Storage mirror. All
  channels serve the same APK and checksum.

### Changed

- Appwrite console project renamed from "My first project" to
  **OriginAgent-Backend**.
- Version `0.2.0` (`versionCode` 2).
- Release variant signs with the Android debug key for alpha installability.
- Gradle tuned for the 4 GB reference device (`-Xmx1024m`, one worker).

### Security

- No server keys, tokens or keystores in the repository.
- `THIRD_PARTY_NOTICES.md` records the Appwrite Android SDK's GPL-3.0 license for
  a deliberate decision before store distribution.

## [0.1.0] - 2026-12-13

### Added

- Ring 0 scaffold: Android/Compose home surface, Appwrite client module, Rust
  `origin-core` contracts, CI, blueprint v0.1.0, architecture notes, ADR, security
  policy and third-party notices.
