# QVAC local inference

QVAC is the first-choice local model runtime in Origin Agent. It is adopted
strategically, not decoratively:

- **One seam.** Every model call goes through `QvacClient`. The rest of the app
  never talks to a model endpoint directly, so the runtime can be swapped
  without touching conversation, planning or memory code.
- **Provider-neutral transport.** The adapter speaks the OpenAI-compatible HTTP
  shape that QVAC nodes and local model servers commonly expose: `GET /v1/models`
  and `POST /v1/chat/completions`. No native binaries are bundled, so the APK
  stays small and the app still builds on constrained machines.
- **Honest fallback.** If QVAC is disabled or the node is unreachable, the
  deterministic `OriginEngine` answers. Guest Mode never depends on a model or
  a network.
- **Explicit configuration.** A person chooses the endpoint, model id and
  optional bearer token. Nothing is scanned, discovered or silently routed to
  a cloud service.
- **Visible routing.** `IntelligenceRouter` returns the decision and the reason
  (QVAC local, requested-but-unreachable, or Origin local) so the interface can
  show which intelligence answered.

## Configuration

`ModelHubRepository` stores the QVAC profile locally:

| Field | Default | Meaning |
| --- | --- | --- |
| `enabled` | `false` | Nothing is probed until a person enables it |
| `endpoint` | `http://127.0.0.1:8080` | A local QVAC node or model server |
| `model` | `qvac-local` | Model id sent in the completion request |
| `apiKey` | empty | Optional bearer token, stored on-device only |

The adapter appends `/v1` when the endpoint does not already end with it.

## Health and completion

- `health()` calls `/v1/models` with a 2.5 s connect timeout and a 12 s read
  timeout, returning latency and the advertised model ids.
- `complete()` posts a single non-streaming user message (plus an optional
  system prompt) and returns the trimmed content.
- Both return a structured result instead of throwing, so the UI can explain
  exactly what happened.

## Model catalogue

`ModelCatalog` lists QVAC profiles (Llama 3.2 1B, Qwen 3 0.6B, Gemma 3 1B),
LiteRT, ONNX and GGUF alternatives, the deterministic Origin floor and an
optional managed cloud profile. A catalogue entry is a plan, not a download
queue: nothing claims to be installed until a runtime reports it.

## What is not claimed

- No model is bundled with this build.
- No automatic download or background fetch.
- No silent cloud fallback.
- The Model Hub lists and searches models, but it does not install weights or
  run inference itself: your endpoint must serve the selected model id. When it
  does not answer, Origin local replies and the interface says why.

## The Model Hub surface

Open **Models** from Explore or the Agent header.

1. Choose an endpoint preset or type one. Presets cover QVAC, Ollama, LM Studio,
   llama.cpp, OpenRouter, Groq, Together, Mistral, DeepSeek and OpenAI.
2. **Save & probe** stores the endpoint and optional key on the device, then
   calls `/v1/models`. Served model ids appear under **Served by your endpoint**;
   the first one is selected automatically when Origin local was active.
3. Pick **Use** on a served model. The Agent header badge changes to **Model**
   and the Models card shows the active route and its privacy label.
4. Optionally search the public Hugging Face GGUF catalogue. Results carry
   downloads, likes, gating and a link; **Target** sets the model id you intend
   to load into your endpoint.
5. **Disconnect** returns to Origin local without deleting memory or documents.

Endpoint privacy is a label, not a security boundary: local endpoints receive
ranked memory context, remote endpoints receive only the person's prompt.
Cleartext HTTP is allowed so local runtimes can answer; use HTTPS for a remote
service that supports it.
