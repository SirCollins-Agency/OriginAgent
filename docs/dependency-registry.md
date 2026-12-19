# Origin Reference & Dependency Registry (v2.0.0)

## Foundational

| Technology | Purpose | Status | Alternatives | Replacement strategy |
|---|---|---|---|---|
| Kotlin + Jetpack Compose + Material 3 | Android-first experience | Foundational | Flutter/Dart | Screen contracts modular; UI replaceable |
| Rust (`origin-core`) | Stable shared contracts | Foundational | C/C++ | FFI-friendly small contracts |
| Android SDK API 26+ | Primary platform | Foundational | broader platforms later | capability detection; graceful degradation |

## Capability / adapters

| Technology | Purpose | Status | Evidence | Alternatives |
|---|---|---|---|---|
| Origin Glyph icons (custom) | Distinct visual identity | Active | in-repo vectors | any original vector set |
| Origin Browser palette | Brand visual identity | Active | copied exact colors | theme tokens |
| MNN | Mobile/edge inference | Adapter target | reference-informed | llama.cpp, ONNX Runtime, LiteRT |
| llama.cpp / llamatik | Local LLM/STT/SD Kotlin bridge | Adapter target | reference-informed | MNN, remote runtime |
| RWKV runtime/app patterns | Local model UX/multimodal | Adapter target | reference-informed | other local model runtimes |
| ONNX Runtime / LiteRT | Portable/edge runtime | Adapter target | reference-informed | MNN/llama.cpp |

## Reference-only (ideas, not hard deps)

RWKV-APP/RWKV_APP, alibaba/MNN, llamatik/llamatik, OpenClaw, Hermes Agent, Letta, OpenHands, Home Assistant, n8n, Obsidian, etc. (see blueprint).

No technology is sacred. Every dependency must earn its place through demonstrated value.
