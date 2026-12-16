# Origin Agent

**The Universal Adaptive Agent**  
*One Agent. An Evolving Intelligence Ecosystem.*

Origin Agent is a universal personal agent being built by [OriginLabs](https://github.com/SirCollins-Agency) within the OneOrigin ecosystem. This repository is the clean v0.0.1 foundation: an Android-first, local-first, modular codebase aligned with the Origin Agent Blueprint.

## Status

- **Version:** `0.0.1` (foundation reset)
- **Platform:** Android 8.0+ (API 26), 4 GB RAM+ (target compatibility)
- **Stack:** Kotlin, Jetpack Compose, Material 3, Rust (`origin-core`)
- **Design:** Material Symbols (sole established icon family). No Lucide.

## What v0.0.1 includes

- A clean Android app shell with an Origin-branded adaptive light/dark experience.
- Module entry points for the core product areas (Explore is a first-class module).
- A minimal Rust `origin-core` crate for future shared-core work (UniFFI-ready direction).
- CI and release workflows for reproducible builds.

## Module map (foundation)

- **Origin Interaction** — the primary agent conversation surface (placeholder).
- **Origin Explore** — unified discovery and management entry point (module button/screen).
- **Origin Spaces** — contexts and boundaries (placeholder).
- **Origin Projects** — sustained work environments (placeholder).
- **Origin Library** — reusable knowledge/resources (placeholder).
- **Origin Model Hub** — model discovery/management (placeholder).
- **Origin Customize** — personalization (placeholder).
- **Origin Settings** — system preferences and controls (placeholder).

These are capability boundaries, not microservices.

## Repository layout

```
.
├── app/                  # Android app (Kotlin + Jetpack Compose)
├── core/                 # Rust shared core (origin-core)
├── docs/                 # Architecture and product notes
├── gradle/               # Gradle wrapper/version catalog
├── .github/workflows/    # CI and release
├── LICENSE
└── README.md
```

## Build (Android)

Requirements: JDK 17, Android SDK (API 35), Android Studio or command-line tools.

```bash
./gradlew :app:assembleDebug
```

The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Core (Rust)

```bash
cd core
cargo test -p origin-core
```

## Principles (from the Blueprint)

- Maximum useful capability. Minimum unnecessary complexity. Maximum human empowerment.
- Local-first, user-sovereign, trustworthy.
- Modular, replaceable, independently evolvable.
- Android-first native excellence.

## Security

See [SECURITY.md](SECURITY.md). Do not commit secrets or personal access tokens.

## License

Apache-2.0. See [LICENSE](LICENSE).

## Integrations (foundation strategy)

- **QVAC (Tether)**: planned local-first AI runtime/capability adapter (text, embeddings, RAG, speech, etc.) behind replaceable Origin Runtime contracts. See `docs/integrations/qvac.md`.
- **Fastlane**: standardized build/test/release lanes (`fastlane/`). See `docs/integrations/fastlane.md`.

## Blueprint alignment

This foundation is aligned to **Origin Agent Blueprint v0.4.0** (`docs/blueprint-v0.4.0.md`) and implements Rings 0-2 foundations/placeholders (Ring 3 deferred).
