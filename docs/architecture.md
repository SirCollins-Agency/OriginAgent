# Origin Agent — Architecture (v1.0.0, Blueprint v0.4.0)

Android-first, local-first, modular, provider-independent.

## Execution rings in this release

- **Ring 0 — Foundations**: origin identity, Origin Design Language (warm, calm, adaptive light/dark), trust posture, local-only default, stable module registry (`origin-core`), clear data controls, onboarding.
- **Ring 1 — Essential Origin**: interaction surface (edit/copy/save/resend), local generation for planning/organizing, explicit memory notes, Spaces/Projects/Library CRUD, Files/Folders organizational surfaces, customisation, settings.
- **Ring 2 — Expanded capabilities**: Model Hub contracts (format/source/compatibility), Connect/Skills/Workflow/Media/Remote surfaces, action-state ledger, permission scopes, capability tiers, device-aware compatibility assessment, release/checksum distribution.

Ring 3 (broader platforms, collaborative/distributed intelligence, proactive autonomy) remains a future research track and is not claimed as shipped.

## Layers

| Layer | Components | Responsibility |
|---|---|---|
| Experience | Onboarding, Interaction, Explore, Spaces, Projects, Library, Customize, Settings, module surfaces | Coherent, accessible, warm UI; chat is one interface, not the product |
| Intelligence | Local rule-based responder, memory notes, Model Hub | Dependable local help now; replaceable runtime adapters later |
| Organization | Spaces, Projects, Library, Folders, Files | Distinct concepts connected through one Explorer model |
| Execution / Integration | Trust controls, action states, permission scopes, Connect/Skills/Workflow contracts | Least privilege, explicit consent, observable and reversible actions |
| Foundation | Rust `origin-core`, ODL theme, local store, CI/release | Stable contracts, portability, verifiable distribution |

## Key decisions

- **Clean-sheet replacement**: prior v0.1.0 foundation and all earlier blueprint files were removed from the working tree before v1.0.0. `docs/blueprint.md` is the only blueprint.
- **Local-first boundary**: `OriginStore` holds state in memory; no network calls and no hidden collection. SQLite persistence is a future adapter behind this boundary.
- **Capability-based model selection**: compatibility considers RAM, storage, tier, and accelerators — never RAM alone. Availability is never confused with runtime compatibility.
- **Trust by construction**: `ActionState` distinguishes proposed/authorized/executed/verified/rejected/reversed; `Permission` enumerates least-privilege scopes.
- **Android-first native experience**: Kotlin + Compose + Material 3 at API 26+, with graceful degradation on 4 GB devices.
- **Rust shared core**: stable IDs and contracts independent of UI and provider.

## Module map

| Module | Route | Ring | State |
|---|---|---:|---|
| Interaction | interaction | 0 | Functional local chat |
| Explore | explore | 1 | Functional hub |
| Spaces | spaces | 1 | Local CRUD |
| Projects | projects | 1 | Local CRUD |
| Library | library | 1 | Local CRUD + memory saves |
| Files / Folders | files, folders | 1 | Permission-scoped organizational surfaces |
| Customize | customize | 1 | Functional preferences |
| Settings / About | settings, about | 0 | Functional controls |
| Trust & Permissions | trust | 0 | Functional controls |
| Model Hub | models | 2 | Contract hub (format/source/compatibility) |
| Connect | connect | 2 | Adapter research surface |
| Skills | skills | 2 | Contract surface |
| Workflow | workflow | 2 | Approval/state surface |
| Media | media | 2 | Multimodal adapter surface |
| Remote | remote | 2 | Auditable remote research surface |
| Updates | updates | 2 | Release/checksum surface |
