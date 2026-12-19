# Origin Agent v2.0.0 — Foundation Status

**Version identity:** This is a clean-sheet Origin Agent built from scratch. It does not refer to or continue any earlier release. Previous versions were removed from GitHub; this is the current supported line.

## Delivered (Ring 0–3)

- **Ring 0**: Origin brand identity using exact Origin Browser palette (Void/Deep/Surface/Lime/Moss/Copper/Ivory), custom Origin Glyph vector icon system, onboarding, trust posture, local-only default, stable module contracts.
- **Ring 1**: local-first Interaction (edit/copy/save/resend, suggestions), memory notes, Spaces/Projects/Library CRUD, Files/Folders surfaces, Customize/Settings.
- **Ring 2**: Model Hub contracts (GGUF/SafeTensors/ONNX/LiteRT), runtime adapter targets (MNN, llama.cpp/llamatik, ONNX Runtime, LiteRT) informed by RWKV/MNN/llamatik, Connect/Skills/Workflow/Media/Remote, action-state ledger, permission scopes, device-aware compatibility.
- **Ring 3 (OFIS)**: in-app movable floating bubble (drag, edge-snap, dismiss/open), quick actions, mini agent window, smart-notification/voice controls (explicit opt-in), contextual-tools surface, reduce-motion/accessibility labels, optional Android system overlay service behind `SYSTEM_ALERT_WINDOW` permission with graceful fallback.
- Rust `origin-core` v2.0.0: module/action/permission/model contracts + OFIS state + A2A agent-presence registry + tests.
- GitHub Actions CI + tag release with APK + SHA-256 checksums.

## Reference-informed decisions

- RWKV App: local-first model UX, on-device privacy, model switching/playground.
- MNN: mobile/edge inference, quantization, heterogeneous backend discipline.
- llamatik: Kotlin/Native bindings shape for llama.cpp/whisper/stable-diffusion and download orchestration.

## Honest boundaries

- Real on-device model inference runtime binaries/adapters are contract-ready and UI-wired as a hub, but bundling/running large model weights requires device-side model download and runtime packaging beyond this source-only environment.
- System overlay requires user-granted permission; in-app overlay works without it.
- Voice capture requires explicit mic permission and is opt-in (no always-on listening).
- App/screen agency remains permission-gated and bounded by Android accessibility/security rules.
