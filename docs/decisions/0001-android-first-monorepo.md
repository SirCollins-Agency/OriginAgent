# 0001 — Android-first monorepo with an Origin-owned backend seam

- **Status:** Accepted
- **Date:** 2026-12-13

## Context

The preferred and definitive [Blueprint v0.2.0](../blueprint-v0.2.0.md) sets
Android-first and Rust-first direction, a Ring 0 foundation before feature
breadth, and Appwrite as a candidate backend that must never become an
architectural dependency. The first repository state has to prove the toolchain
and the boundaries without pretending the product is finished.

## Decision

1. One repository holds the Android app (`app/`) and the Rust core workspace
   (`core/`), plus documentation and CI.
2. The Android app is the first experience, built with Kotlin and Jetpack
   Compose on the API 26 / 4 GB baseline.
3. Appwrite is integrated through `io.originlabs.originagent.core`, a single
   client seam. Client code carries only the endpoint and project ID.
4. Ring 0 ships contracts and tests first; feature rings are added only after
   the foundation is validated on representative devices.

## Consequences

- The provider can be replaced behind one seam without rewriting UI code.
- Rust stays foundational rather than spreading into every surface.
- The Android Appwrite SDK is GPL-3.0, so distribution licensing needs a
  deliberate decision before a store release (see `THIRD_PARTY_NOTICES.md`).
- CI covers both ecosystems from the first commit.
