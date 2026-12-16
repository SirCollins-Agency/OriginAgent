# Origin Agent — Architecture (v0.1.0 foundation)

Aligned to **Origin Agent Blueprint v0.4.0**. Android-first, local-first, modular.

## Layers (capability boundaries)

- **Experience**: Onboarding, Interaction, Explore, Spaces, Projects, Library, Customize, Settings (+ Media surface).
- **Intelligence**: Agent Engine (local rule/planner foundation), Memory (local notes), Model Hub, Runtime/Device intelligence (contracts).
- **Execution/Integration**: Files, Connect, Skills, Workflow, Remote, Updates (surfaces + contracts).
- **Foundation**: Origin Core (Rust) module registry, ODL theme tokens, Trust controls, local Store, CI/Release.

## Key decisions

- **Modular & replaceable**: each capability is an isolated screen/module + data contract; no hard vendor lock-in.
- **Local-first**: in-memory store, no network calls, no telemetry. Persistence/sync are future ring adapters.
- **Android-first**: Kotlin + Jetpack Compose + Material 3, minSdk 26, target 35, edge-to-edge.
- **Model/runtime abstraction**: Model Hub defines adapter boundary; QVAC is the planned local runtime (text/embeddings/RAG/speech/multimodal) behind stable contracts.
- **Trust**: explicit controls (local-only, clear memory/chat/reset), no hidden collection.

## Modules

| Module | Route | State |
|---|---|---|
| Interaction | interaction | functional local chat |
| Explore | explore | functional hub |
| Spaces | spaces | local CRUD |
| Projects | projects | local CRUD |
| Library | library | local CRUD + memory saves |
| Files | files | foundation surface |
| Connect | connect | contract surface |
| Skills | skills | contract surface |
| Workflow | workflow | contract surface |
| Media | media | contract surface |
| Remote | remote | contract surface |
| Model Hub | models | contract surface (QVAC-ready) |
| Customize | customize | functional prefs |
| Trust | trust | functional controls |
| Updates | updates | foundation + CI release |
| Settings/About | settings/about | functional |
