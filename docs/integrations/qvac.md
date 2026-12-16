# QVAC Integration Strategy (Origin Agent)

This document records how Origin Agent will integrate with the QVAC ecosystem (Tether) as a modular, replaceable local-AI capability layer.

## Why QVAC fits Origin Agent

QVAC provides local-first, cross-platform AI SDK capabilities aligned with Origin Agent principles:
- Local inference and privacy-preserving operation.
- Modular AI capabilities (text generation, embeddings, RAG, transcription, TTS, multimodal, etc.).
- On-device / edge orientation suitable for Android 8+ / 4GB RAM target devices (with resource-aware gating).

Reference: https://docs.qvac.tether.io/ecosystem/

## Integration principles

- **Adapter-based**: QVAC is integrated behind Origin Runtime/Model Hub contracts; no QVAC lock-in.
- **Capability discovery**: expose which QVAC capabilities are available on the device/runtime.
- **Resource-aware**: gate heavy capabilities by device memory/storage/thermal state.
- **Local-first default**: prefer on-device execution; remote is opt-in and transparent.
- **Privacy**: no data leaves device unless explicitly authorized.

## Mapped capabilities (Blueprint -> QVAC)

| Origin capability | QVAC capability (candidate) |
|---|---|
| Origin Interaction / Agent Engine | Text generation, Decisions, Reranking |
| Origin Memory / Library retrieval | Text embeddings, RAG (`@qvac/rag`) |
| Origin Media (audio) | Transcription, Text-to-Speech, Voice assistant |
| Origin Media (vision) | OCR, Image classification, Multimodal |
| Origin Media (generation) | Image/Video/Music generation (device-gated) |
| Origin Runtime | QVAC SDK runtime adapters per platform |

## v0.0.1 foundation status

- Integration strategy documented.
- Stable capability IDs reserved in `origin-core`.
- Android/Rust boundaries prepared for a future `QvacRuntimeAdapter`.

## Next implementation steps

1. Add `origin-runtime` interface (Rust) with capability/provider contracts.
2. Create `QvacRuntimeAdapter` (Android + native bridge via UniFFI) for supported capabilities.
3. Add model/capability compatibility checks in Origin Device Intelligence.
4. Wire Model Hub to QVAC model/catalog sources behind adapter.
5. Add observability for inference latency/memory/failures (privacy-respecting).
