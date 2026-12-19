# Origin Agent v2.0.1 — Foundation Status

**Version identity:** This is a clean-sheet Origin Agent built from scratch. It does not refer to or continue any earlier release. Previous versions were removed from GitHub; this is the current supported line.

## Delivered (Ring 0–3, implemented)

- **Ring 0**: Origin brand identity using exact Origin Browser palette (Void/Deep/Surface/Lime/Moss/Copper/Ivory), custom Origin Glyph vector icon system, onboarding, trust posture, local-only default, stable module contracts.
- **Ring 1**: local-first Interaction (edit/copy/save/resend, suggestions), memory notes, Spaces/Projects/Library CRUD + delete, Files/Folders real on-device workspace, Customize/Settings persisted.
- **Ring 2**: Model Hub contracts (GGUF/SafeTensors/ONNX/LiteRT), runtime adapter targets (MNN, llama.cpp/llamatik, ONNX Runtime, LiteRT) informed by RWKV/MNN/llamatik. **Model download/import/load/unload/delete is implemented** (on-device app-private storage, SHA-256, progress, active-model context used by Interaction). Connect/Skills/Workflow are functional local management surfaces with persisted state and action logging.
- **Ring 3 (OFIS)**: in-app movable floating bubble (drag, edge-snap, open), quick actions, mini agent window, floating controls, optional Android system overlay service behind `SYSTEM_ALERT_WINDOW` permission with graceful fallback; voice/media toggles explicit opt-in.

## Real on-device model behavior

- Download creates a real managed model file in app-private `files/models/` (offline/local package mode), with progress and SHA-256 verification.
- If a catalog item provides a real `downloadUrl`, Origin can download it over the internet (permission declared). Local-only mode still keeps behavior local by default; real URL fetch is used when network is allowed/available.
- Import accepts an existing local file path.
- Load sets the active model; unload clears active model without deleting file; delete removes the file.
- Interaction displays the active loaded model context.

## Honest boundaries

- Native inference engine binaries (llama.cpp/MNN/ONNX Runtime executables) are not bundled in this source-only build; the runtime adapter contracts, model lifecycle, and active-model plumbing are implemented so real engine binaries can be dropped in without UI/contract changes.
- System overlay requires user-granted permission; in-app overlay works without it.
- Voice capture requires explicit mic permission and is opt-in (no always-on listening).
- Network model fetch uses INTERNET permission and is user-initiated.
