# Origin Reference & Dependency Registry

Updated for v1.0.0. Purpose, status, evidence, alternatives and replacement strategy are summarized.

## Foundational

| Technology | Purpose | Status | Alternatives | Replacement strategy |
|---|---|---|---|---|
| Kotlin + Jetpack Compose + Material 3 | Android-first experience | Foundational | Flutter/Dart, custom views | Screen contracts are modular; UI layer replaceable |
| Rust (`origin-core`) | Stable shared contracts | Foundational | C/C++ core | Contracts are FFI-friendly and small |
| Android SDK API 26+ | Primary platform | Foundational | Broader platforms (Ring 3) | Capability detection; graceful degradation |
| Git / GitHub Actions | Source + CI + distribution | Foundational | Other CI | Standard git remote; workflow portable |

## Capability

| Technology | Purpose | Status | Evidence | Alternatives |
|---|---|---|---|---|
| Compose Navigation | Module routing | Active | Tested navigation graph | Custom router |
| Material Symbols (via icons-extended) | Icons | Active | No external icon dependency | Any vector set; no mandated family |
| In-memory local store | Local-first state | Active | No hidden persistence | SQLite adapter (planned) |

## Optional integrations / experimental / reference-only

| Item | Category | Note |
|---|---|---|
| MNN, llama.cpp, ONNX Runtime, LiteRT | Experimental | Inference candidates behind Model Hub adapters |
| MCP, UTCP, A2A | Experimental | Tool/agent integration research behind Connect contracts |
| sqlite-vec / sqlite-vector | Experimental | Vector search candidates; not adopted |
| Debian Stable, Ubuntu LTS, Alpine, ewokOS | Reference-only | Computational environment research hierarchy |
| Hermes Agent, OpenClaw, Letta, OpenHands, OpenJarvis, NemoClaw, OpenShell, Coati Agent, RWKV App, QVAC, OriginStudio | Reference-only | Ideas and implementation examples; not dependencies |
| Obsidian, Logseq, Anytype, Raycast, Home Assistant, n8n, NotebookLM | Reference-only | Organization/interaction inspiration; no code adopted |

No technology is sacred. Every dependency must earn its place through demonstrated value.
