# Origin Agent

**The Universal Adaptive Agent**  
*One Agent. An Evolving Intelligence Ecosystem.*

Origin Agent is a universal personal agent pioneered by [OriginLabs](https://github.com/SirCollins-Agency) within the OneOrigin ecosystem. This repository contains the Android-first, local-first, modular foundation aligned to **Origin Agent Blueprint v0.4.0**.

## Status

- **Version:** `0.1.0` (Blueprint v0.4.0 aligned foundation)
- **Platform:** Android 8.0+ (API 26), 4 GB RAM+ (adaptive/resource-aware target)
- **Stack:** Kotlin, Jetpack Compose, Material 3, Rust (`origin-core`)
- **Design:** Origin Design Language (ODL) foundation, Material Symbols only (no Lucide)

## What this build delivers (Blueprint-aligned foundation)

- **Clean-sheet Origin experience**: warm, calm, elegant light/dark UI (ODL tokens, no default Material look).
- **Guest Mode onboarding**: start immediately, no account required; optional membership framing (non-coercive).
- **Origin Interaction**: local-first chat surface with inline actions (edit/copy/save/resend), suggestions, and on-device responses.
- **Explore (first-class module)**: unified discovery/management hub for all core modules.
- **Core modules with real screens**: Spaces, Projects, Library (create/manage local items), Files, Connect, Skills, Workflow, Media, Remote, Model Hub, Customize, Trust & Permissions, Updates, Settings, About.
- **Local-first Trust controls**: local-only mode, no telemetry by default, clear chat / clear memory notes / reset local data.
- **Model Hub foundation**: adapter-based runtime/model contracts; QVAC planned as local-first runtime adapter (replaceable).
- **Rust shared core**: `origin-core` crate with stable module IDs and tests.
- **CI + Release**: GitHub Actions build/test and tag-based release with APK artifacts + checksums.

## Blueprint execution model

The Blueprint is implemented progressively by execution rings. This release establishes Rings 0–2 foundations/surfaces and makes the product usable and coherent now, while keeping advanced capabilities modular and replaceable.

- **Ring 0 (foundation):** identity, ODL theme, modular boundaries, trust posture, local-first store, docs/contracts.
- **Ring 1 (core product):** Interaction, Explore, Spaces/Projects/Library real local CRUD, onboarding, settings/customize.
- **Ring 2 (capability surfaces):** Files/Connect/Skills/Workflow/Media/Remote/Model Hub/Updates/Trust module surfaces + adapter contracts.
- **Ring 3+ (advanced):** real runtime/model execution, persistence/sync, extensions marketplace, proactive engine, remote execution, multimodal pipelines.

## Repository layout

```
.
├── app/                  # Android app (Kotlin + Jetpack Compose)
├── core/                 # Rust shared core (origin-core)
├── docs/                 # Blueprint, architecture, status, integrations
├── fastlane/             # Release lanes
├── .github/workflows/    # CI and release
├── LICENSE
└── README.md
```

## Build

Requirements: JDK 17, Android SDK (API 35), Android platform tools.

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Rust core

```bash
cd core
cargo test -p origin-core
```

## Principles (Blueprint)

- Maximum useful capability. Minimum unnecessary complexity. Maximum human empowerment.
- Local-first, user-sovereign, trustworthy.
- Modular, replaceable, independently evolvable.
- Android-first native excellence.

## Security

See [SECURITY.md](SECURITY.md). No secrets committed. No telemetry by default.

## License

Apache-2.0. See [LICENSE](LICENSE).
