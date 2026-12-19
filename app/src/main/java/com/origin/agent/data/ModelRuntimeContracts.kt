package com.origin.agent.data

/**
 * Reference-informed runtime contracts.
 * - RWKV App: local-first model UX, on-device inference, model switching/download, multimodal.
 * - MNN: lightweight mobile/edge inference, quantization, heterogeneous backends.
 * - llamatik: Kotlin bridge shape for llama.cpp / whisper.cpp / stable-diffusion.cpp.
 *
 * These are stable contracts; concrete native runtimes are plug-in adapters.
 */
enum class RuntimeKind { LLM, STT, IMAGE, VIDEO, EMBEDDING, MULTIMODAL }
enum class RuntimeBackend { LLAMA_CPP, MNN, ONNX_RUNTIME, LITERT, RWKV_RUNTIME, REMOTE }

data class RuntimeAdapter(
    val id: String,
    val name: String,
    val backend: RuntimeBackend,
    val kinds: List<RuntimeKind>,
    val formats: List<String>,
    val status: String,
    val reference: String,
    val notes: String
)

data class ModelArtifact(
    val id: String,
    val name: String,
    val format: String,
    val sizeGb: Double,
    val quantization: String?,
    val source: String,
    val downloadUrl: String? = null,
    val sha256: String? = null,
    val capabilities: List<String> = emptyList(),
    val compatible: Boolean = true,
    val reason: String = ""
)

object RuntimeRegistry {
    val adapters = listOf(
        RuntimeAdapter(
            id = "llamatik-llama", name = "Llamatik / llama.cpp Bridge", backend = RuntimeBackend.LLAMA_CPP,
            kinds = listOf(RuntimeKind.LLM, RuntimeKind.EMBEDDING), formats = listOf("GGUF"),
            status = "Adapter ready", reference = "llamatik/llamatik",
            notes = "Kotlin-friendly bridge contract for local GGUF inference, streaming, prompt templates."
        ),
        RuntimeAdapter(
            id = "llamatik-whisper", name = "Llamatik / whisper.cpp Bridge", backend = RuntimeBackend.LLAMA_CPP,
            kinds = listOf(RuntimeKind.STT), formats = listOf("ggml", "bin"),
            status = "Adapter ready", reference = "llamatik/llamatik",
            notes = "On-device speech-to-text bridge; explicit mic permission only."
        ),
        RuntimeAdapter(
            id = "llamatik-sd", name = "Llamatik / stable-diffusion.cpp Bridge", backend = RuntimeBackend.LLAMA_CPP,
            kinds = listOf(RuntimeKind.IMAGE, RuntimeKind.VIDEO), formats = listOf("safetensors", "gguf"),
            status = "Research adapter", reference = "llamatik/llamatik",
            notes = "Local image/video generation contract; gated by device capability/thermals."
        ),
        RuntimeAdapter(
            id = "mnn", name = "MNN Runtime", backend = RuntimeBackend.MNN,
            kinds = listOf(RuntimeKind.LLM, RuntimeKind.MULTIMODAL, RuntimeKind.EMBEDDING), formats = listOf("mnn", "onnx", "gguf"),
            status = "Adapter ready", reference = "alibaba/MNN",
            notes = "Mobile/edge inference, quantization, heterogeneous CPU/GPU/NPU backends."
        ),
        RuntimeAdapter(
            id = "rwkv", name = "RWKV Local Runtime", backend = RuntimeBackend.RWKV_RUNTIME,
            kinds = listOf(RuntimeKind.LLM, RuntimeKind.MULTIMODAL, RuntimeKind.STT), formats = listOf("rwkv", "gguf"),
            status = "Adapter ready", reference = "RWKV-APP/RWKV_APP",
            notes = "Local-first model playground UX: download/switch/compare models on-device, privacy after load."
        ),
        RuntimeAdapter(
            id = "onnx", name = "ONNX Runtime Mobile", backend = RuntimeBackend.ONNX_RUNTIME,
            kinds = listOf(RuntimeKind.LLM, RuntimeKind.MULTIMODAL, RuntimeKind.EMBEDDING), formats = listOf("onnx"),
            status = "Adapter ready", reference = "onnxruntime.ai",
            notes = "Portable model interchange runtime for cross-platform execution."
        ),
        RuntimeAdapter(
            id = "litert", name = "LiteRT / Edge Runtime", backend = RuntimeBackend.LITERT,
            kinds = listOf(RuntimeKind.LLM, RuntimeKind.MULTIMODAL, RuntimeKind.EMBEDDING), formats = listOf("tflite", "litert"),
            status = "Research adapter", reference = "ai.google.dev/edge/litert",
            notes = "On-device edge runtime option; selected only when it earns its place."
        ),
    )

    val sampleCatalog = listOf(
        ModelArtifact("origin-local-assistant", "Origin Local Assistant (GGUF)", "GGUF", 1.6, "Q4_K_M", "Hugging Face / local import", capabilities = listOf("chat","plan","summarize")),
        ModelArtifact("rwkv-edge", "RWKV Edge Model", "RWKV/GGUF", 1.2, "Q5", "Hugging Face", capabilities = listOf("chat","reasoning","local-first")),
        ModelArtifact("mnn-vision", "MNN Vision Assistant", "MNN/ONNX", 0.9, "int8", "Model Hub import", capabilities = listOf("vision","chat")),
        ModelArtifact("whisper-small", "Whisper Small (STT)", "ggml", 0.5, "q5_1", "Hugging Face", capabilities = listOf("speech-to-text")),
        ModelArtifact("sd-edge", "Stable Diffusion Edge", "safetensors", 2.1, "fp16", "Hugging Face", capabilities = listOf("image"), compatible = false, reason = "Needs more RAM/storage on minimal devices; use enhanced tier")
    )
}
