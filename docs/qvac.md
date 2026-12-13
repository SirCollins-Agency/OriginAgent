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
- The Model Hub picker UI is not part of v0.5.0; the adapter and repository are
  the foundation for it.
