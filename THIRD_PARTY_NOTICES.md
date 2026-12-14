# Third-party notices

Origin Agent depends on third-party software. Each component remains under its
own license; nothing in this repository changes those terms.

| Component | Version | License |
| --- | --- | --- |
| Appwrite Android SDK (`io.appwrite:sdk-for-android`) | 32.0.0 | GPL-3.0 |
| QVAC Android LLM SDK (`io.tether:qvac-sdk-android-llm`) | 0.26.0 | Apache-2.0 |
| LiteRT-LM (`com.google.ai.edge.litertlm`) | 0.20.1 | Apache-2.0 |
| MediaPipe Tasks GenAI (`com.google.mediapipe:tasks-genai`) | 0.10.35 | Apache-2.0 |
| PDFBox-Android (`com.tom-roush:pdfbox-android`) | 2.0.27.0 | Apache-2.0 |
| AndroidX / Jetpack Compose | 2026.12.00 BOM | Apache-2.0 |
| Kotlin | 2.5.0 | Apache-2.0 |
| OkHttp (transitive) | 5.5.1 | Apache-2.0 |
| org.json (test runtime) | 20240303 | Public domain |
| JUnit 4 | 4.13.2 | EPL-1.0 |
| Inter (bundled font) | static instance | SIL Open Font License 1.1 |
| Space Grotesk (bundled font) | static instance | SIL Open Font License 1.1 |
| Lucide (icon geometry) | 0.5x | ISC |

## Icon set

The icons in `app/src/main/java/io/originlabs/originagent/ui/icons/` are adapted
from [Lucide](https://lucide.dev) by the Lucide contributors and generated into
Compose `ImageVector`s on a shared 24dp grid. Lucide is released under the ISC
License:

```text
ISC License

Copyright (c) for portions of Lucide are held by Cole Bemis 2013-2022 as part of
Feather (MIT). All other copyright (c) for Lucide are held by Lucide Contributors
2022.

Permission to use, copy, modify, and/or distribute this software for any purpose
with or without fee is hereby granted, provided that the above copyright notice
and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES WITH
REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF MERCHANTABILITY AND
FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY SPECIAL, DIRECT,
INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES WHATSOEVER RESULTING FROM LOSS
OF USE, DATA OR PROFITS, WHETHER IN AN ACTION OF CONTRACT, NEGLIGENCE OR OTHER
TORTIOUS ACTION, ARISING OUT OF OR IN CONNECTION WITH THE USE OR PERFORMANCE OF
THIS SOFTWARE.
```

The OS package name `org.json` used for JVM tests is the public-domain reference
implementation; it is not shipped in the Android application.

## Bundled fonts

The Android app bundles **Inter** (Rasmus Andersson) and **Space Grotesk**
(Florian Karsten) as static font instances under the SIL Open Font License 1.1.
The license permits bundling and redistribution, including in proprietary
applications. The fonts are used unmodified apart from instancing from their
variable sources.

## Appwrite SDK licensing

The official Appwrite Android SDK is published under GPL-3.0. Apps that
distribute it must satisfy GPL-3.0 obligations. This matters when choosing a
distribution license for the app: review it with counsel before a store release,
or evaluate Appwrite's client SDKs published under permissive terms (for
example the web SDK) if a different license is required.

The Appwrite CLI, MCP server and hosted service are used as tools/services and
are not bundled in the application.

## Bundled QVAC runtime

`qvac-sdk-android-llm` 0.26.0 and `qvac-sdk-kotlin` 0.26.0 are unmodified
Tether's published Maven archive. `scripts/fetch-qvac.sh` fetches the archive
into `third_party/qvac-maven` at build time (the tree is gitignored and checked
against Tether's published SHA-256), and the result is packaged in the APK. QVAC is Apache-2.0. Its
license text and NOTICE ship inside the AAR (`assets/qvac/LICENSE` and
`assets/qvac/NOTICE`) and remain part of the application.

The runtime contains native components from the GGML/llama.cpp, Bare and RocksDB
ecosystems. Their own licenses are included in the QVAC NOTICE file. Origin
Agent only loads this code on Android 9+ arm64 devices and only for GGUF files.

