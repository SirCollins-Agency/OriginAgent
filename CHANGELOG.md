# Changelog

## v2.0.1 — Ring 0–3 completion (model lifecycle + persisted local-first store)

- Implemented real on-device model lifecycle in Model Hub: download, import, load, unload, delete, SHA-256 verification, progress, and active-model context.
- Implemented persisted local-first store (app-private storage) for settings, spaces/projects/library, skills, workflows, connections, action log, and model records.
- Completed functional management surfaces: Connect/Skills/Workflow/Files/Folders/Trust action log/Settings persistence.
- Interaction now reflects active loaded model context and supports summarize/draft/remember planning flows.
- Kept Origin visual identity unchanged (exact Origin Browser palette + Origin Glyphs).

## v2.0.0 — Ring 0–3 (OFIS, Origin identity, model ecosystem)

- New Origin visual identity using exact Origin Browser mobile palette + custom Origin Glyph icons (no third-party icon family).
- Ring 3 OFIS: movable in-app floating bubble, quick actions, mini agent window, floating controls, optional system overlay service (permission-gated), reduce motion/accessibility.
- Model Hub expanded with runtime adapter targets informed by RWKV App, MNN, and llamatik (llama.cpp/whisper/stable-diffusion).
- Rust core: OFIS contracts, A2A agent-presence registry, overlay/mic permissions, Floating module (Ring 3).
