# v0.0.1 Foundation Status (Blueprint v0.4.0 alignment)

This is a **foundation reset** release. It establishes the clean baseline required by the Blueprint, not the full product.

## Delivered in this repo

- **Clean repo state**: previous implementation removed.
- **Android-first app**: Kotlin + Jetpack Compose + Material 3, minSdk 26 (Android 8.0+), target 35.
- **ODL foundation (code)**: Origin semantic color tokens, typography, adaptive light/dark theme.
- **Material Symbols policy**: Material icon set only (no Lucide).
- **Explore as a first-class module**: bottom-nav module button + Explore screen with module grid.
- **Module boundaries**: Interaction, Explore, Spaces, Projects, Library, Model Hub, Customize, Settings.
- **Rust shared core**: `core/origin-core` crate with stable module IDs and tests (Rust used as the shared-core foundation).
- **Trust baseline**: no secrets committed; SECURITY.md; local-first posture.
- **CI/Release**: GitHub Actions workflows for build/test and tag-based release artifacts.
- **Blueprint captured**: `docs/blueprint-v0.4.0.md`.

## Explicitly deferred (next rings)

- Real agent engine, model runtime, local inference, and model management.
- Real data/storage, memory, auth/membership backend, sync.
- Skills/extensions/connect/workflows/remote/media execution.
- Penpot source files (design source-of-truth) — to be produced in the design workflow.
- UniFFI bindings packaging (scaffold direction present; binding pipeline to be added when Android NDK toolchain is wired).

## Compatibility note

Target compatibility is Android 8.0+ / ~4GB RAM devices. Resource-heavy capabilities will be gated by device/runtime checks in future rings.
