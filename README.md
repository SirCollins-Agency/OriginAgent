# Origin Agent

**A Universal Adaptive Agent**  
*Exceptional intelligence. Meaningful accomplishment. An experience worth loving.*

Origin Agent is a universal, adaptive personal intelligence environment that helps people understand, organize, create, learn, decide, coordinate and accomplish meaningful objectives. It is Android-first, local-first, modular, and provider-independent.

## v2.0.1 — Ring 0–3 complete (OFIS + model lifecycle + local-first execution)

This is a clean-sheet implementation of **Origin Agent Blueprint v0.4.0**. The repository contains no earlier blueprint documents; the single governing blueprint is [`docs/blueprint.md`](docs/blueprint.md).

> **Version identity:** This is a new Origin Agent built from scratch. Earlier versions (v0.0.1–v1.3.0 and the former v1.0.0 line) were removed from GitHub; this is the current supported Origin Agent line.

| Ring | Scope | Delivered |
|---|---|---|
| **Ring 0** | Foundations: identity, trust, security, architecture, essential experience | Origin brand identity (exact Origin Browser palette), custom Origin Glyph icon system, onboarding, local-only posture, least-privilege controls, stable module contracts, docs |
| **Ring 1** | Essential Origin: interaction, intelligence integration, memory, organization, useful task execution | Local-first chat with edit/copy/save/resend, memory notes, Spaces/Projects/Library CRUD, real Files/Directories workspace + logical Folders, Customize, Settings (persisted) |
| **Ring 2** | Expanded capabilities: model ecosystem, computational environment, app agency, extensions, advanced workflows | Model Hub (GGUF/SafeTensors/ONNX/LiteRT) with **download/import/load/unload/delete**, SHA-256 verification, active-model context; runtime adapters (MNN / llama.cpp / llamatik / ONNX Runtime / LiteRT / RWKV); Connect/Skills/Workflow management with permissioned states and action log |
| **Ring 3** | Universal evolution: floating presence, collaboration/distributed capability, proactive assistance | **OFIS (Origin Floating Interface System)**: movable bubble, quick actions, mini agent window, smart notifications, voice (explicit opt-in), contextual tools; system overlay service (permission-gated); A2A/agent-presence contracts; accessibility/reduce-motion; graceful fallbacks |

## What is included

- **Android app** (Kotlin + Jetpack Compose + Material 3, minSdk 26, targetSdk 35) with adaptive light/dark Origin brand identity.
- **Original visual identity** — exact Origin Browser mobile palette (`Void/Deep/Surface/Lime/Moss/Copper/Ivory`) + custom **Origin Glyph** vector icon system (no third-party icon family).
- **OFIS floating UI** — in-app movable bubble, edge-snap, quick actions, mini agent window, dismissible/configurable, reduce-motion/accessibility-aware; optional Android system overlay service only with explicit `SYSTEM_ALERT_WINDOW` permission.
- **Local-first store** — on-device persisted state (app-private storage), no analytics by default, clear/reset controls, action log.
- **Model Hub with real lifecycle** — download/import/load/unload/delete models on device, SHA-256 checksums, progress, compatibility display, active-model context. Real URL download when Local-only is off; managed local package/import when offline.
- **Runtime adapter contracts** — informed by RWKV App (local model UX), MNN (mobile inference/quantization), and llamatik (Kotlin llama.cpp/whisper/stable-diffusion bindings). Availability never equals compatibility.
- **Rust shared core** (`core/origin-core`) — stable module IDs, permission scopes, action ledger, device-aware model compatibility, OFIS state contracts, A2A agent-presence registry, tests.
- **CI & distribution** — GitHub Actions build/test and tag-triggered release with SHA-256 checksums.

## Reference-informed (not copied blindly)

| Reference | What Origin borrows | What Origin avoids |
|---|---|---|
| RWKV-APP/RWKV_APP | local-first on-device inference UX, model switching/download, multimodal (chat/vision/audio), privacy after load, benchmark mindset | cloud dependence, single-model lock-in |
| alibaba/MNN | mobile/edge inference, quantization, lightweight runtime, heterogeneous backends | vendor-locked runtime assumptions |
| llamatik/llamatik | Kotlin bindings for llama.cpp/whisper.cpp/stable-diffusion.cpp, model download orchestration, multiplatform API shape | mandatory cloud/services, opaque runtime coupling |

## Build

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

## Rust core

```bash
cd core && cargo test
```

## Distribution

**Download page:** https://sircollins-agency.github.io/OriginAgent/

Official releases: **https://github.com/SirCollins-Agency/OriginAgent/releases**

Verify with: `sha256sum -c SHA256SUMS.txt`

## Security

See [SECURITY.md](SECURITY.md). No secrets committed. No telemetry by default. Overlay/mic permissions are explicit opt-in only.

## License

Apache-2.0. See [LICENSE](LICENSE).
