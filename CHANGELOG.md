# Changelog

All notable changes to Origin Agent are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/), and versions use
[Semantic Versioning](https://semver.org/).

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
