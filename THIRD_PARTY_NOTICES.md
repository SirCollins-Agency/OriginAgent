# Third-party notices

Origin Agent depends on third-party software. Each component remains under its
own license; nothing in this repository changes those terms.

| Component | Version | License |
| --- | --- | --- |
| Appwrite Android SDK (`io.appwrite:sdk-for-android`) | 32.0.0 | GPL-3.0 |
| AndroidX / Jetpack Compose | 2026.12.00 BOM | Apache-2.0 |
| Kotlin | 2.5.0 | Apache-2.0 |
| OkHttp (transitive) | 5.5.1 | Apache-2.0 |
| JUnit 4 | 4.13.2 | EPL-1.0 |
| Inter (bundled font) | static instance | SIL Open Font License 1.1 |
| Space Grotesk (bundled font) | static instance | SIL Open Font License 1.1 |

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
