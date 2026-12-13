# Changelog

All notable changes to Origin Agent are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/), and versions use
[Semantic Versioning](https://semver.org/).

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
