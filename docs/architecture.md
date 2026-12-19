# Origin Agent — Architecture (v2.0.1, Blueprint v0.4.0)

Android-first, local-first, modular, provider-independent.

## Execution rings

- **Ring 0 — Foundations**: Origin brand identity (Origin Browser palette), custom Origin Glyph icons, trust posture, local-only default, stable module registry (`origin-core`), onboarding, clear data controls.
- **Ring 1 — Essential Origin**: interaction (edit/copy/save/resend), local planning/organizing, explicit memory notes, Spaces/Projects/Library CRUD, real Files workspace + logical Folders, customization, persisted settings.
- **Ring 2 — Expanded capabilities**: Model Hub (GGUF/SafeTensors/ONNX/LiteRT) with download/import/load/unload/delete, SHA-256, active-model context; runtime adapters (MNN, llama.cpp/llamatik, ONNX Runtime, LiteRT, RWKV); Connect/Skills/Workflow management; action-state log; permission scopes; device-aware compatibility.
- **Ring 3 — Universal evolution (OFIS)**: Floating Surface Engine, Context & Positioning Engine, Interaction & Gesture Engine, Accessibility & Adaptation Engine, Permission & Lifecycle Manager, Theme/Animation System. In-app bubble works without special permission; Android system overlay is optional and permission-gated.

## OFIS (Origin Floating Interface System)

Surfaces: Agent Bubble, Quick Actions, Mini Agent Window, Smart Notifications, Voice Interface (opt-in), Contextual Tools.

Rules: non-intrusive, contextual, user-sovereign (movable/resizable/dismissible/disableable), minimal, accessible (reduce motion/screen reader labels/large targets), responsive, graceful coexistence with Android/system UI.

## Model/runtime strategy (reference-informed)

- **RWKV App**: local-first on-device model UX, model switching/download/compare, multimodal workflows, privacy after load.
- **MNN**: lightweight mobile/edge inference, quantization, heterogeneous backends.
- **llamatik**: Kotlin-facing bridge shape for llama.cpp/whisper.cpp/stable-diffusion.cpp and model download orchestration.

Origin keeps these behind replaceable adapters. Model availability never implies runtime compatibility.

## Layers

| Layer | Components | Responsibility |
|---|---|---|
| Experience | Onboarding, Interaction, Explore, Spaces, Projects, Library, Customize, Settings, OFIS | Coherent, accessible, warm UI; chat is one interface |
| Intelligence | Local responder, memory notes, Model Hub lifecycle, active-model context, runtime adapters | Dependable local help now; real runtimes pluggable |
| Organization | Spaces, Projects, Library, Folders, Files (app-private real FS) | Distinct concepts, one Explorer model |
| Execution / Integration | Trust controls, action states, permission scopes, Connect/Skills/Workflow, overlay service | Least privilege, explicit consent, observable/reversible actions |
| Foundation | Rust `origin-core`, brand theme, persisted local store, CI/release | Stable contracts, portability, verifiable distribution |
