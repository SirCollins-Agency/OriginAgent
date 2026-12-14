# QVAC local inference

QVAC appears in Origin Agent in two distinct ways, and the app keeps them
separate instead of blurring them into one claim:

1. **A bundled runtime for GGUF models.** QVAC's preview Android LLM SDK
   (`io.tether:qvac-sdk-android-llm:0.26.0`) is unmodified Tether's published
   Maven archive. `scripts/fetch-qvac.sh` fetches it into `third_party/qvac-maven`
   (gitignored; Gradle runs the script when the tree is absent) and verifies the
   archive against Tether's published SHA-256 before unpacking. It is packaged in
   the APK and runs `.gguf` files entirely on the phone.
2. **An endpoint adapter.** A QVAC node, Ollama, LM Studio or any
   OpenAI-compatible server can still be configured and probed over HTTP.

The deterministic `OriginEngine` remains the floor when neither path can answer.

## Bundled GGUF runtime

- `QvacLocalEngine` connects to `QvacWorkerService` through
  `AndroidServiceTransport`. The runtime lives in its own `:qvac_worker`
  process, so native addon memory never enters the UI process.
- A GGUF is loaded with `models.load(source = <app-private path>,
  modelType = "llamacpp-completion", modelConfig = {threads, ctxSize, device})`,
  the prompt is sent as a system message plus recent turns, and
  `completion.run(..., stream = false)` returns the answer.
- One model stays resident between turns and is unloaded when the format or
  file changes. LiteRT-LM and MediaPipe are closed before QVAC is used, and
  QVAC is closed before either of them loads: a 4 GB phone never holds two
  engines.
- Every failure is surfaced with its reason. A model that cannot load, a
  worker that stops, or an unsupported device produces text in the Agent reply
  instead of silence.

### Device support

| Device | GGUF via QVAC | `.litertlm` via LiteRT-LM | `.task` via MediaPipe |
| --- | --- | --- | --- |
| Android 9+ (API 29+), 64-bit ARM | Yes | Yes | Yes |
| Android 8 (API 26–28), 64-bit ARM | No — runtime refuses with a reason | Yes | Yes |
| 32-bit ARM only | No — runtime refuses with a reason | No (no 32-bit LiteRT-LM build) | Yes |

The Models screen marks a GGUF file as unavailable on a device that cannot run
it, before a download starts. The APK installs on all of the devices above.

QVAC's AAR declares `minSdkVersion 29`; the app's manifest uses
`tools:overrideLibrary` for `io.tether.qvac.sdk.barekit` and the runtime is
never touched below API 29. The ABI filter ships `arm64-v8a` and `armeabi-v7a`.

## Model discovery and catalogue

- `LocalModelCatalogue` holds six hand-checked models with pinned size and
  SHA-256, from 176 MB to 1.6 GB.
- `ModelBrowser` searches the public Hugging Face LiteRT and GGUF
  text-generation catalogues, reads each repository's real file tree, and
  lists `.litertlm`, `.task` and `.gguf` files with size, quantisation and the
  publisher's SHA-256.
- `recommend()` picks the smallest quantised file that fits the phone's free
  storage and physical memory; the interface marks it and still lets a person
  choose another file.
- No weights are bundled in the APK. Downloads go directly to the publisher
  over HTTPS, resume from a `.part` file, and are verified before install.

## Endpoint configuration

`ModelHubRepository` stores the endpoint profile locally:

| Field | Default | Meaning |
| --- | --- | --- |
| `enabled` | `false` | Nothing is probed until a person enables it |
| `endpoint` | `http://127.0.0.1:8080` | A local QVAC node or model server |
| `model` | `qvac-local` | Model id sent in the completion request |
| `apiKey` | empty | Optional bearer token, stored on-device only |

The adapter appends `/v1` when the endpoint does not already end with it.

### Health and completion

- `health()` calls `/v1/models` with a 2.5 s connect timeout and a 12 s read
  timeout, returning latency and the advertised model ids.
- `complete()` posts a single non-streaming user message (plus an optional
  system prompt) and returns the trimmed content.
- Both return a structured result instead of throwing, so the UI can explain
  exactly what happened.

## Routing

`IntelligenceRouter` and the ViewModel prefer, in order:

1. a selected installed on-device model (GGUF, LiteRT-LM or MediaPipe),
2. the configured endpoint,
3. the deterministic `OriginEngine`.

The Agent reply names the route that answered. Local models receive ranked
memory and the explicit personalisation block; remote endpoints receive only
the prompt and the profile the person wrote out. Nothing is sent to a cloud
service without that configuration.

## What is not claimed

- No model weights are bundled; only the QVAC runtime code is.
- QVAC is a preview third-party runtime. It has not been executed on physical
  hardware during this release's build; only its capability gate and pure
  parsing logic are covered by unit tests.
- No silent cloud fallback and no background model download.
- Endpoint privacy is a label, not a security boundary. Cleartext HTTP is
  allowed so local runtimes can answer; use HTTPS for a remote service.

## The Models surface

Open **Models** from Explore or the Agent header.

1. Type a search term to query the public LiteRT and GGUF catalogues. Open a
   result to see its real files, size, format and recommended fit; **Get**
   downloads that file.
2. Or pick one of the curated models. The card shows the runtime that will run
   it and the exact download size.
3. **Use** makes an installed model the on-device answerer. The Agent header
   badge changes to **Model** and the Models card shows the active route.
4. Optionally choose an endpoint preset or type one. **Save & probe** stores the
   endpoint and optional key, then calls `/v1/models`. Served model ids appear
   under **Served by your endpoint**.
5. **Disconnect** returns to Origin local without deleting memory or documents.
