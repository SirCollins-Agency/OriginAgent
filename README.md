# Origin Agent

**A Universal Adaptive Agent**  
*Exceptional intelligence. Meaningful accomplishment. An experience worth loving.*

Origin Agent is a universal, adaptive personal intelligence environment that helps people understand, organize, create, learn, decide, coordinate and accomplish meaningful objectives. It is Android-first, local-first, modular, and provider-independent.

## v1.0.0 — Ring 0–2 Foundation

This is a clean-sheet implementation of **Origin Agent Blueprint v0.4.0**. It replaces all prior foundations. The repository contains no earlier blueprint documents; the single governing blueprint is [`docs/blueprint.md`](docs/blueprint.md).

> **Note on version history:** This `v1.0.0` is a new Origin Agent built from scratch. It does **not** refer to the earlier `v1.0.0` or any prior release. Every previous version (v0.0.1–v1.3.0) has been permanently removed from GitHub; this is the only Origin Agent version.

| Ring | Scope | Delivered in v1.0.0 |
|---|---|---|
| **Ring 0** | Foundations: identity, trust, security, architecture, essential experience | Origin Design Language (light/dark), onboarding, local-only posture, least-privilege controls, stable module contracts, docs |
| **Ring 1** | Essential Origin: dependable interaction, intelligence integration, memory, organization, useful task execution | Local-first chat with inline actions, memory notes, Spaces, Projects, Library, Files/Folders surfaces, Customize, Settings |
| **Ring 2** | Expanded capabilities: model ecosystem, computational environment, app agency, extensions, advanced workflows | Model Hub (format/source/compatibility contracts), Connect/Skills/Workflow/Media/Remote surfaces, Rust `origin-core` registry with device-aware compatibility and auditable action states |
| Ring 3 | Universal evolution | Future: broader platforms, collaboration, distributed capability, proactive assistance |

> This release establishes coherent, demonstrable value across Rings 0–2. Advanced runtime execution, real app agency, and distributed capability remain explicit research tracks — they are not misrepresented as shipped.

## What is included

- **Android app** (Kotlin + Jetpack Compose + Material 3, minSdk 26, targetSdk 35) with adaptive light/dark Origin Design Language.
- **Local-first store** — no network calls, no analytics by default, clear/export-ready data controls.
- **Real organization** — create and manage Spaces, Projects, and Library items; capture explicit memory notes from chat.
- **Interaction** — chat with edit/copy/save/resend, suggestions, inline status.
- **Explore** — unified discovery hub for every module.
- **Trust & Permissions** — local-only mode, least privilege, transparent guarantees, action state model (`proposed → authorized → executed → verified`).
- **Model Hub** — GGUF/SafeTensors/ONNX/LiteRT targets, Hugging Face-compatible source strategy, capability-based selection, availability ≠ compatibility.
- **Rust shared core** (`core/origin-core`) — stable module IDs, permission scopes, action ledger, device-aware model compatibility, tests.
- **CI & distribution** — GitHub Actions build/test and tag-triggered release with SHA-256 checksums.

## Repository layout

```
.
├── app/                     # Android app (Kotlin, Compose, Material 3)
├── core/origin-core/        # Rust shared core contracts
├── docs/
│   ├── blueprint.md         # Origin Agent Blueprint v0.4.0 (governing document)
│   ├── architecture.md      # Ring 0–2 architecture
│   ├── dependency-registry.md
│   └── foundation-status.md # What v1.0.0 actually delivers
├── .github/workflows/       # CI and release
├── fastlane/                # Optional release metadata
├── LICENSE                  # Apache-2.0
└── README.md
```

## Build

Requirements: JDK 17+, Android SDK (API 35), Android platform tools.

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Rust core

```bash
cd core && cargo test
```

## Distribution

Official releases: **https://github.com/SirCollins-Agency/OriginAgent/releases**

Download v1.0.0 directly:
- APK: https://github.com/SirCollins-Agency/OriginAgent/releases/download/v1.0.0/origin-agent-v1.0.0.apk
- Checksums: https://github.com/SirCollins-Agency/OriginAgent/releases/download/v1.0.0/SHA256SUMS.txt

Each release contains the APK plus a `SHA256SUMS.txt` checksum file. Verify with:

```bash
sha256sum -c SHA256SUMS.txt
```

## Principles

- Technology without dogma. Excellence without unnecessary complexity.
- Local-first, cloud-optional, provider-independent.
- Modular, replaceable, portable, interoperable.
- Verified accomplishment over conversation volume.
- Trust is architecture: explicit consent, least privilege, observable history.

## Security

See [SECURITY.md](SECURITY.md). No secrets are committed. No telemetry is collected.

## License

Apache-2.0. See [LICENSE](LICENSE).

---

*Origin Agent — foundational direction. Research-informed. Reference-rich. Evolution-ready.*
